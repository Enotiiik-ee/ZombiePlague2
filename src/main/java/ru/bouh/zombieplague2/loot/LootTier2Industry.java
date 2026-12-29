package ru.bouh.zombieplague2.loot;

import java.util.HashSet;
import java.util.Set;

/** Port of 1.7.10 LootTier2Industry loot tables (static sets only; the loot-case blocks are not ported yet). */
public final class LootTier2Industry {
    public static final Set<LootSpawnManager> lootManagerSet = new HashSet<>();
    private static final Set<ItemToSpawn> medList = new HashSet<>();
    private static final Set<ItemToSpawn> armorList = new HashSet<>();
    private static final Set<ItemToSpawn> specialList = new HashSet<>();
    private static final Set<ItemToSpawn> toolList = new HashSet<>();
    private static final Set<ItemToSpawn> miscList = new HashSet<>();

    static {
        lootManagerSet.add(new LootSpawnManager(medList, 1, 8));
        lootManagerSet.add(new LootSpawnManager(specialList, 1, 24));
        lootManagerSet.add(new LootSpawnManager(toolList, 1, 24));
        lootManagerSet.add(new LootSpawnManager(armorList, 1, 14));
        lootManagerSet.add(new LootSpawnManager(miscList, 1, 30));
        armorList.add(new ItemToSpawn(ru.bouh.zombieplague2.registry.ZpItems.RAD_HELMET.get(), 1.0F, 0.865F, 8));
        armorList.add(new ItemToSpawn(ru.bouh.zombieplague2.registry.ZpItems.RAD_CHESTPLATE.get(), 1.0F, 0.865F, 8));
        armorList.add(new ItemToSpawn(ru.bouh.zombieplague2.registry.ZpItems.RAD_LEGGINGS.get(), 1.0F, 0.865F, 8));
        armorList.add(new ItemToSpawn(ru.bouh.zombieplague2.registry.ZpItems.RAD_BOOTS.get(), 1.0F, 0.865F, 8));
        armorList.add(new ItemToSpawn(ru.bouh.zombieplague2.registry.ZpItems.AQUALUNG_HELMET.get(), 1.0F, 0.865F, 14));
        armorList.add(new ItemToSpawn(ru.bouh.zombieplague2.registry.ZpItems.AQUALUNG_CHESTPLATE.get(), 1.0F, 0.865F, 14));
        armorList.add(new ItemToSpawn(ru.bouh.zombieplague2.registry.ZpItems.AQUALUNG_LEGGINGS.get(), 1.0F, 0.865F, 14));
        armorList.add(new ItemToSpawn(ru.bouh.zombieplague2.registry.ZpItems.AQUALUNG_BOOTS.get(), 1.0F, 0.865F, 14));
        armorList.add(new ItemToSpawn(ru.bouh.zombieplague2.registry.ZpItems.INDCOSTUME_HELMET.get(), 1.0F, 0.865F, 3));
        armorList.add(new ItemToSpawn(ru.bouh.zombieplague2.registry.ZpItems.INDCOSTUME_CHESTPLATE.get(), 1.0F, 0.865F, 3));
        armorList.add(new ItemToSpawn(ru.bouh.zombieplague2.registry.ZpItems.INDCOSTUME_LEGGINGS.get(), 1.0F, 0.865F, 3));
        armorList.add(new ItemToSpawn(ru.bouh.zombieplague2.registry.ZpItems.INDCOSTUME_BOOTS.get(), 1.0F, 0.865F, 3));
        toolList.add(new ItemToSpawn(ru.bouh.zombieplague2.registry.ZpItems.SCREWDRIVER.get(), 1.0F, 0.9F, 12));
        toolList.add(new ItemToSpawn(ru.bouh.zombieplague2.registry.ZpItems.HAMMER.get(), 1.0F, 0.9F, 12));
        toolList.add(new ItemToSpawn(ru.bouh.zombieplague2.registry.ZpItems.HATCHET.get(), 1.0F, 0.9F, 6));
        toolList.add(new ItemToSpawn(ru.bouh.zombieplague2.registry.ZpItems.SLEDGEHAMMER.get(), 1.0F, 0.9F, 6));
        toolList.add(new ItemToSpawn(ru.bouh.zombieplague2.registry.ZpItems.WRENCH.get(), 1.0F, 0.95F, 8));
        toolList.add(new ItemToSpawn(ru.bouh.zombieplague2.registry.ZpItems.M_SCISSORS.get(), 1.0F, 0.9F, 8));
        toolList.add(new ItemToSpawn(ru.bouh.zombieplague2.registry.ZpItems.STEEL_PICKAXE.get(), 1.0F, 0.9F, 12));
        toolList.add(new ItemToSpawn(ru.bouh.zombieplague2.registry.ZpItems.STEEL_AXE.get(), 1.0F, 0.9F, 12));
        toolList.add(new ItemToSpawn(net.minecraft.world.item.Items.DIAMOND_AXE, 1.0F, 0.9F, 10));
        toolList.add(new ItemToSpawn(net.minecraft.world.item.Items.DIAMOND_PICKAXE, 1.0F, 0.9F, 10));
        toolList.add(new ItemToSpawn(ru.bouh.zombieplague2.registry.ZpItems.ELECTRICIAN_KIT.get(), 1.0F, 0.8F, 4));
        miscList.add(new ItemToSpawn(ru.bouh.zombieplague2.registry.ZpItems.STEEL_INGOT.get(), 1, 4));
        miscList.add(new ItemToSpawn(ru.bouh.zombieplague2.registry.ZpItems.CBS.get(), 1.0F, 0.8F, 4));
        miscList.add(new ItemToSpawn(ru.bouh.zombieplague2.registry.ZpItems.OXYGEN.get(), 1.0F, 0.8F, 4));
        miscList.add(new ItemToSpawn(ru.bouh.zombieplague2.registry.ZpItems.DOSIMETER.get(), 1.0F, 0.8F, 5));
        miscList.add(new ItemToSpawn(ru.bouh.zombieplague2.registry.ZpItems.UPD_LEATHER.get(), 1, 10));
        miscList.add(new ItemToSpawn(ru.bouh.zombieplague2.registry.ZpItems.TANNING.get(), 1, 2));
        miscList.add(new ItemToSpawn(ru.bouh.zombieplague2.registry.ZpItems.CEMENT.get(), 1, 15));
        miscList.add(new ItemToSpawn(net.minecraft.world.item.Items.LAVA_BUCKET, 1, 1));
        miscList.add(new ItemToSpawn(net.minecraft.world.item.Items.WATER_BUCKET, 1, 1));
        miscList.add(new ItemToSpawn(net.minecraft.world.item.Items.REDSTONE, 16, 0.7F, 2));
        miscList.add(new ItemToSpawn(net.minecraft.world.item.Items.COAL, 16, 0.8F, 4));
        miscList.add(new ItemToSpawn(net.minecraft.world.item.Items.IRON_INGOT, 2, 0.65F, 4));
        miscList.add(new ItemToSpawn(net.minecraft.world.item.Items.GOLD_INGOT, 1, 4));
        miscList.add(new ItemToSpawn(ru.bouh.zombieplague2.registry.ZpItems.RAW_IRON.get(), 2, 0.65F, 4));
        miscList.add(new ItemToSpawn(ru.bouh.zombieplague2.registry.ZpItems.RAW_GOLD.get(), 1, 4));
        miscList.add(new ItemToSpawn(ru.bouh.zombieplague2.registry.ZpItems.BRASS_MATERIAL.get(), 6, 0.82F, 2));
        miscList.add(new ItemToSpawn(net.minecraft.world.item.Items.DIAMOND, 1, 5));
        miscList.add(new ItemToSpawn(net.minecraft.world.item.Items.EMERALD, 1, 5));
        miscList.add(new ItemToSpawn(ru.bouh.zombieplague2.registry.ZpItems.MATCHES.get(), 1, 0.95F, 4));
        miscList.add(new ItemToSpawn(ru.bouh.zombieplague2.registry.ZpItems.ELECTRONIC.get(), 1, 8));
        miscList.add(new ItemToSpawn(ru.bouh.zombieplague2.registry.ZpItems.BATTERY.get(), 1, 4));
        miscList.add(new ItemToSpawn(ru.bouh.zombieplague2.registry.ZpItems.COILS.get(), 1, 4));
        medList.add(new ItemToSpawn(ru.bouh.zombieplague2.registry.ZpItems.BANDAGE.get(), 1, 64));
        medList.add(new ItemToSpawn(ru.bouh.zombieplague2.registry.ZpItems.AI2_KIT.get(), 1, 10));
        medList.add(new ItemToSpawn(ru.bouh.zombieplague2.registry.ZpItems.AID_KIT.get(), 1, 10));
        medList.add(new ItemToSpawn(ru.bouh.zombieplague2.registry.ZpItems.NUKA_COLA.get(), 1, 7));
        medList.add(new ItemToSpawn(ru.bouh.zombieplague2.registry.ZpItems.POISON.get(), 0.0F, 1.0F, 0.9F, 8));
        medList.add(new ItemToSpawn(ru.bouh.zombieplague2.registry.ZpItems.ANTIRADIATION_PILL.get(), 1, 1));
        specialList.add(new ItemToSpawn(ru.bouh.zombieplague2.registry.ZpItems.GASMASK.get(), 1.0F, 0.85F, 10));
        specialList.add(new ItemToSpawn(net.minecraft.world.item.Items.GLOWSTONE_DUST, 6, 0.6F, 10));
        specialList.add(new ItemToSpawn(ru.bouh.zombieplague2.registry.ZpBlocks.URANIUM.get().asItem(), 2, 0.1F, 2));
        specialList.add(new ItemToSpawn(net.minecraft.world.item.Items.GUNPOWDER, 6, 0.7F, 6));
        specialList.add(new ItemToSpawn(ru.bouh.zombieplague2.registry.ZpItems.TOXICWATER_BUCKET.get(), 1, 8));
        specialList.add(new ItemToSpawn(ru.bouh.zombieplague2.registry.ZpItems.ACID_BUCKET.get(), 1, 2));
        specialList.add(new ItemToSpawn(ru.bouh.zombieplague2.registry.ZpItems.CHEMICALS2.get(), 1.0F, 1.0F, 1.0F, 1));
        specialList.add(new ItemToSpawn(ru.bouh.zombieplague2.registry.ZpItems.CHEMICALS1_A.get(), 1, 4));
        specialList.add(new ItemToSpawn(ru.bouh.zombieplague2.registry.ZpItems.CHEMICALS1.get(), 0.0F, 1.0F, 0.98F, 2));
        specialList.add(new ItemToSpawn(ru.bouh.zombieplague2.registry.ZpItems.CHEMICALS1_B.get(), 1, 4));
        specialList.add(new ItemToSpawn(ru.bouh.zombieplague2.registry.ZpItems.CHEMICALS1_C.get(), 0.0F, 1.0F, 0.98F, 4));
        specialList.add(new ItemToSpawn(ru.bouh.zombieplague2.registry.ZpItems.BLOOD_MATERIAL.get(), 1, 5));
        specialList.add(new ItemToSpawn(ru.bouh.zombieplague2.registry.ZpItems.CHEMRES.get(), 1, 8));
        specialList.add(new ItemToSpawn(ru.bouh.zombieplague2.registry.ZpItems.TNT.get(), 1, 4));
        specialList.add(new ItemToSpawn(ru.bouh.zombieplague2.registry.ZpItems.ACID.get(), 1, 16));
        specialList.add(new ItemToSpawn(ru.bouh.zombieplague2.registry.ZpItems.HOLYWATER.get(), 1, 14));
    }
}
