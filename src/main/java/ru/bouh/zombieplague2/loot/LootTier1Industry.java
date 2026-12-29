package ru.bouh.zombieplague2.loot;

import java.util.HashSet;
import java.util.Set;

/** Port of 1.7.10 LootTier1Industry loot tables (static sets only; the loot-case blocks are not ported yet). */
public final class LootTier1Industry {
    public static final Set<LootSpawnManager> lootManagerSet = new HashSet<>();
    private static final Set<ItemToSpawn> medList = new HashSet<>();
    private static final Set<ItemToSpawn> armorList = new HashSet<>();
    private static final Set<ItemToSpawn> specialList = new HashSet<>();
    private static final Set<ItemToSpawn> toolList = new HashSet<>();
    private static final Set<ItemToSpawn> miscList = new HashSet<>();

    static {
        lootManagerSet.add(new LootSpawnManager(medList, 1, 6));
        lootManagerSet.add(new LootSpawnManager(specialList, 1, 16));
        lootManagerSet.add(new LootSpawnManager(toolList, 1, 32));
        lootManagerSet.add(new LootSpawnManager(armorList, 1, 2, 0.3F, 8));
        lootManagerSet.add(new LootSpawnManager(miscList, 1, 38));
        armorList.add(new ItemToSpawn(ru.bouh.zombieplague2.registry.ZpItems.RAD_HELMET.get(), 1.0F, 0.84F, 9));
        armorList.add(new ItemToSpawn(ru.bouh.zombieplague2.registry.ZpItems.RAD_CHESTPLATE.get(), 1.0F, 0.84F, 9));
        armorList.add(new ItemToSpawn(ru.bouh.zombieplague2.registry.ZpItems.RAD_LEGGINGS.get(), 1.0F, 0.84F, 9));
        armorList.add(new ItemToSpawn(ru.bouh.zombieplague2.registry.ZpItems.RAD_BOOTS.get(), 1.0F, 0.84F, 9));
        armorList.add(new ItemToSpawn(ru.bouh.zombieplague2.registry.ZpItems.AQUALUNG_HELMET.get(), 1.0F, 0.84F, 16));
        armorList.add(new ItemToSpawn(ru.bouh.zombieplague2.registry.ZpItems.AQUALUNG_CHESTPLATE.get(), 1.0F, 0.84F, 16));
        armorList.add(new ItemToSpawn(ru.bouh.zombieplague2.registry.ZpItems.AQUALUNG_LEGGINGS.get(), 1.0F, 0.84F, 16));
        armorList.add(new ItemToSpawn(ru.bouh.zombieplague2.registry.ZpItems.AQUALUNG_BOOTS.get(), 1.0F, 0.84F, 16));
        toolList.add(new ItemToSpawn(ru.bouh.zombieplague2.registry.ZpItems.SCREWDRIVER.get(), 1.0F, 0.9F, 18));
        toolList.add(new ItemToSpawn(ru.bouh.zombieplague2.registry.ZpItems.HAMMER.get(), 1.0F, 0.9F, 18));
        toolList.add(new ItemToSpawn(ru.bouh.zombieplague2.registry.ZpItems.CROWBAR.get(), 1.0F, 0.9F, 12));
        toolList.add(new ItemToSpawn(ru.bouh.zombieplague2.registry.ZpItems.HATCHET.get(), 1.0F, 0.9F, 5));
        toolList.add(new ItemToSpawn(ru.bouh.zombieplague2.registry.ZpItems.SLEDGEHAMMER.get(), 1.0F, 0.9F, 5));
        toolList.add(new ItemToSpawn(net.minecraft.world.item.Items.IRON_PICKAXE, 1.0F, 0.9F, 12));
        toolList.add(new ItemToSpawn(net.minecraft.world.item.Items.STONE_PICKAXE, 1.0F, 0.9F, 16));
        toolList.add(new ItemToSpawn(ru.bouh.zombieplague2.registry.ZpItems.M_SCISSORS.get(), 1.0F, 0.9F, 6));
        toolList.add(new ItemToSpawn(ru.bouh.zombieplague2.registry.ZpItems.WRENCH.get(), 1.0F, 0.9F, 6));
        toolList.add(new ItemToSpawn(ru.bouh.zombieplague2.registry.ZpItems.ELECTRICIAN_KIT.get(), 1.0F, 0.8F, 2));
        miscList.add(new ItemToSpawn(ru.bouh.zombieplague2.registry.ZpItems.ARMATURE.get(), 1, 6));
        miscList.add(new ItemToSpawn(ru.bouh.zombieplague2.registry.ZpItems.STEEL_MATERIAL.get(), 1, 4));
        miscList.add(new ItemToSpawn(net.minecraft.world.item.Items.GUNPOWDER, 4, 0.5F, 8));
        miscList.add(new ItemToSpawn(ru.bouh.zombieplague2.registry.ZpItems.SOLID_FUEL.get(), 1, 2));
        miscList.add(new ItemToSpawn(ru.bouh.zombieplague2.registry.ZpItems.STEEL_INGOT.get(), 1, 1));
        miscList.add(new ItemToSpawn(ru.bouh.zombieplague2.registry.ZpItems.CBS.get(), 1.0F, 0.8F, 2));
        miscList.add(new ItemToSpawn(ru.bouh.zombieplague2.registry.ZpItems.OXYGEN.get(), 1.0F, 0.8F, 4));
        miscList.add(new ItemToSpawn(ru.bouh.zombieplague2.registry.ZpItems.DOSIMETER.get(), 1.0F, 0.8F, 4));
        miscList.add(new ItemToSpawn(ru.bouh.zombieplague2.registry.ZpItems.UPD_LEATHER.get(), 1, 4));
        miscList.add(new ItemToSpawn(ru.bouh.zombieplague2.registry.ZpItems.BOX_PAPER.get(), 1, 8));
        miscList.add(new ItemToSpawn(ru.bouh.zombieplague2.registry.ZpItems.TANNING.get(), 1, 1));
        miscList.add(new ItemToSpawn(ru.bouh.zombieplague2.registry.ZpItems.MANYSCRAP.get(), 1, 10));
        miscList.add(new ItemToSpawn(ru.bouh.zombieplague2.registry.ZpItems.MATCHES.get(), 1, 0.9F, 8));
        miscList.add(new ItemToSpawn(ru.bouh.zombieplague2.registry.ZpItems.CEMENT.get(), 1, 8));
        miscList.add(new ItemToSpawn(net.minecraft.world.item.Items.REDSTONE, 12, 0.7F, 4));
        miscList.add(new ItemToSpawn(net.minecraft.world.item.Items.LAVA_BUCKET, 1, 1));
        miscList.add(new ItemToSpawn(net.minecraft.world.item.Items.WATER_BUCKET, 1, 1));
        miscList.add(new ItemToSpawn(net.minecraft.world.item.Items.BUCKET, 1, 4));
        miscList.add(new ItemToSpawn(net.minecraft.world.item.Items.COAL, 8, 0.7F, 6));
        miscList.add(new ItemToSpawn(net.minecraft.world.item.Items.IRON_INGOT, 2, 0.5F, 2));
        miscList.add(new ItemToSpawn(net.minecraft.world.item.Items.GOLD_INGOT, 2, 0.5F, 2));
        miscList.add(new ItemToSpawn(ru.bouh.zombieplague2.registry.ZpItems.RAW_IRON.get(), 2, 0.5F, 2));
        miscList.add(new ItemToSpawn(ru.bouh.zombieplague2.registry.ZpItems.RAW_GOLD.get(), 2, 0.5F, 2));
        miscList.add(new ItemToSpawn(ru.bouh.zombieplague2.registry.ZpItems.RAW_COPPER.get(), 2, 0.5F, 2));
        miscList.add(new ItemToSpawn(ru.bouh.zombieplague2.registry.ZpItems.COPPER_INGOT.get(), 2, 0.5F, 2));
        miscList.add(new ItemToSpawn(ru.bouh.zombieplague2.registry.ZpItems.BRASS_MATERIAL.get(), 3, 0.5F, 2));
        medList.add(new ItemToSpawn(ru.bouh.zombieplague2.registry.ZpItems.BANDAGE.get(), 1, 84));
        medList.add(new ItemToSpawn(ru.bouh.zombieplague2.registry.ZpItems.AI2_KIT.get(), 1, 8));
        medList.add(new ItemToSpawn(ru.bouh.zombieplague2.registry.ZpItems.AID_KIT.get(), 1, 6));
        medList.add(new ItemToSpawn(ru.bouh.zombieplague2.registry.ZpItems.POISON.get(), 0.0F, 1.0F, 0.9F, 2));
        specialList.add(new ItemToSpawn(ru.bouh.zombieplague2.registry.ZpItems.GASMASK.get(), 1.0F, 0.85F, 12));
        specialList.add(new ItemToSpawn(net.minecraft.world.item.Items.GLOWSTONE_DUST, 4, 0.3F, 8));
        specialList.add(new ItemToSpawn(ru.bouh.zombieplague2.registry.ZpItems.CHEMICALS1_A.get(), 1, 1));
        specialList.add(new ItemToSpawn(ru.bouh.zombieplague2.registry.ZpItems.CHEMICALS1_B.get(), 1, 1));
        specialList.add(new ItemToSpawn(ru.bouh.zombieplague2.registry.ZpItems.CHEMICALS1_C.get(), 0.0F, 1.0F, 0.98F, 2));
        specialList.add(new ItemToSpawn(ru.bouh.zombieplague2.registry.ZpItems.TOXICWATER_BUCKET.get(), 1, 3));
        specialList.add(new ItemToSpawn(ru.bouh.zombieplague2.registry.ZpItems.BLOOD_MATERIAL.get(), 1, 3));
        specialList.add(new ItemToSpawn(ru.bouh.zombieplague2.registry.ZpItems.CHEMRES.get(), 1, 2));
        specialList.add(new ItemToSpawn(ru.bouh.zombieplague2.registry.ZpItems.ELECTRONIC.get(), 1, 8));
        specialList.add(new ItemToSpawn(ru.bouh.zombieplague2.registry.ZpItems.BATTERY.get(), 1, 8));
        specialList.add(new ItemToSpawn(ru.bouh.zombieplague2.registry.ZpItems.COILS.get(), 1, 8));
        specialList.add(new ItemToSpawn(ru.bouh.zombieplague2.registry.ZpItems.ACID.get(), 1, 20));
        specialList.add(new ItemToSpawn(ru.bouh.zombieplague2.registry.ZpItems.HOLYWATER.get(), 1, 22));
        specialList.add(new ItemToSpawn(ru.bouh.zombieplague2.registry.ZpItems.TNT.get(), 1, 2));
    }
}
