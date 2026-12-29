package ru.bouh.zombieplague2.items;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import ru.bouh.zombieplague2.blocks.ZpKalibrBlockEntity;

/**
 * 1.7.10 ru.BouH_.items.tools.ItemTransmitterTactic: hold use for 100 ticks, then on release
 * picks the block under the crosshair (up to 256 blocks) and launches the nearest own Kalibr
 * block (within 256 blocks) at those coordinates. Chat errors: "fun.tactic.error" when the
 * crosshair misses a block, "fun.tactic.error.connect" when no own Kalibr block is in range.
 * Note: the 1.7.10 biome check of chooseMOV is not reproduced.
 */
public class ItemTransmitterTactic extends Item {
    public ItemTransmitterTactic(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        player.startUsingItem(hand);
        return InteractionResultHolder.consume(player.getItemInHand(hand));
    }

    @Override
    public int getUseDuration(ItemStack stack) {
        return 100;
    }

    @Override
    public UseAnim getUseAnimation(ItemStack stack) {
        return UseAnim.BLOCK;
    }

    @Override
    public void releaseUsing(ItemStack stack, Level level, LivingEntity living, int timeLeft) {
        if (level.isClientSide || !(living instanceof ServerPlayer player)) {
            return;
        }
        HitResult hit = player.pick(256.0D, 0.0F, false);
        if (hit.getType() != HitResult.Type.BLOCK) {
            player.displayClientMessage(Component.translatable("fun.tactic.error").withStyle(ChatFormatting.RED), false);
            return;
        }
        ZpKalibrBlockEntity kalibr = this.findClosestBlock(player);
        if (kalibr == null) {
            player.displayClientMessage(Component.translatable("fun.tactic.error.connect").withStyle(ChatFormatting.RED), false);
            return;
        }
        BlockHitResult blockHit = (BlockHitResult) hit;
        kalibr.startRocket(player, blockHit.getLocation().x, blockHit.getLocation().y, blockHit.getLocation().z);
    }

    private ZpKalibrBlockEntity findClosestBlock(ServerPlayer player) {
        BlockPos center = player.blockPosition();
        int cx = center.getX() >> 4;
        int cz = center.getZ() >> 4;
        String owner = player.getScoreboardName();
        ZpKalibrBlockEntity best = null;
        double bestDist = Double.MAX_VALUE;
        for (int dx = -16; dx <= 16; dx++) {
            for (int dz = -16; dz <= 16; dz++) {
                ChunkAccess chunk = player.level().getChunkSource().getChunk(cx + dx, cz + dz, false);
                if (!(chunk instanceof net.minecraft.world.level.chunk.LevelChunk levelChunk)) {
                    continue;
                }
                for (BlockEntity be : new java.util.ArrayList<>(levelChunk.getBlockEntities().values())) {
                    if (be instanceof ZpKalibrBlockEntity kalibr && owner.equals(kalibr.owner)) {
                        BlockPos p = be.getBlockPos();
                        double d = player.distanceToSqr(p.getX(), p.getY(), p.getZ());
                        if (d <= 65536.0 && d < bestDist) {
                            best = kalibr;
                            bestDist = d;
                        }
                    }
                }
            }
        }
        return best;
    }
}
