package ru.bouh.zombieplague2.loot;

import java.util.HashSet;
import java.util.Set;

/** Port of 1.7.10 LootTier1Village loot tables (static sets only; the loot-case blocks are not ported yet). */
public final class LootTier1Village {
    public static final Set<LootSpawnManager> lootManagerSet = new HashSet<>();
    private static final Set<ItemToSpawn> toolList = new HashSet<>();
    private static final Set<ItemToSpawn> foodList = new HashSet<>();
    private static final Set<ItemToSpawn> miscList = new HashSet<>();
    private static final Set<ItemToSpawn> blockList = new HashSet<>();
    private static final Set<ItemToSpawn> armorList = new HashSet<>();

    static {
        lootManagerSet.add(new LootSpawnManager(armorList, 1, 1, 0.85F, 5));
        lootManagerSet.add(new LootSpawnManager(toolList, 1, 2, 0.05F, 15));
        lootManagerSet.add(new LootSpawnManager(foodList, 1, 2, 0.05F, 5));
        lootManagerSet.add(new LootSpawnManager(miscList, 1, 2, 0.05F, 40));
        lootManagerSet.add(new LootSpawnManager(blockList, 1, 2, 0.05F, 35));
        armorList.add(new ItemToSpawn(net.minecraft.world.item.Items.LEATHER_HELMET, 1.0F, 0.8F, 25));
        armorList.add(new ItemToSpawn(ru.bouh.zombieplague2.registry.ZpItems.ROTTEN_CHESTPLATE.get(), 1.0F, 0.8F, 25));
        armorList.add(new ItemToSpawn(ru.bouh.zombieplague2.registry.ZpItems.ROTTEN_LEGGINGS.get(), 1.0F, 0.8F, 25));
        armorList.add(new ItemToSpawn(ru.bouh.zombieplague2.registry.ZpItems.ROTTEN_BOOTS.get(), 1.0F, 0.8F, 25));
        toolList.add(new ItemToSpawn(ru.bouh.zombieplague2.registry.ZpItems.ARMATURE.get(), 1.0F, 0.75F, 9));
        toolList.add(new ItemToSpawn(ru.bouh.zombieplague2.registry.ZpItems.PIPE.get(), 1.0F, 0.75F, 9));
        toolList.add(new ItemToSpawn(ru.bouh.zombieplague2.registry.ZpItems.SCREWDRIVER.get(), 1.0F, 0.75F, 9));
        toolList.add(new ItemToSpawn(ru.bouh.zombieplague2.registry.ZpItems.HAMMER.get(), 1.0F, 0.75F, 9));
        toolList.add(new ItemToSpawn(net.minecraft.world.item.Items.WOODEN_AXE, 1.0F, 0.75F, 6));
        toolList.add(new ItemToSpawn(net.minecraft.world.item.Items.WOODEN_HOE, 1.0F, 0.75F, 6));
        toolList.add(new ItemToSpawn(net.minecraft.world.item.Items.WOODEN_PICKAXE, 1.0F, 0.75F, 6));
        toolList.add(new ItemToSpawn(net.minecraft.world.item.Items.WOODEN_SWORD, 1.0F, 0.75F, 6));
        toolList.add(new ItemToSpawn(net.minecraft.world.item.Items.WOODEN_SHOVEL, 1.0F, 0.75F, 6));
        toolList.add(new ItemToSpawn(ru.bouh.zombieplague2.registry.ZpItems.COPPER_AXE.get(), 1.0F, 0.75F, 6));
        toolList.add(new ItemToSpawn(ru.bouh.zombieplague2.registry.ZpItems.COPPER_HOE.get(), 1.0F, 0.75F, 6));
        toolList.add(new ItemToSpawn(ru.bouh.zombieplague2.registry.ZpItems.COPPER_PICKAXE.get(), 1.0F, 0.75F, 6));
        toolList.add(new ItemToSpawn(ru.bouh.zombieplague2.registry.ZpItems.COPPER_SWORD.get(), 1.0F, 0.75F, 6));
        toolList.add(new ItemToSpawn(ru.bouh.zombieplague2.registry.ZpItems.COPPER_SHOVEL.get(), 1.0F, 0.75F, 6));
        toolList.add(new ItemToSpawn(ru.bouh.zombieplague2.registry.ZpItems.CLEAVER.get(), 0.5F, 0.85F, 4));
        foodList.add(new ItemToSpawn(ru.bouh.zombieplague2.registry.ZpItems.WATER.get(), 1, 20));
        foodList.add(new ItemToSpawn(ru.bouh.zombieplague2.registry.ZpItems.CACTUS_WATER.get(), 1, 15));
        foodList.add(new ItemToSpawn(ru.bouh.zombieplague2.registry.ZpItems.ROTTEN_APPLE.get(), 1, 15));
        foodList.add(new ItemToSpawn(new net.minecraft.world.item.Item[]{net.minecraft.world.item.Items.COD, net.minecraft.world.item.Items.SALMON, net.minecraft.world.item.Items.TROPICAL_FISH}, 1, 5));
        foodList.add(new ItemToSpawn(net.minecraft.world.item.Items.CARROT, 1, 5));
        foodList.add(new ItemToSpawn(net.minecraft.world.item.Items.POTATO, 2, 0.85F, 5));
        foodList.add(new ItemToSpawn(net.minecraft.world.item.Items.MELON_SLICE, 2, 0.85F, 5));
        foodList.add(new ItemToSpawn(net.minecraft.world.item.Items.BREAD, 1, 5));
        foodList.add(new ItemToSpawn(net.minecraft.world.item.Items.PORKCHOP, 1, 5));
        foodList.add(new ItemToSpawn(net.minecraft.world.item.Items.BEEF, 1, 5));
        foodList.add(new ItemToSpawn(net.minecraft.world.item.Items.APPLE, 1, 1.0F, 5));
        foodList.add(new ItemToSpawn(net.minecraft.world.item.Items.CHICKEN, 1, 5));
        foodList.add(new ItemToSpawn(ru.bouh.zombieplague2.registry.ZpItems.FISH_CANNED.get(), 1, 5));
        miscList.add(new ItemToSpawn(ru.bouh.zombieplague2.registry.ZpItems.CUSTOM_GUNPOWDER.get(), 1, 2));
        miscList.add(new ItemToSpawn(net.minecraft.world.item.Items.EGG, 2, 0.1F, 3));
        miscList.add(new ItemToSpawn(net.minecraft.world.item.Items.BRICK, 1, 8));
        miscList.add(new ItemToSpawn(ru.bouh.zombieplague2.registry.ZpItems.BELLOWS.get(), 1, 1));
        miscList.add(new ItemToSpawn(ru.bouh.zombieplague2.registry.ZpItems.CHISEL.get(), 1, 1));
        miscList.add(new ItemToSpawn(ru.bouh.zombieplague2.registry.ZpItems.TABLE.get(), 1, 2));
        miscList.add(new ItemToSpawn(net.minecraft.world.item.Items.CLAY_BALL, 1, 10));
        miscList.add(new ItemToSpawn(net.minecraft.world.item.Items.STICK, 1, 10));
        miscList.add(new ItemToSpawn(net.minecraft.world.item.Items.STRING, 1, 8));
        miscList.add(new ItemToSpawn(net.minecraft.world.item.Items.SUGAR_CANE, 1, 8));
        miscList.add(new ItemToSpawn(net.minecraft.world.item.Items.MELON_SEEDS, 1, 5));
        miscList.add(new ItemToSpawn(net.minecraft.world.item.Items.WHEAT_SEEDS, 1, 5));
        miscList.add(new ItemToSpawn(net.minecraft.world.item.Items.PUMPKIN_SEEDS, 1, 5));
        miscList.add(new ItemToSpawn(net.minecraft.world.item.Items.LEATHER, 1, 6));
        miscList.add(new ItemToSpawn(net.minecraft.world.item.Items.COAL, 1, 1.0F, 4));
        miscList.add(new ItemToSpawn(net.minecraft.world.item.Items.ARROW, 6, 0.85F, 5));
        miscList.add(new ItemToSpawn(ru.bouh.zombieplague2.registry.ZpItems.SCRAP_MATERIAL.get(), 1, 4));
        miscList.add(new ItemToSpawn(ru.bouh.zombieplague2.registry.ZpItems.MATCHES.get(), 1, 0.7F, 1));
        miscList.add(new ItemToSpawn(ru.bouh.zombieplague2.registry.ZpItems.BANDAGE.get(), 1, 2));
        blockList.add(new ItemToSpawn(net.minecraft.world.level.block.Blocks.STONE.asItem(), 6, 0.85F, 25));
        blockList.add(new ItemToSpawn(net.minecraft.world.level.block.Blocks.COBBLESTONE.asItem(), 6, 0.85F, 25));
        blockList.add(new ItemToSpawn(net.minecraft.world.level.block.Blocks.TORCH.asItem(), 1, 25));
        blockList.add(new ItemToSpawn(ru.bouh.zombieplague2.registry.ZpBlocks.TORCH2.get().asItem(), 2, 0.85F, 25));
        miscList.add(new ItemToSpawn(ru.bouh.zombieplague2.registry.ZpItems.PLATE.get(), 1, 10));
    }
}
