package ru.bouh.zombieplague2.loot;

import java.util.HashSet;
import java.util.Set;

/** Port of 1.7.10 LootTier1Police loot tables (static sets only; the loot-case blocks are not ported yet). */
public final class LootTier1Police {
    public static final Set<LootSpawnManager> lootManagerSet = new HashSet<>();
    private static final Set<ItemToSpawn> gunList = new HashSet<>();
    private static final Set<ItemToSpawn> ammoList = new HashSet<>();
    private static final Set<ItemToSpawn> medList = new HashSet<>();
    private static final Set<ItemToSpawn> armorList = new HashSet<>();
    private static final Set<ItemToSpawn> specialList = new HashSet<>();
    private static final Set<ItemToSpawn> toolList = new HashSet<>();
    private static final Set<ItemToSpawn> miscList = new HashSet<>();
    private static final Set<ItemToSpawn> modList = new HashSet<>();

    static {
        lootManagerSet.add(new LootSpawnManager(gunList, 1, 16));
        lootManagerSet.add(new LootSpawnManager(ammoList, 1, 4, 0.2F, 12));
        lootManagerSet.add(new LootSpawnManager(medList, 1, 6));
        lootManagerSet.add(new LootSpawnManager(specialList, 1, 8));
        lootManagerSet.add(new LootSpawnManager(toolList, 1, 20));
        lootManagerSet.add(new LootSpawnManager(armorList, 1, 2, 0.3F, 12));
        lootManagerSet.add(new LootSpawnManager(miscList, 1, 2, 0.1F, 24));
        lootManagerSet.add(new LootSpawnManager(modList, 1, 2));
        gunList.add(new ItemToSpawn(ru.bouh.zombieplague2.items.gun.ZpGuns.PM.get(), 1.0F, 0.86F, 12));
        gunList.add(new ItemToSpawn(ru.bouh.zombieplague2.items.gun.ZpGuns.MINI_UZI.get(), 1.0F, 0.86F, 6));
        gunList.add(new ItemToSpawn(ru.bouh.zombieplague2.items.gun.ZpGuns.MAC10.get(), 1.0F, 0.86F, 6));
        gunList.add(new ItemToSpawn(ru.bouh.zombieplague2.items.gun.ZpGuns.PYTHON.get(), 1.0F, 0.86F, 3));
        gunList.add(new ItemToSpawn(ru.bouh.zombieplague2.items.gun.ZpGuns.M1894.get(), 1.0F, 0.86F, 3));
        gunList.add(new ItemToSpawn(ru.bouh.zombieplague2.items.gun.ZpGuns.TT.get(), 1.0F, 0.86F, 14));
        gunList.add(new ItemToSpawn(ru.bouh.zombieplague2.items.gun.ZpGuns.REM870.get(), 1.0F, 0.86F, 4));
        gunList.add(new ItemToSpawn(ru.bouh.zombieplague2.items.gun.ZpGuns.GLOCK18.get(), 1.0F, 0.86F, 10));
        gunList.add(new ItemToSpawn(ru.bouh.zombieplague2.items.gun.ZpGuns.MINI14.get(), 1.0F, 0.86F, 4));
        gunList.add(new ItemToSpawn(ru.bouh.zombieplague2.items.gun.ZpGuns.SCOUT.get(), 1.0F, 0.86F, 4));
        gunList.add(new ItemToSpawn(ru.bouh.zombieplague2.items.gun.ZpGuns.MP5.get(), 1.0F, 0.86F, 4));
        gunList.add(new ItemToSpawn(ru.bouh.zombieplague2.items.gun.ZpGuns.UMP45.get(), 1.0F, 0.86F, 5));
        gunList.add(new ItemToSpawn(ru.bouh.zombieplague2.items.gun.ZpGuns.BIZON.get(), 1.0F, 0.86F, 4));
        gunList.add(new ItemToSpawn(ru.bouh.zombieplague2.items.gun.ZpGuns.AKSU.get(), 1.0F, 0.86F, 2));
        gunList.add(new ItemToSpawn(ru.bouh.zombieplague2.items.gun.ZpGuns.P90.get(), 1.0F, 0.86F, 4));
        gunList.add(new ItemToSpawn(ru.bouh.zombieplague2.items.gun.ZpGuns.M1911.get(), 1.0F, 0.86F, 14));
        gunList.add(new ItemToSpawn(ru.bouh.zombieplague2.items.gun.ZpGuns.M24.get(), 1.0F, 0.86F, 1));
        ammoList.add(new ItemToSpawn(ru.bouh.zombieplague2.registry.ZpItems.AMMO_5_45X39.get(), 16, 0.88F, 7));
        ammoList.add(new ItemToSpawn(ru.bouh.zombieplague2.registry.ZpItems.AMMO_357M.get(), 16, 0.88F, 15));
        ammoList.add(new ItemToSpawn(ru.bouh.zombieplague2.registry.ZpItems.AMMO_7_62X25.get(), 26, 0.88F, 18));
        ammoList.add(new ItemToSpawn(ru.bouh.zombieplague2.registry.ZpItems.AMMO_45ACP.get(), 26, 0.88F, 18));
        ammoList.add(new ItemToSpawn(ru.bouh.zombieplague2.registry.ZpItems.AMMO_9MM.get(), 26, 0.88F, 18));
        ammoList.add(new ItemToSpawn(ru.bouh.zombieplague2.registry.ZpItems.AMMO_5_56X45.get(), 12, 0.88F, 7));
        ammoList.add(new ItemToSpawn(ru.bouh.zombieplague2.registry.ZpItems.AMMO_7_62X39.get(), 12, 0.88F, 7));
        ammoList.add(new ItemToSpawn(ru.bouh.zombieplague2.registry.ZpItems.AMMO_12.get(), 4, 0.86F, 10));
        armorList.add(new ItemToSpawn(ru.bouh.zombieplague2.registry.ZpItems.KEVLAR_HELMET.get(), 1.0F, 0.85F, 8));
        armorList.add(new ItemToSpawn(ru.bouh.zombieplague2.registry.ZpItems.KEVLAR_VEST.get(), 1.0F, 0.85F, 8));
        armorList.add(new ItemToSpawn(net.minecraft.world.item.Items.IRON_HELMET, 1.0F, 0.85F, 21));
        armorList.add(new ItemToSpawn(net.minecraft.world.item.Items.IRON_CHESTPLATE, 1.0F, 0.85F, 21));
        armorList.add(new ItemToSpawn(net.minecraft.world.item.Items.IRON_LEGGINGS, 1.0F, 0.85F, 21));
        armorList.add(new ItemToSpawn(net.minecraft.world.item.Items.IRON_BOOTS, 1.0F, 0.85F, 21));
        toolList.add(new ItemToSpawn(ru.bouh.zombieplague2.registry.ZpItems.POLICE_CLUB.get(), 1.0F, 0.9F, 40));
        toolList.add(new ItemToSpawn(ru.bouh.zombieplague2.registry.ZpItems.IRON_CLUB.get(), 1.0F, 0.9F, 35));
        toolList.add(new ItemToSpawn(net.minecraft.world.item.Items.IRON_SWORD, 1.0F, 0.9F, 25));
        miscList.add(new ItemToSpawn(ru.bouh.zombieplague2.registry.ZpItems.STEEL_MATERIAL.get(), 1, 0.2F, 2));
        miscList.add(new ItemToSpawn(net.minecraft.world.item.Items.COAL, 4, 0.6F, 32));
        miscList.add(new ItemToSpawn(net.minecraft.world.item.Items.IRON_INGOT, 1, 30));
        miscList.add(new ItemToSpawn(net.minecraft.world.item.Items.ARROW, 32, 0.8F, 36));
        medList.add(new ItemToSpawn(ru.bouh.zombieplague2.registry.ZpItems.BANDAGE.get(), 1, 50));
        medList.add(new ItemToSpawn(ru.bouh.zombieplague2.registry.ZpItems.COKE.get(), 1, 15));
        medList.add(new ItemToSpawn(ru.bouh.zombieplague2.registry.ZpItems.BLIND_SYRINGE.get(), 1, 25));
        medList.add(new ItemToSpawn(ru.bouh.zombieplague2.registry.ZpItems.AID_KIT.get(), 1, 10));
        modList.add(new ItemToSpawn(ru.bouh.zombieplague2.items.gun.modules.ZpModules.SCOPE_EOTECH.get(), 1, 16));
        modList.add(new ItemToSpawn(ru.bouh.zombieplague2.items.gun.modules.ZpModules.SCOPE_KOBRA.get(), 1, 16));
        modList.add(new ItemToSpawn(ru.bouh.zombieplague2.items.gun.modules.ZpModules.LASER.get(), 1, 2));
        modList.add(new ItemToSpawn(ru.bouh.zombieplague2.items.gun.modules.ZpModules.FLASH_SUPPRESSOR_RIFLE.get(), 1, 16));
        modList.add(new ItemToSpawn(ru.bouh.zombieplague2.items.gun.modules.ZpModules.MUZZLEBRAKE_PISTOL.get(), 1, 16));
        modList.add(new ItemToSpawn(ru.bouh.zombieplague2.items.gun.modules.ZpModules.SILENCER_PISTOL.get(), 1, 14));
        modList.add(new ItemToSpawn(ru.bouh.zombieplague2.items.gun.modules.ZpModules.SCOPE_PU.get(), 1, 10));
        modList.add(new ItemToSpawn(ru.bouh.zombieplague2.items.gun.modules.ZpModules.PISTOL_SCOPE.get(), 1, 10));
        specialList.add(new ItemToSpawn(ru.bouh.zombieplague2.registry.ZpItems.KEVLAR.get(), 1, 12));
        specialList.add(new ItemToSpawn(ru.bouh.zombieplague2.registry.ZpItems.REPAIR.get(), 0.1F, 1.0F, 0.9F, 10));
        specialList.add(new ItemToSpawn(ru.bouh.zombieplague2.registry.ZpItems.LUBRICANT.get(), 1, 8));
        specialList.add(new ItemToSpawn(ru.bouh.zombieplague2.registry.ZpItems.PNV.get(), 0.1F, 1.0F, 0.8F, 8));
        specialList.add(new ItemToSpawn(ru.bouh.zombieplague2.registry.ZpItems.LOCKPICK.get(), 1, 6));
        specialList.add(new ItemToSpawn(ru.bouh.zombieplague2.registry.ZpItems.SMOKE_GRENADE.get(), 1, 26));
        specialList.add(new ItemToSpawn(ru.bouh.zombieplague2.registry.ZpItems.GAS_GRENADE.get(), 1, 24));
        specialList.add(new ItemToSpawn(ru.bouh.zombieplague2.registry.ZpItems.FRAG_GRENADE.get(), 1, 6));
    }
}
