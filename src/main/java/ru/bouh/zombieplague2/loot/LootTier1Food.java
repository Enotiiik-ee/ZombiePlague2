package ru.bouh.zombieplague2.loot;

import java.util.HashSet;
import java.util.Set;

/** Port of 1.7.10 LootTier1Food loot tables (static sets only; the loot-case blocks are not ported yet). */
public final class LootTier1Food {
    public static final Set<LootSpawnManager> lootManagerSet = new HashSet<>();
    private static final Set<ItemToSpawn> foodList = new HashSet<>();
    private static final Set<ItemToSpawn> food2List = new HashSet<>();
    private static final Set<ItemToSpawn> drinkList = new HashSet<>();
    private static final Set<ItemToSpawn> drink2List = new HashSet<>();

    static {
        lootManagerSet.add(new LootSpawnManager(foodList, 1, 4, 0.5F, 45));
        lootManagerSet.add(new LootSpawnManager(food2List, 1, 5));
        lootManagerSet.add(new LootSpawnManager(drinkList, 1, 4, 0.5F, 45));
        lootManagerSet.add(new LootSpawnManager(drink2List, 1, 5));
        foodList.add(new ItemToSpawn(net.minecraft.world.item.Items.APPLE, 1, 5));
        foodList.add(new ItemToSpawn(ru.bouh.zombieplague2.registry.ZpItems.HOTDOG.get(), 1, 5));
        foodList.add(new ItemToSpawn(net.minecraft.world.item.Items.BREAD, 1, 5));
        foodList.add(new ItemToSpawn(net.minecraft.world.item.Items.PORKCHOP, 1, 5));
        foodList.add(new ItemToSpawn(ru.bouh.zombieplague2.registry.ZpItems.JAM.get(), 1, 5));
        foodList.add(new ItemToSpawn(ru.bouh.zombieplague2.registry.ZpItems.BURGER.get(), 1, 1.0F, 5));
        foodList.add(new ItemToSpawn(net.minecraft.world.item.Items.MELON_SLICE, 1, 5));
        foodList.add(new ItemToSpawn(net.minecraft.world.item.Items.BEEF, 1, 5));
        foodList.add(new ItemToSpawn(net.minecraft.world.item.Items.CHICKEN, 1, 5));
        foodList.add(new ItemToSpawn(net.minecraft.world.item.Items.CARROT, 1, 5));
        foodList.add(new ItemToSpawn(net.minecraft.world.item.Items.POTATO, 1, 5));
        foodList.add(new ItemToSpawn(ru.bouh.zombieplague2.registry.ZpItems.DONUT.get(), 1, 5));
        foodList.add(new ItemToSpawn(net.minecraft.world.item.Items.PUMPKIN_PIE, 1, 5));
        foodList.add(new ItemToSpawn(ru.bouh.zombieplague2.registry.ZpItems.ORANGE.get(), 1, 5));
        foodList.add(new ItemToSpawn(ru.bouh.zombieplague2.registry.ZpItems.BANANA.get(), 1, 5));
        foodList.add(new ItemToSpawn(ru.bouh.zombieplague2.registry.ZpItems.FISH_CANNED.get(), 1, 5));
        foodList.add(new ItemToSpawn(new net.minecraft.world.item.Item[]{net.minecraft.world.item.Items.COD, net.minecraft.world.item.Items.SALMON, net.minecraft.world.item.Items.TROPICAL_FISH}, 1, 5));
        foodList.add(new ItemToSpawn(new net.minecraft.world.item.Item[]{ru.bouh.zombieplague2.registry.ZpItems.CARP.get(), ru.bouh.zombieplague2.registry.ZpItems.CATFISH.get(), ru.bouh.zombieplague2.registry.ZpItems.TUNA.get(), ru.bouh.zombieplague2.registry.ZpItems.JELLYFISH.get(), ru.bouh.zombieplague2.registry.ZpItems.LEECH.get()}, 1, 5));
        foodList.add(new ItemToSpawn(ru.bouh.zombieplague2.registry.ZpItems.ANANAS.get(), 1, 5));
        foodList.add(new ItemToSpawn(ru.bouh.zombieplague2.registry.ZpItems.PEA.get(), 1, 5));
        food2List.add(new ItemToSpawn(ru.bouh.zombieplague2.registry.ZpItems.SOUP.get(), 1, 20));
        food2List.add(new ItemToSpawn(net.minecraft.world.item.Items.COOKED_BEEF, 1, 15));
        food2List.add(new ItemToSpawn(net.minecraft.world.item.Items.COOKED_PORKCHOP, 1, 15));
        food2List.add(new ItemToSpawn(net.minecraft.world.item.Items.COOKED_CHICKEN, 1, 15));
        food2List.add(new ItemToSpawn(net.minecraft.world.item.Items.COOKED_PORKCHOP, 1, 15));
        food2List.add(new ItemToSpawn(new net.minecraft.world.item.Item[]{net.minecraft.world.item.Items.COOKED_COD, net.minecraft.world.item.Items.COOKED_SALMON}, 1, 10));
        food2List.add(new ItemToSpawn(new net.minecraft.world.item.Item[]{ru.bouh.zombieplague2.registry.ZpItems.CARP_FRIED.get(), ru.bouh.zombieplague2.registry.ZpItems.CATFISH_FRIED.get(), ru.bouh.zombieplague2.registry.ZpItems.TUNA_FRIED.get()}, 1, 10));
        drinkList.add(new ItemToSpawn(ru.bouh.zombieplague2.registry.ZpItems.WATER.get(), 1, 30));
        drinkList.add(new ItemToSpawn(ru.bouh.zombieplague2.registry.ZpItems.COLA.get(), 1, 35));
        drinkList.add(new ItemToSpawn(ru.bouh.zombieplague2.registry.ZpItems.PEPSI.get(), 1, 35));
        drink2List.add(new ItemToSpawn(ru.bouh.zombieplague2.registry.ZpItems.NUKA_COLA.get(), 1, 1));
        drink2List.add(new ItemToSpawn(ru.bouh.zombieplague2.registry.ZpItems.VODKA.get(), 1, 24));
        drink2List.add(new ItemToSpawn(ru.bouh.zombieplague2.registry.ZpItems.BEER.get(), 1, 35));
        drink2List.add(new ItemToSpawn(ru.bouh.zombieplague2.registry.ZpItems.BURN.get(), 1, 40));
    }
}
