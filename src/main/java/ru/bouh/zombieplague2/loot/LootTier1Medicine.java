package ru.bouh.zombieplague2.loot;

import java.util.HashSet;
import java.util.Set;

/** Port of 1.7.10 LootTier1Medicine loot tables (static sets only; the loot-case blocks are not ported yet). */
public final class LootTier1Medicine {
    public static final Set<LootSpawnManager> lootManagerSet = new HashSet<>();
    private static final Set<ItemToSpawn> medList = new HashSet<>();

    static {
        lootManagerSet.add(new LootSpawnManager(medList, 1, 3, 0.03F, 100));
        medList.add(new ItemToSpawn(ru.bouh.zombieplague2.registry.ZpItems.BANDAGE.get(), 1, 16));
        medList.add(new ItemToSpawn(ru.bouh.zombieplague2.registry.ZpItems.AID_KIT.get(), 1, 4));
        medList.add(new ItemToSpawn(ru.bouh.zombieplague2.registry.ZpItems.AI2_KIT.get(), 1, 4));
        medList.add(new ItemToSpawn(ru.bouh.zombieplague2.registry.ZpItems.GOOD_VISION.get(), 1, 5));
        medList.add(new ItemToSpawn(ru.bouh.zombieplague2.registry.ZpItems.BLOOD_BAG.get(), 1, 2));
        medList.add(new ItemToSpawn(ru.bouh.zombieplague2.registry.ZpItems.ANTIHUNGER.get(), 1, 8));
        medList.add(new ItemToSpawn(ru.bouh.zombieplague2.registry.ZpItems.ANTIPOISON.get(), 1, 8));
        medList.add(new ItemToSpawn(ru.bouh.zombieplague2.registry.ZpItems.ANTIHEADACHE.get(), 1, 8));
        medList.add(new ItemToSpawn(ru.bouh.zombieplague2.registry.ZpItems.POISON.get(), 0.0F, 1.0F, 0.7F, 2));
        medList.add(new ItemToSpawn(ru.bouh.zombieplague2.registry.ZpItems.MORPHINE.get(), 1, 5));
        medList.add(new ItemToSpawn(ru.bouh.zombieplague2.registry.ZpItems.ANTITOXIN.get(), 1, 5));
        medList.add(new ItemToSpawn(ru.bouh.zombieplague2.registry.ZpItems.VODKA.get(), 1, 12));
        medList.add(new ItemToSpawn(ru.bouh.zombieplague2.registry.ZpItems.HEAL.get(), 1, 8));
        medList.add(new ItemToSpawn(ru.bouh.zombieplague2.registry.ZpItems.TIRE_PILL.get(), 1, 10));
        medList.add(new ItemToSpawn(ru.bouh.zombieplague2.registry.ZpItems.STIMULATOR.get(), 1, 2));
        medList.add(new ItemToSpawn(ru.bouh.zombieplague2.registry.ZpItems.BLOOD_MATERIAL.get(), 1, 1));
    }
}
