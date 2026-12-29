package ru.bouh.zombieplague2.loot;

import java.util.HashSet;
import java.util.Set;

/** Port of 1.7.10 LootTier2Ammo loot tables (static sets only; the loot-case blocks are not ported yet). */
public final class LootTier2Ammo {
    public static final Set<LootSpawnManager> lootManagerSet = new HashSet<>();
    private static final Set<ItemToSpawn> ammoList = new HashSet<>();
    private static final Set<ItemToSpawn> ammo2List = new HashSet<>();

    static {
        lootManagerSet.add(new LootSpawnManager(ammoList, 3, 6, 0.8F, 20));
        lootManagerSet.add(new LootSpawnManager(ammo2List, 2, 4, 0.6F, 80));
        ammoList.add(new ItemToSpawn(ru.bouh.zombieplague2.registry.ZpItems.AMMO_357M.get(), 16, 0.9F, 12));
        ammoList.add(new ItemToSpawn(ru.bouh.zombieplague2.registry.ZpItems.AMMO_45ACP.get(), 32, 0.9F, 20));
        ammoList.add(new ItemToSpawn(ru.bouh.zombieplague2.registry.ZpItems.AMMO_9MM.get(), 32, 0.9F, 12));
        ammoList.add(new ItemToSpawn(ru.bouh.zombieplague2.registry.ZpItems.AMMO_7_62X25.get(), 32, 0.9F, 12));
        ammoList.add(new ItemToSpawn(ru.bouh.zombieplague2.registry.ZpItems.AMMO_5_7X28.get(), 16, 0.9F, 10));
        ammoList.add(new ItemToSpawn(ru.bouh.zombieplague2.registry.ZpItems.AMMO_12.get(), 12, 0.9F, 10));
        ammoList.add(new ItemToSpawn(ru.bouh.zombieplague2.registry.ZpItems.AMMO_22LR.get(), 32, 0.9F, 16));
        ammoList.add(new ItemToSpawn(net.minecraft.world.item.Items.ARROW, 32, 0.9F, 7));
        ammoList.add(new ItemToSpawn(ru.bouh.zombieplague2.registry.ZpItems.AMMO_FLARE.get(), 1, 1));
        ammo2List.add(new ItemToSpawn(ru.bouh.zombieplague2.registry.ZpItems.AMMO_5_45X39.get(), 32, 0.9F, 18));
        ammo2List.add(new ItemToSpawn(ru.bouh.zombieplague2.registry.ZpItems.AMMO_5_56X45.get(), 32, 0.9F, 18));
        ammo2List.add(new ItemToSpawn(ru.bouh.zombieplague2.registry.ZpItems.AMMO_7_62X39.get(), 32, 0.9F, 18));
        ammo2List.add(new ItemToSpawn(ru.bouh.zombieplague2.registry.ZpItems.AMMO_7_62X54R.get(), 24, 0.9F, 14));
        ammo2List.add(new ItemToSpawn(ru.bouh.zombieplague2.registry.ZpItems.AMMO_9X39.get(), 24, 0.9F, 13));
        ammo2List.add(new ItemToSpawn(ru.bouh.zombieplague2.registry.ZpItems.AMMO_308WIN.get(), 12, 0.9F, 8));
        ammo2List.add(new ItemToSpawn(ru.bouh.zombieplague2.registry.ZpItems.AMMO_50BMG.get(), 4, 0.9F, 5));
        ammo2List.add(new ItemToSpawn(ru.bouh.zombieplague2.registry.ZpItems.AMMO_ROCKET.get(), 1, 2));
        ammo2List.add(new ItemToSpawn(ru.bouh.zombieplague2.registry.ZpItems.AMMO_GRENADE40MM.get(), 1, 2));
        ammo2List.add(new ItemToSpawn(ru.bouh.zombieplague2.registry.ZpItems.AMMO_WOG25.get(), 1, 2));
    }
}
