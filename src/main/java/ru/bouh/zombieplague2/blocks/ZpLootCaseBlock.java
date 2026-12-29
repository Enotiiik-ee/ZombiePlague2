package ru.bouh.zombieplague2.blocks;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import ru.bouh.zombieplague2.achievements.AchievementManager;
import ru.bouh.zombieplague2.loot.EnumLootGroups;
import ru.bouh.zombieplague2.loot.ZpLootCaseBlockEntity;
import ru.bouh.zombieplague2.loot.ZpLootSafeBlockEntity;
import ru.bouh.zombieplague2.registry.ZpItems;
import ru.bouh.zombieplague2.registry.ZpSounds;

/**
 * 1.7.10 ru.BouH_.blocks.lootCases.BlockLootCase (a BlockChest of type 3, unbreakable,
 * resistance 9999): creates the TileLootCase (18 tiers) or TileLootSafe (tier_x_safe) with its
 * EnumLootGroups, spawn chance and trash flag. Right click opens the chest menu (which makes the
 * block entity roll its loot on the first open). The safe needs a lockpick or creative mode.
 */
public class ZpLootCaseBlock extends BaseEntityBlock {
    /**
     * Name of the EnumLootGroups constant. The enum (and its LootTier* tables) call
     * ZpItems.*.get() in static initialisers, so it must not be touched while ZpBlocks is being
     * class-initialised (before the registry events have bound the items): it is resolved lazily
     * when the block entity is created in a loaded world.
     */
    private final String groupName;
    private final float spawnChance;
    private final boolean addTrash;
    private final boolean safe;
    /** 1.7.10 loot case texture index: tier1..tier18 = 1..18, tier_x_safe = 19 (tier19.png). */
    private final int tier;

    public ZpLootCaseBlock(String groupName, float spawnChance, boolean addTrash, boolean safe, int tier,
                           Properties properties) {
        super(properties);
        this.groupName = groupName;
        this.spawnChance = spawnChance;
        this.addTrash = addTrash;
        this.safe = safe;
        this.tier = tier;
    }

    public int getTier() {
        return this.tier;
    }

    private EnumLootGroups resolveGroup() {
        return EnumLootGroups.valueOf(this.groupName);
    }

    /** 1.7.10 BlockLootCase extends BlockChest: the chest model comes from the block entity renderer. */
    @Override
    public RenderShape getRenderShape(BlockState state) {
        return RenderShape.ENTITYBLOCK_ANIMATED;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        EnumLootGroups group = this.resolveGroup();
        // 1.7.10 BlockLootCase types start at 3 (LootCasesZp id++ from 3):
        // TileChestRenderer uses textureTier[type - 2], so 3..21 map to tier1..tier19.
        int legacyType = this.tier + 2;
        if (this.safe) {
            ZpLootSafeBlockEntity safeEntity = new ZpLootSafeBlockEntity(pos, state);
            safeEntity.init(group, this.spawnChance, this.addTrash, legacyType);
            return safeEntity;
        }
        ZpLootCaseBlockEntity lootEntity = new ZpLootCaseBlockEntity(pos, state);
        lootEntity.init(group, this.spawnChance, this.addTrash, legacyType);
        return lootEntity;
    }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player,
                                 InteractionHand hand, BlockHitResult hit) {
        if (level.isClientSide) {
            return InteractionResult.SUCCESS;
        }
        BlockEntity blockEntity = level.getBlockEntity(pos);
        if (blockEntity instanceof ZpLootSafeBlockEntity safeEntity && safeEntity.isClosed()) {
            ItemStack held = player.getItemInHand(hand);
            if (player.getAbilities().instabuild || held.is(ZpItems.LOCKPICK.get())) {
                level.playSound(null, pos, ZpSounds.LOCK_OPEN.get(), SoundSource.BLOCKS, 1.0F,
                        level.random.nextFloat() * 0.2F + 1.0F);
                if (!player.getAbilities().instabuild) {
                    held.shrink(1);
                }
                AchievementManager.instance.triggerAchievement(AchievementManager.instance.lockpick, player);
                safeEntity.reloadChest(2);
                ZpLootSafeBlockEntity.lootSpawnManager.spawnRandomItem(safeEntity);
                safeEntity.setClosed(false);
            } else {
                level.playSound(null, pos, ZpSounds.LOCK_FAIL.get(), SoundSource.BLOCKS, 1.0F,
                        level.random.nextFloat() * 0.2F + 1.0F);
            }
            return InteractionResult.CONSUME;
        }
        if (blockEntity instanceof ZpLootCaseBlockEntity loot && player instanceof ServerPlayer server) {
            server.openMenu(new SimpleMenuProvider(
                    (id, inventory, p) -> ChestMenu.threeRows(id, inventory, loot),
                    Component.translatable("container.chest")));
        }
        return InteractionResult.CONSUME;
    }
}
