package ru.bouh.zombieplague2.loot;

import java.util.HashSet;
import java.util.Set;

/** Port of 1.7.10 LootTier1Ammo loot tables (static sets only; the loot-case blocks are not ported yet). */
public final class LootTier1Ammo {
    public static final Set<LootSpawnManager> lootManagerSet = new HashSet<>();
    private static final Set<ItemToSpawn> ammoList = new HashSet<>();
    private static final Set<ItemToSpawn> ammo2List = new HashSet<>();

    static {
        lootManagerSet.add(new LootSpawnManager(ammoList, 2, 5, 0.7F, 80));
        lootManagerSet.add(new LootSpawnManager(ammo2List, 1, 3, 0.3F, 20));
        ammoList.add(new ItemToSpawn(ru.bouh.zombieplague2.registry.ZpItems.AMMO_357M.get(), 16, 0.9F, 12));
        ammoList.add(new ItemToSpawn(ru.bouh.zombieplague2.registry.ZpItems.AMMO_45ACP.get(), 32, 0.9F, 20));
        ammoList.add(new ItemToSpawn(ru.bouh.zombieplague2.registry.ZpItems.AMMO_9MM.get(), 32, 0.9F, 12));
        ammoList.add(new ItemToSpawn(ru.bouh.zombieplague2.registry.ZpItems.AMMO_7_62X25.get(), 32, 0.9F, 12));
        ammoList.add(new ItemToSpawn(ru.bouh.zombieplague2.registry.ZpItems.AMMO_5_7X28.get(), 16, 0.9F, 10));
        ammoList.add(new ItemToSpawn(ru.bouh.zombieplague2.registry.ZpItems.AMMO_12.get(), 8, 0.9F, 10));
        ammoList.add(new ItemToSpawn(ru.bouh.zombieplague2.registry.ZpItems.AMMO_22LR.get(), 32, 0.9F, 16));
        ammoList.add(new ItemToSpawn(net.minecraft.world.item.Items.ARROW, 48, 0.9F, 8));
        ammo2List.add(new ItemToSpawn(ru.bouh.zombieplague2.registry.ZpItems.AMMO_5_45X39.get(), 16, 0.9F, 25));
        ammo2List.add(new ItemToSpawn(ru.bouh.zombieplague2.registry.ZpItems.AMMO_5_56X45.get(), 16, 0.9F, 25));
        ammo2List.add(new ItemToSpawn(ru.bouh.zombieplague2.registry.ZpItems.AMMO_7_62X39.get(), 16, 0.9F, 25));
        ammo2List.add(new ItemToSpawn(ru.bouh.zombieplague2.registry.ZpItems.AMMO_7_62X54R.get(), 8, 0.9F, 15));
        ammo2List.add(new ItemToSpawn(ru.bouh.zombieplague2.registry.ZpItems.AMMO_9X39.get(), 16, 0.9F, 10));
    }
}
