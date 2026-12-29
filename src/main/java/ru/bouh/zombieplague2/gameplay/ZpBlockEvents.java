package ru.bouh.zombieplague2.gameplay;

import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraftforge.event.entity.player.FillBucketEvent;
import net.minecraftforge.event.level.BlockEvent;
import net.minecraftforge.eventbus.api.Event;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import ru.bouh.zombieplague2.ZombiePlague2Mod;
import ru.bouh.zombieplague2.items.MetalScissorsItem;
import ru.bouh.zombieplague2.registry.ZpBlocks;
import ru.bouh.zombieplague2.registry.ZpItems;

/**
 * Gameplay event handlers ported from 1.7.10 ru.BouH_.gameplay.
 */
@Mod.EventBusSubscriber(modid = ZombiePlague2Mod.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class ZpBlockEvents {
    private ZpBlockEvents() {
    }

    /**
     * 1.7.10 PlayerManager.onBreak (Forge BreakEvent): when a non-creative player breaks the mine,
     * holding metal scissors drops 5 or 6 scrap material (BlockMine.dropBlockAsItem), otherwise a
     * 3.0 explosion at (x, y + 0.5, z) goes off.
     */
    @SubscribeEvent
    public static void onBlockBreak(BlockEvent.BreakEvent event) {
        Player player = event.getPlayer();
        if (player.isCreative()) {
            return;
        }
        if (!event.getState().is(ZpBlocks.MINE.get())) {
            return;
        }
        Level level = player.level();
        if (level.isClientSide) {
            return;
        }
        if (player.getMainHandItem().getItem() instanceof MetalScissorsItem) {
            int count = player.getRandom().nextBoolean() ? 5 : 6;
            Block.popResource(level, event.getPos(), new ItemStack(ZpItems.SCRAP_MATERIAL.get(), count));
        } else {
            // 1.7.10 createExplosion(null, x, y + 0.5, z, 3.0F, false): explodes and damages blocks
            level.explode(null, event.getPos().getX() + 0.5D, event.getPos().getY() + 0.5D,
                    event.getPos().getZ() + 0.5D, 3.0F, Level.ExplosionInteraction.TNT);
        }
    }

    /**
     * 1.7.10 BucketFilling.onBucketFill (Forge FillBucketEvent):
     * <ul>
     *   <li>nothing can be scooped next to portal material;</li>
     *   <li>a lava bucket places FluidsZp.lava_new instead of vanilla lava and leaves an empty
     *       bucket in the hand (non-creative);</li>
     *   <li>scooping a source block of acid has a 3% chance to break the bucket, of lava 10%
     *       (fizz sound, bucket item particles, the stack shrinks by one);</li>
     *   <li>acid source -> acid bucket, toxic water source -> toxic water bucket, lava_new source
     *       -> vanilla lava bucket (1.7.10 lava_new was Material.lava, so the vanilla bucket logic
     *       filled a lava bucket); flowing fluids cannot be scooped.</li>
     * </ul>
     * The Bukkit-like protection check PluginUtils.canBreak from 1.7.10 has no equivalent here and
     * is not ported.
     */
    @SubscribeEvent
    public static void onBucketUse(FillBucketEvent event) {
        if (!(event.getTarget() instanceof BlockHitResult hit)) {
            return;
        }
        Player player = event.getEntity();
        Level level = event.getLevel();
        BlockPos targetPos = hit.getBlockPos();
        BlockPos adjacentPos = targetPos.relative(hit.getDirection());

        // 1.7.10: block at the offset position has Material.portal (nether portal, end portal, end gateway)
        if (isPortalMaterial(level.getBlockState(adjacentPos))) {
            event.setCanceled(true);
            return;
        }
        if (level.isClientSide) {
            return;
        }

        // 1.7.10: a filled vanilla lava bucket places lava_new and leaves the empty bucket
        if (event.getEmptyBucket().is(Items.LAVA_BUCKET)) {
            event.setCanceled(true);
            if (!player.isCreative()) {
                player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.BUCKET));
            }
            level.setBlock(adjacentPos, ZpBlocks.LAVA_NEW.get().defaultBlockState(), 3);
            return;
        }

        BlockState targetState = level.getBlockState(targetPos);

        // 1.7.10: 3% chance to lose the bucket on acid, 10% on lava (Material.lava, including lava_new)
        boolean breaks = false;
        if (targetState.is(ZpBlocks.ACID_BLOCK.get())) {
            if (!(level.random.nextFloat() >= 0.03F)) {
                breaks = true;
            }
        } else if (isLavaMaterial(level, targetPos, targetState)) {
            if (!(level.random.nextFloat() >= 0.1F)) {
                breaks = true;
            }
        }
        if (breaks) {
            event.setCanceled(true);
            // 1.7.10: ParticleItemCrack(entityLiving id, Items.bucket) to all around 256
            ru.bouh.zombieplague2.network.ParticleMessages.sendItemCrack(level, player, new ItemStack(Items.BUCKET));
            // 1.7.10: world.playSoundEffect(player, "random.fizz", 0.6F, 0.8F)
            level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.FIRE_EXTINGUISH,
                    SoundSource.PLAYERS, 0.6F, 0.8F);
            event.getEmptyBucket().shrink(1);
            return;
        }

        // fillCustomBucket: only source blocks (metadata 0 -> LiquidBlock LEVEL 0) can be scooped
        if (!(targetState.getBlock() instanceof LiquidBlock) || targetState.getValue(LiquidBlock.LEVEL) != 0) {
            return;
        }
        ItemStack result = ItemStack.EMPTY;
        Item bucketItem = null;
        if (targetState.is(ZpBlocks.ACID_BLOCK.get())) {
            bucketItem = ZpItems.ACID_BUCKET.get();
        } else if (targetState.is(ZpBlocks.TOXICWATER_BLOCK.get())) {
            bucketItem = ZpItems.TOXICWATER_BUCKET.get();
        } else if (targetState.is(ZpBlocks.LAVA_NEW.get())) {
            bucketItem = Items.LAVA_BUCKET;
        }
        if (bucketItem != null) {
            result = new ItemStack(bucketItem);
        }
        if (result.isEmpty()) {
            return; // vanilla buckets (water, vanilla lava) are handled by the vanilla code that follows
        }
        level.removeBlock(targetPos, false); // 1.7.10: setBlockToAir
        event.setFilledBucket(result);
        event.setResult(Event.Result.ALLOW);
    }

    private static boolean isPortalMaterial(BlockState state) {
        return state.is(Blocks.NETHER_PORTAL) || state.is(Blocks.END_PORTAL) || state.is(Blocks.END_GATEWAY);
    }

    private static boolean isLavaMaterial(Level level, BlockPos pos, BlockState state) {
        // vanilla lava fluid, or lava_new (1.7.10 BlockLavaZp was Material.lava)
        return level.getFluidState(pos).is(FluidTags.LAVA) || state.is(ZpBlocks.LAVA_NEW.get());
    }
}
