package ru.bouh.zombieplague2.loot;

import java.util.HashSet;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import ru.bouh.zombieplague2.config.ZpConfig;
import ru.bouh.zombieplague2.registry.ZpBlockEntities;
import ru.bouh.zombieplague2.registry.ZpItems;

/**
 * 1.7.10 ru.BouH_.tiles.TileLootCase: 27-slot chest-like container that rolls its loot from an
 * EnumLootGroups table on the first open and reloots when
 * ConfigZp.lootRespawnLootcaseTime ticks have passed (with a random 1000-tick jitter).
 * Likes 1.7.10 TileEntityChest: enum loot group, spawnLootChance * ConfigZp.lootMultiplier,
 * addTrash flag, isFreeze flag and timer. The hardcore world-type x8 spawn multiplier of the
 * 1.7.10 SpecialGenerator is not ported yet (no worldgen), the trash lists use 1.20.1
 * equivalents of the 1.7.10 items.
 */
public class ZpLootCaseBlockEntity extends RandomizableContainerBlockEntity {
    public static final Set<ItemToSpawn> trashCommonSpawnList = new HashSet<>();
    public static final Set<ItemToSpawn> trashDecorSpawnList = new HashSet<>();
    public static final Set<ItemToSpawn> trashBonusSpawnList = new HashSet<>();
    public static final Set<ItemToSpawn> trashToolsSpawnList = new HashSet<>();
    public static final Set<ItemToSpawn> trashItemsSpawnList = new HashSet<>();
    public static final Set<ItemToSpawn> trashSpecialSpawnList = new HashSet<>();
    public static final LootSpawnManager trashLootManager1 = new LootSpawnManager(trashCommonSpawnList, 2, 12, 0.92F, 34);
    public static final LootSpawnManager trashLootManager2 = new LootSpawnManager(trashDecorSpawnList, 1, 4, 0.15F, 30);
    public static final LootSpawnManager trashLootManager3 = new LootSpawnManager(trashBonusSpawnList, 1, 4, 0.15F, 8);
    public static final LootSpawnManager trashLootManager4 = new LootSpawnManager(trashToolsSpawnList, 1, 4, 0.1F, 7);
    public static final LootSpawnManager trashLootManager5 = new LootSpawnManager(trashItemsSpawnList, 1, 4, 0.15F, 20);
    public static final LootSpawnManager trashLootManager6 = new LootSpawnManager(trashSpecialSpawnList, 1);
    private static final Set<LootSpawnManager> trashSet = new HashSet<>();

    public EnumLootGroups enumLootGroups;
    protected float spawnLootChance = 1.0F;
    protected boolean addTrash = true;
    protected boolean isFreeze;
    protected long timer;
    protected int type;
    private NonNullList<ItemStack> items = NonNullList.withSize(27, ItemStack.EMPTY);

    public ZpLootCaseBlockEntity(BlockPos pos, BlockState state) {
        this(ZpBlockEntities.LOOT_CASE.get(), pos, state);
    }

    protected ZpLootCaseBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    /** 1.7.10 TileLootCase(EnumLootGroups, spawnLootChance, addTrash, type). */
    public void init(EnumLootGroups group, float chance, boolean addTrash, int type) {
        this.enumLootGroups = group;
        this.spawnLootChance = chance * ZpConfig.lootMultiplier;
        this.addTrash = addTrash;
        this.type = type;
    }

    /** 1.7.10 TileChestRenderer: textureTier[Math.max(type - 2, 0)] → tier1..tier19. */
    public int getRenderTier() {
        return Math.max(this.type - 2, 0);
    }

    @Override
    protected NonNullList<ItemStack> getItems() {
        return this.items;
    }

    @Override
    protected void setItems(NonNullList<ItemStack> items) {
        this.items = items;
    }

    @Override
    public int getContainerSize() {
        return 27;
    }

    @Override
    protected Component getDefaultName() {
        return Component.translatable("container.chest");
    }

    @Override
    public net.minecraft.world.inventory.AbstractContainerMenu createMenu(int containerId,
                                                                          net.minecraft.world.entity.player.Inventory inventory) {
        return net.minecraft.world.inventory.ChestMenu.threeRows(containerId, inventory, this);
    }

    @Override
    public void startOpen(Player player) {
        super.startOpen(player);
        this.onOpen();
    }

