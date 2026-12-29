package ru.bouh.zombieplague2.loot;

import java.util.HashSet;
import java.util.Set;

/** Port of 1.7.10 LootTier2Medicine loot tables (static sets only; the loot-case blocks are not ported yet). */
public final class LootTier2Medicine {
    public static final Set<LootSpawnManager> lootManagerSet = new HashSet<>();
    private static final Set<ItemToSpawn> medList = new HashSet<>();
    private static final Set<ItemToSpawn> med2List = new HashSet<>();

    static {
        lootManagerSet.add(new LootSpawnManager(medList, 1, 2, 0.02F, 80));
        lootManagerSet.add(new LootSpawnManager(med2List, 1, 20));
        medList.add(new ItemToSpawn(ru.bouh.zombieplague2.registry.ZpItems.BANDAGE.get(), 1, 15));
        medList.add(new ItemToSpawn(ru.bouh.zombieplague2.registry.ZpItems.AID_KIT.get(), 1, 8));
        medList.add(new ItemToSpawn(ru.bouh.zombieplague2.registry.ZpItems.GOOD_VISION.get(), 1, 4));
        medList.add(new ItemToSpawn(ru.bouh.zombieplague2.registry.ZpItems.BLOOD_BAG.get(), 1, 2));
        medList.add(new ItemToSpawn(ru.bouh.zombieplague2.registry.ZpItems.ANTIHUNGER.get(), 1, 10));
        medList.add(new ItemToSpawn(ru.bouh.zombieplague2.registry.ZpItems.ANTIPOISON.get(), 1, 10));
        medList.add(new ItemToSpawn(ru.bouh.zombieplague2.registry.ZpItems.ANTIHEADACHE.get(), 1, 10));
        medList.add(new ItemToSpawn(ru.bouh.zombieplague2.registry.ZpItems.POISON.get(), 0.0F, 1.0F, 0.9F, 4));
        medList.add(new ItemToSpawn(ru.bouh.zombieplague2.registry.ZpItems.MORPHINE.get(), 1, 8));
        medList.add(new ItemToSpawn(ru.bouh.zombieplague2.registry.ZpItems.ANTITOXIN.get(), 1, 5));
        medList.add(new ItemToSpawn(ru.bouh.zombieplague2.registry.ZpItems.VODKA.get(), 1, 12));
        medList.add(new ItemToSpawn(ru.bouh.zombieplague2.registry.ZpItems.HEAL.get(), 1, 8));
        medList.add(new ItemToSpawn(ru.bouh.zombieplague2.registry.ZpItems.STIMULATOR.get(), 1, 2));
        medList.add(new ItemToSpawn(ru.bouh.zombieplague2.registry.ZpItems.BLOOD_MATERIAL.get(), 1, 2));
        med2List.add(new ItemToSpawn(ru.bouh.zombieplague2.registry.ZpItems.ADRENALINE.get(), 1, 14));
        med2List.add(new ItemToSpawn(ru.bouh.zombieplague2.registry.ZpItems.AI2_KIT.get(), 1, 20));
        med2List.add(new ItemToSpawn(ru.bouh.zombieplague2.registry.ZpItems.NIGHT_VISION_PILL.get(), 1, 10));
        med2List.add(new ItemToSpawn(ru.bouh.zombieplague2.registry.ZpItems.STEROID.get(), 1, 5));
        med2List.add(new ItemToSpawn(ru.bouh.zombieplague2.registry.ZpItems.BLIND_SYRINGE.get(), 1, 5));
        med2List.add(new ItemToSpawn(ru.bouh.zombieplague2.registry.ZpItems.ANTIDOTE_SYRINGE.get(), 1, 10));
        med2List.add(new ItemToSpawn(ru.bouh.zombieplague2.registry.ZpItems.HEROIN.get(), 1, 9));
        med2List.add(new ItemToSpawn(ru.bouh.zombieplague2.registry.ZpItems.VIRUS_SYRINGE.get(), 1, 5));
        med2List.add(new ItemToSpawn(ru.bouh.zombieplague2.registry.ZpItems.COKE.get(), 1, 9));
        med2List.add(new ItemToSpawn(ru.bouh.zombieplague2.registry.ZpItems.METH.get(), 1, 9));
        med2List.add(new ItemToSpawn(ru.bouh.zombieplague2.registry.ZpItems.ANTIRADIATION_PILL.get(), 1, 4));
    }
}