    /** 1.7.10 TileLootCase.onOpen (called when the GUI opens on the server). */
    protected void onOpen() {
        if (this.level == null || this.level.isClientSide) {
            return;
        }
        int i = ZpConfig.lootRespawnLootcaseTime;
        long now = this.level.getGameTime();
        if (this.isFreeze) {
            this.timer = now + this.level.random.nextInt(4001) - 2000L;
            this.isFreeze = false;
        } else if (this.timer == 0L || this.timer <= now - i) {
            this.reloadChest(1);
        }
    }

    /** 1.7.10 TileLootCase.reloadChest. */
    public void reloadChest(int spawnTimes) {
        if (this.level == null || this.level.isClientSide || this.enumLootGroups == null) {
            return;
        }
        this.clearContent();
        float difAf = switch (this.level.getDifficulty()) {
            case EASY -> 0.1F;
            case HARD -> -0.1F;
            default -> 0.0F;
        };
        for (int i = 0; i < spawnTimes; i++) {
            if (this.level.random.nextFloat() <= this.spawnLootChance + difAf) {
                LootSpawnManager manager = this.findManager(this.enumLootGroups.getLSP());
                if (manager != null) {
                    manager.spawnRandomItem(this);
                }
            }
        }
        if (this.addTrash) {
            trashLootManager1.spawnRandomItem(this);
            for (int ix = 0; ix < this.level.random.nextInt(4); ix++) {
                LootSpawnManager manager = this.findManager(trashSet);
                if (manager != null) {
                    manager.spawnRandomItem(this);
                }
            }
        }
        this.timer = this.level.getGameTime() + this.level.random.nextInt(2001) - 1000L;
        this.setChanged();
    }

    /** 1.7.10 TileLootCase.findManager: weighted pick by the manager spawn chance. */
    protected LootSpawnManager findManager(Set<LootSpawnManager> lootManagerSet) {
        int total = 0;
        for (LootSpawnManager lsp : lootManagerSet) {
            total += Math.max(0, lsp.getSpawnChance());
        }
        if (total <= 0) {
            return null;
        }
        int roll = this.level != null
                ? this.level.random.nextInt(total)
                : java.util.concurrent.ThreadLocalRandom.current().nextInt(total);
        for (LootSpawnManager lsp : lootManagerSet) {
            roll -= Math.max(0, lsp.getSpawnChance());
            if (roll < 0) {
                return lsp;
            }
        }
        return null;
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        tag.putLong("timer", this.timer);
        tag.putBoolean("addTrash", this.addTrash);
        tag.putBoolean("isFreeze", this.isFreeze);
        tag.putFloat("spawnLootChance", this.spawnLootChance);
        if (this.enumLootGroups != null) {
            tag.putInt("lootGroupId", this.enumLootGroups.getId());
        }
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        this.timer = tag.getLong("timer");
        if (tag.contains("addTrash")) {
            this.addTrash = tag.getBoolean("addTrash");
        }
        if (tag.contains("isFreeze")) {
            this.isFreeze = tag.getBoolean("isFreeze");
        }
        if (tag.contains("spawnLootChance")) {
            this.spawnLootChance = tag.getFloat("spawnLootChance");
        }
        if (tag.contains("lootGroupId")) {
            EnumLootGroups group = EnumLootGroups.getLootGroupById(tag.getInt("lootGroupId"));
            if (group != null) {
                this.enumLootGroups = group;
            }
        }
    }

    static {
        // 1.7.10 trash lists (TileLootCase static block) with 1.20.1 item equivalents.
        trashCommonSpawnList.add(new ItemToSpawn(net.minecraft.world.item.Items.COBWEB, 1, 2));
        trashCommonSpawnList.add(new ItemToSpawn(net.minecraft.world.item.Items.DEAD_BUSH, 1, 34));
        trashCommonSpawnList.add(new ItemToSpawn(ZpItems.TORCH5_ITEM.get(), 1, 24));
        trashCommonSpawnList.add(new ItemToSpawn(ZpItems.TORCH4_ITEM.get(), 1, 12));
        trashCommonSpawnList.add(new ItemToSpawn(ZpItems.TORCH3_ITEM.get(), 1, 6));
        trashCommonSpawnList.add(new ItemToSpawn(net.minecraft.world.item.Items.ROTTEN_FLESH, 1, 10));
        trashCommonSpawnList.add(new ItemToSpawn(net.minecraft.world.item.Items.STICK, 2, 0.1F, 4));
        trashCommonSpawnList.add(new ItemToSpawn(net.minecraft.world.item.Items.STRING, 2, 0.1F, 6));
        trashCommonSpawnList.add(new ItemToSpawn(ZpItems.LAMP_OFF_ITEM.get(), 1, 1));
        trashCommonSpawnList.add(new ItemToSpawn(ZpItems.BLOCK_LAMP_OFF_ITEM.get(), 1, 1));
        trashSpecialSpawnList.add(new ItemToSpawn(ZpItems.AMMO_CUSTOM.get(), 6, 0.15F, 30));
        trashSpecialSpawnList.add(new ItemToSpawn(ZpItems.AMMO_CUSTOM2.get(), 3, 0.06F, 20));
        trashDecorSpawnList.add(new ItemToSpawn(net.minecraft.world.level.block.Blocks.OAK_SAPLING.asItem(), 1, 5));
        trashDecorSpawnList.add(new ItemToSpawn(net.minecraft.world.level.block.Blocks.POPPY.asItem(), 1, 5));
        trashDecorSpawnList.add(new ItemToSpawn(net.minecraft.world.level.block.Blocks.DANDELION.asItem(), 1, 5));
        trashDecorSpawnList.add(new ItemToSpawn(net.minecraft.world.level.block.Blocks.OAK_LOG.asItem(), 1, 5));
        trashDecorSpawnList.add(new ItemToSpawn(net.minecraft.world.level.block.Blocks.SAND.asItem(), 1, 5));
        trashDecorSpawnList.add(new ItemToSpawn(net.minecraft.world.level.block.Blocks.DIRT.asItem(), 1, 5));
        trashDecorSpawnList.add(new ItemToSpawn(net.minecraft.world.level.block.Blocks.GRAVEL.asItem(), 1, 5));
        trashDecorSpawnList.add(new ItemToSpawn(net.minecraft.world.level.block.Blocks.CLAY.asItem(), 1, 5));
        trashDecorSpawnList.add(new ItemToSpawn(net.minecraft.world.level.block.Blocks.WHITE_WOOL.asItem(), 1, 5));
        trashDecorSpawnList.add(new ItemToSpawn(net.minecraft.world.level.block.Blocks.STONE.asItem(), 1, 5));
        trashDecorSpawnList.add(new ItemToSpawn(net.minecraft.world.level.block.Blocks.COBBLESTONE.asItem(), 1, 5));
        trashDecorSpawnList.add(new ItemToSpawn(ZpItems.EMPTY_BOOKSHELF_ITEM.get(), 3, 1.0F, 5));
        trashDecorSpawnList.add(new ItemToSpawn(net.minecraft.world.level.block.Blocks.BOOKSHELF.asItem(), 1, 5));
        trashDecorSpawnList.add(new ItemToSpawn(net.minecraft.world.level.block.Blocks.GLASS.asItem(), 1, 5));
        trashItemsSpawnList.add(new ItemToSpawn(net.minecraft.world.item.Items.SPIDER_EYE, 1, 14));
        trashItemsSpawnList.add(new ItemToSpawn(net.minecraft.world.item.Items.BONE, 1, 14));
        trashItemsSpawnList.add(new ItemToSpawn(net.minecraft.world.item.Items.GUNPOWDER, 1, 14));
        trashItemsSpawnList.add(new ItemToSpawn(net.minecraft.world.item.Items.FLINT, 1, 14));
        trashItemsSpawnList.add(new ItemToSpawn(net.minecraft.world.item.Items.FEATHER, 1, 12));
        trashItemsSpawnList.add(new ItemToSpawn(net.minecraft.world.item.Items.IRON_NUGGET, 1, 2));
        trashItemsSpawnList.add(new ItemToSpawn(net.minecraft.world.item.Items.PAPER, 1, 8));
        trashItemsSpawnList.add(new ItemToSpawn(net.minecraft.world.item.Items.SLIME_BALL, 4, 2));
        trashItemsSpawnList.add(new ItemToSpawn(net.minecraft.world.item.Items.BOWL, 1, 3));
        trashItemsSpawnList.add(new ItemToSpawn(ZpItems.FISH_BONES.get(), 1, 3));
        trashBonusSpawnList.add(new ItemToSpawn(net.minecraft.world.item.Items.POTION, 1, 1));
        trashBonusSpawnList.add(new ItemToSpawn(net.minecraft.world.item.Items.GOLDEN_HOE, 1, 2));
        trashBonusSpawnList.add(new ItemToSpawn(net.minecraft.world.item.Items.EMERALD, 1, 1));
        trashBonusSpawnList.add(new ItemToSpawn(ZpItems.PLATE.get(), 1, 4));
        trashBonusSpawnList.add(new ItemToSpawn(ZpItems.ROTTEN_APPLE.get(), 1, 5));
        trashBonusSpawnList.add(new ItemToSpawn(ZpItems.CACTUS_WATER.get(), 1, 2));
        trashBonusSpawnList.add(new ItemToSpawn(ZpItems.WOODEN_STAKES_STAGE2_ITEM.get(), 1, 1));
        trashBonusSpawnList.add(new ItemToSpawn(net.minecraft.world.item.Items.APPLE, 1, 4));
        trashBonusSpawnList.add(new ItemToSpawn(net.minecraft.world.item.Items.BREAD, 1, 5));
        trashBonusSpawnList.add(new ItemToSpawn(net.minecraft.world.item.Items.IRON_INGOT, 1, 1));
        trashToolsSpawnList.add(new ItemToSpawn(net.minecraft.world.item.Items.WOODEN_PICKAXE, 0.05F, 0.5F, 7));
        trashToolsSpawnList.add(new ItemToSpawn(net.minecraft.world.item.Items.WOODEN_AXE, 0.05F, 0.5F, 7));
        trashToolsSpawnList.add(new ItemToSpawn(net.minecraft.world.item.Items.WOODEN_SHOVEL, 0.05F, 0.5F, 7));
        trashToolsSpawnList.add(new ItemToSpawn(net.minecraft.world.item.Items.WOODEN_SWORD, 0.05F, 0.5F, 7));
        trashToolsSpawnList.add(new ItemToSpawn(net.minecraft.world.item.Items.WOODEN_HOE, 0.05F, 0.5F, 7));
        trashToolsSpawnList.add(new ItemToSpawn(ZpItems.BONE_KNIFE.get(), 1.0F, 0.5F, 5));
        trashToolsSpawnList.add(new ItemToSpawn(net.minecraft.world.item.Items.STONE_PICKAXE, 0.05F, 0.5F, 5));
        trashToolsSpawnList.add(new ItemToSpawn(net.minecraft.world.item.Items.STONE_AXE, 0.05F, 0.5F, 5));
        trashToolsSpawnList.add(new ItemToSpawn(net.minecraft.world.item.Items.STONE_SHOVEL, 0.05F, 0.5F, 5));
        trashToolsSpawnList.add(new ItemToSpawn(net.minecraft.world.item.Items.STONE_SWORD, 0.05F, 0.5F, 5));
        trashToolsSpawnList.add(new ItemToSpawn(net.minecraft.world.item.Items.STONE_HOE, 0.05F, 0.5F, 5));
        trashToolsSpawnList.add(new ItemToSpawn(net.minecraft.world.item.Items.IRON_PICKAXE, 0.05F, 0.5F, 5));
        trashToolsSpawnList.add(new ItemToSpawn(net.minecraft.world.item.Items.IRON_AXE, 0.05F, 0.5F, 5));
        trashToolsSpawnList.add(new ItemToSpawn(net.minecraft.world.item.Items.IRON_SHOVEL, 0.05F, 0.5F, 5));
        trashToolsSpawnList.add(new ItemToSpawn(net.minecraft.world.item.Items.IRON_SWORD, 0.05F, 0.5F, 5));
        trashToolsSpawnList.add(new ItemToSpawn(net.minecraft.world.item.Items.IRON_HOE, 0.05F, 0.5F, 5));
        trashToolsSpawnList.add(new ItemToSpawn(net.minecraft.world.item.Items.BOW, 0.05F, 0.5F, 5));
        trashToolsSpawnList.add(new ItemToSpawn(net.minecraft.world.item.Items.FISHING_ROD, 0.05F, 0.5F, 5));
        trashToolsSpawnList.add(new ItemToSpawn(net.minecraft.world.item.Items.SHEARS, 0.05F, 0.5F, 5));
        trashSet.add(trashLootManager1);
        trashSet.add(trashLootManager2);
        trashSet.add(trashLootManager3);
        trashSet.add(trashLootManager4);
        trashSet.add(trashLootManager5);
        trashSet.add(trashLootManager6);
    }
}
