package ru.bouh.zombieplague2.items.gun;

import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import ru.bouh.zombieplague2.ZombiePlague2Mod;
import ru.bouh.zombieplague2.items.gun.ammo.ZpAmmo;
import ru.bouh.zombieplague2.items.gun.base.AGunBase;
import ru.bouh.zombieplague2.items.gun.base.fun.ItemIgla;
import ru.bouh.zombieplague2.items.gun.base.fun.ItemJavelin;
import ru.bouh.zombieplague2.items.gun.base.fun.ItemSodaGun;
import ru.bouh.zombieplague2.items.gun.crossbow.ItemCrossbow;
import ru.bouh.zombieplague2.items.gun.modules.ZpModules;
import ru.bouh.zombieplague2.items.gun.modules.base.ModuleInfo;
import ru.bouh.zombieplague2.registry.ZpItems;

/**
 * 1.7.10 ItemsZp gun block (lines 1395..1941), generated from the reference: every gun keeps
 * its name, sounds, stats, durability, module slots (with GUI offsets) and post-construction calls.
 * Modules m203/gp25 (launchers, stage F) are not ported yet and their addModule lines are skipped.
 * Skipped classes (need stage F entities): ItemRpg, ItemJavelin, ItemIgla, ItemM79, ItemFlare,
 * ItemCrossbow, ItemSodaGun - they are registered together with their entities.
 */
public final class ZpGuns {
    public static final DeferredRegister<Item> REGISTRY = DeferredRegister.create(ForgeRegistries.ITEMS, ZombiePlague2Mod.MODID);

    public static final RegistryObject<Item> RPG28 = REGISTRY.register("rpg28", () -> {
        ItemRpg gun = new ItemRpg(new Item.Properties().durability(15), "rpg28", "rpg_s", "rpg_r", 1, 100, 20, 6.0F, 6.0F, 1.5F, 0.0F, 0.0F, false, false, ZpAmmo.get(ZpItems.AMMO_ROCKET.get()));
        return gun;
    });
    public static final RegistryObject<Item> JAVELIN = REGISTRY.register("javelin", () -> {
        ItemJavelin gun = new ItemJavelin(new Item.Properties().durability(15), "javelin", "rpg_s", "rpg_r", 1, 100, 20, 6.0F, 6.0F, 1.5F, 0.0F, 0.0F, false, false, ZpAmmo.get(ZpItems.JAVELIN_AMMO.get()));
        return gun;
    });
    public static final RegistryObject<Item> IGLA = REGISTRY.register("igla", () -> {
        ItemIgla gun = new ItemIgla(new Item.Properties().durability(15), "igla", "rpg_s", "rpg_r", 1, 100, 20, 6.0F, 6.0F, 1.5F, 0.0F, 0.0F, false, false, ZpAmmo.get(ZpItems.IGLA_AMMO.get()));
        return gun;
    });
    public static final RegistryObject<Item> M79 = REGISTRY.register("m79", () -> {
        ItemM79 gun = new ItemM79(new Item.Properties().durability(15), "m79", "m79_s", "m79_r", 1, 100, 20, 6.0F, 6.0F, 2.5F, 0.5F, 0.0F, false, false, ZpAmmo.get(ZpItems.AMMO_GRENADE40MM.get()));
        return gun;
    });
    public static final RegistryObject<Item> FLARE = REGISTRY.register("flare", () -> {
        ItemFlare gun = new ItemFlare(new Item.Properties().durability(20), "flare", "flare_s", "flare_r", 1, 50, 20, 3.0F, 3.0F, 3.0F, 1.0F, 0.0F, false, false, ZpAmmo.get(ZpItems.AMMO_FLARE.get()));
        return gun;
    });
    public static final RegistryObject<Item> DEAGLE = REGISTRY.register("deagle", () -> {
        ItemPistol gun = new ItemPistol(new Item.Properties().durability(145), "deagle", "deagle_s", "deagle_r", 9, 90, 48, 6, 202, 142, 5.0F, 2.5F, 3.0F, 1.0F, 0.25F, 2.0F, 0.35F, true, false, ZpAmmo.get(ZpItems.AMMO_357M.get()));
        gun.addModule(new ModuleInfo(ZpModules.LASER.get(), 3, 5));
        gun.addModule(new ModuleInfo(ZpModules.MUZZLEBRAKE_PISTOL.get(), 7, 11));
        gun.addModule(new ModuleInfo(ZpModules.FLASH_SUPPRESSOR_PISTOL.get(), 7, 11));
        return gun;
    });

    public static final RegistryObject<Item> DEAGLE_GOLD = REGISTRY.register("deagle_gold", () -> {
        ItemPistol gun = new ItemPistol(new Item.Properties().durability(290), "deagle_gold", "deagle_s", "deagle_r", 9, 90, 48, 6, 202, 142, 5.0F, 2.5F, 3.0F, 1.0F, 0.25F, 2.0F, 0.35F, true, false, ZpAmmo.get(ZpItems.AMMO_357M.get()));
        gun.addModule(new ModuleInfo(ZpModules.LASER.get(), 3, 5));
        gun.addModule(new ModuleInfo(ZpModules.MUZZLEBRAKE_PISTOL.get(), 7, 11));
        gun.addModule(new ModuleInfo(ZpModules.FLASH_SUPPRESSOR_PISTOL.get(), 7, 11));
        return gun;
    });

    public static final RegistryObject<Item> TT = REGISTRY.register("tt", () -> {
        ItemPistol gun = new ItemPistol(new Item.Properties().durability(170), "tt", "tt_s", "tt_r", 8, 70, 28, 5, 132, 86, 3.2F, 1.0F, 4.0F, 2.0F, 0.3F, 2.0F, 0.4F, true, false, ZpAmmo.get(ZpItems.AMMO_7_62X25.get()));
        gun.addModule(new ModuleInfo(ZpModules.FLASH_SUPPRESSOR_PISTOL.get(), 7, 11));
        gun.addModule(new ModuleInfo(ZpModules.MUZZLEBRAKE_PISTOL.get(), 7, 11));
        return gun;
    });

    public static final RegistryObject<Item> M1911 = REGISTRY.register("m1911", () -> {
        ItemPistol gun = new ItemPistol(new Item.Properties().durability(160), "m1911", "m1911_s", "m1911_r", 7, 80, 32, 5, 124, 64, 3.0F, 1.0F, 3.5F, 1.5F, 0.2F, 1.8F, 0.4F, true, false, ZpAmmo.get(ZpItems.AMMO_45ACP.get()));
        gun.addModule(new ModuleInfo(ZpModules.FLASH_SUPPRESSOR_PISTOL.get(), 7, 11));
        gun.addModule(new ModuleInfo(ZpModules.MUZZLEBRAKE_PISTOL.get(), 7, 11));
        return gun;
    });

    public static final RegistryObject<Item> GLOCK18 = REGISTRY.register("glock18", () -> {
        ItemPistol gun = new ItemPistol(new Item.Properties().durability(180), "glock18", "glock_s", "glock_r", 17, 60, 26, 3, 136, 96, 2.5F, 0.75F, 3.5F, 1.5F, 0.15F, 1.5F, 0.25F, true, true, ZpAmmo.get(ZpItems.AMMO_9MM.get()));
        gun.addModule(new ModuleInfo(ZpModules.LASER.get(), 3, 5));
        gun.addModule(new ModuleInfo(ZpModules.FLASH_SUPPRESSOR_PISTOL.get(), 7, 11));
        gun.addModule(new ModuleInfo(ZpModules.MUZZLEBRAKE_PISTOL.get(), 7, 11));
        gun.addModule(new ModuleInfo(ZpModules.SILENCER_PISTOL.get(), 7, 11));
        return gun;
    });

    public static final RegistryObject<Item> PYTHON = REGISTRY.register("python", () -> {
        ItemRevolver gun = new ItemRevolver(new Item.Properties().durability(160), "python", "revolver_s", "reload_r", 6, 15, 45, 5, 224, 164, 4.0F, 1.0F, 2.5F, 0.5F, 0.25F, 2.0F, 0.0F, false, false, ZpAmmo.get(ZpItems.AMMO_357M.get()));
        gun.addModule(new ModuleInfo(ZpModules.PISTOL_SCOPE.get(), -3, 6));
        return gun;
    });

    public static final RegistryObject<Item> M1894 = REGISTRY.register("m1894", () -> {
        ItemSniperRifleNomag gun = new ItemSniperRifleNomag(new Item.Properties().durability(160), "m1894", "m1894_s", "sniper_r", 9, 18, 50, 20, 256, 224, 5.5F, 1.2F, 3.5F, 0.75F, 0.75F, 3.0F, 0.4F, true, false, ZpAmmo.get(ZpItems.AMMO_357M.get()));
        gun.enableShutterAnim("sniper_r");
        return gun;
    });

    public static final RegistryObject<Item> CUSTOM_PISTOL = REGISTRY.register("custom_pistol", () -> {
        ItemRevolver gun = new ItemRevolver(new Item.Properties().durability(60), "custom_pistol", "custom_pistol_s", "reload_r", 1, 18, 40, 5, 92, 42, 4.0F, 4.0F, 3.0F, 2.0F, 1.0F, 1.0F, 1.0F, false, false, ZpAmmo.get(ZpItems.AMMO_CUSTOM.get())) {
            @Override
            public Item repairItem() {
                return ZpItems.CUSTOM_REPAIR.get();
            }
        };
        return gun;
    });

    public static final RegistryObject<Item> CUSTOM_REVOLVER = REGISTRY.register("custom_revolver", () -> {
        ItemRevolver gun = new ItemRevolver(new Item.Properties().durability(100), "custom_revolver", "custom_pistol_s", "reload_r", 4, 22, 28, 5, 86, 32, 3.5F, 3.5F, 3.25F, 2.25F, 1.5F, 0.5F, 1.0F, false, false, ZpAmmo.get(ZpItems.AMMO_CUSTOM.get())) {
            @Override
            public Item repairItem() {
                return ZpItems.CUSTOM_REPAIR.get();
            }
        };
        return gun;
    });

    public static final RegistryObject<Item> CUSTOM_SNIPER = REGISTRY.register("custom_sniper", () -> {
        ItemSniperRifleNomag gun = new ItemSniperRifleNomag(new Item.Properties().durability(72), "custom_sniper", "custom_sniper_s", "reload_r", 1, 30, 50, 2, 182, 148, 5.0F, 5.0F, 3.5F, 2.0F, 2.0F, 2.0F, 1.0F, false, false, ZpAmmo.get(ZpItems.AMMO_CUSTOM2.get())) {
            @Override
            public Item repairItem() {
                return ZpItems.CUSTOM_REPAIR.get();
            }
        };
        gun.addModule(new ModuleInfo(ZpModules.SCOPE_PU.get(), 0, 3));
        return gun;
    });

    public static final RegistryObject<Item> CUSTOM_RIFLE = REGISTRY.register("custom_rifle", () -> {
        ItemRifle gun = new ItemRifle(new Item.Properties().durability(148), "custom_rifle", "custom_rifle_s", "custom_rifle_r", 20, 60, 10, 2, 112, 68, 2.0F, 1.0F, 4.0F, 2.5F, 0.15F, 2.0F, 0.4F, true, true, ZpAmmo.get(ZpItems.AMMO_CUSTOM.get())) {
            @Override
            public Item repairItem() {
                return ZpItems.CUSTOM_REPAIR.get();
            }
        };
        return gun;
    });

    public static final RegistryObject<Item> FIVESEVEN = REGISTRY.register("fiveseven", () -> {
        ItemPistol gun = new ItemPistol(new Item.Properties().durability(130), "fiveseven", "fiveseven_s", "fiveseven_r", 10, 50, 30, 3, 144, 112, 2.5F, 0.5F, 3.5F, 1.5F, 0.1F, 1.0F, 0.3F, true, false, ZpAmmo.get(ZpItems.AMMO_5_7X28.get()));
        gun.addModule(new ModuleInfo(ZpModules.LASER.get(), 3, 5));
        gun.addModule(new ModuleInfo(ZpModules.FLASH_SUPPRESSOR_PISTOL.get(), 7, 11));
        gun.addModule(new ModuleInfo(ZpModules.MUZZLEBRAKE_PISTOL.get(), 7, 11));
        gun.addModule(new ModuleInfo(ZpModules.SILENCER_PISTOL.get(), 7, 11));
        return gun;
    });

    public static final RegistryObject<Item> PM = REGISTRY.register("pm", () -> {
        ItemPistol gun = new ItemPistol(new Item.Properties().durability(150), "pm", "pm_s", "pm_r", 8, 60, 20, 4, 122, 92, 3.0F, 0.6F, 4.0F, 2.0F, 0.2F, 1.6F, 0.35F, true, false, ZpAmmo.get(ZpItems.AMMO_9MM.get()));
        gun.addModule(new ModuleInfo(ZpModules.FLASH_SUPPRESSOR_PISTOL.get(), 7, 11));
        gun.addModule(new ModuleInfo(ZpModules.SILENCER_PISTOL.get(), 7, 11));
        return gun;
    });

    public static final RegistryObject<Item> WALTHER = REGISTRY.register("walther", () -> {
        ItemPistol gun = new ItemPistol(new Item.Properties().durability(120), "walther", "walther_s", "walther_r", 10, 60, 10, 3, 64, 32, 1.5F, 0.1F, 5.0F, 3.0F, 0.05F, 0.5F, 0.3F, true, false, ZpAmmo.get(ZpItems.AMMO_22LR.get()));
        gun.addModule(new ModuleInfo(ZpModules.FLASH_SUPPRESSOR_PISTOL.get(), 7, 11));
        return gun;
    });

    public static final RegistryObject<Item> MAC10 = REGISTRY.register("mac10", () -> {
        ItemPistol gun = new ItemPistol(new Item.Properties().durability(180), "mac10", "mac10_s", "mac10_r", 20, 50, 16, 2, 112, 88, 2.5F, 0.5F, 4.5F, 2.5F, 0.15F, 3.0F, 0.3F, true, true, ZpAmmo.get(ZpItems.AMMO_45ACP.get()));
        gun.addModule(new ModuleInfo(ZpModules.FLASH_SUPPRESSOR_PISTOL.get(), 7, 11));
        gun.addModule(new ModuleInfo(ZpModules.MUZZLEBRAKE_PISTOL.get(), 7, 11));
        gun.addModule(new ModuleInfo(ZpModules.SILENCER_PISTOL.get(), 7, 11));
        return gun;
    });

    public static final RegistryObject<Item> MINI_UZI = REGISTRY.register("mini_uzi", () -> {
        ItemPistol gun = new ItemPistol(new Item.Properties().durability(200), "mini_uzi", "mini_uzi_s", "mini_uzi_r", 30, 60, 18, 2, 102, 76, 2.0F, 0.8F, 5.0F, 3.0F, 0.2F, 2.5F, 0.3F, true, true, ZpAmmo.get(ZpItems.AMMO_9MM.get()));
        gun.addModule(new ModuleInfo(ZpModules.LASER.get(), 2, 6));
        gun.addModule(new ModuleInfo(ZpModules.SILENCER_PISTOL.get(), 7, 11));
        return gun;
    });

    public static final RegistryObject<Item> CASULL290 = REGISTRY.register("casull290", () -> {
        ItemRifle gun = new ItemRifle(new Item.Properties().durability(290), "casull290", "casull290_s", "casull290_r", 290, 120, 2, 1, 64, 24, 1.6F, 0.4F, 10.0F, 6.0F, 0.1F, 12.0F, 0.15F, true, true, ZpAmmo.get(ZpItems.AMMO_22LR.get()));
        return gun;
    });

    public static final RegistryObject<Item> SCARE_GUN = REGISTRY.register("scare_gun", () -> {
        ItemRifleHoliday gun = new ItemRifleHoliday(new Item.Properties().durability(390), "scare_gun", "scare_gun_s", "scare_gun_r", 30, 60, 20, 2, 240, 186, 1.6F, 0.2F, 2.5F, 0.5F, 0.07F, 1.5F, 0.15F, true, true, ZpAmmo.get(ZpItems.SCARE_AMMO.get())) {
            @Override
            public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
                tooltip.add(Component.literal(ChatFormatting.RED + Component.translatable("misc.scare").getString()));
            }
        };
        gun.addModule(new ModuleInfo(ZpModules.LASER.get(), 6, 6));
        gun.addModule(new ModuleInfo(ZpModules.FLASH_SUPPRESSOR_RIFLE.get(), 11, 11));
        gun.addModule(new ModuleInfo(ZpModules.MUZZLEBRAKE_RIFLE.get(), 11, 11));
        gun.addModule(new ModuleInfo(ZpModules.SILENCER_RIFLE.get(), 11, 11));
        return gun;
    });

    public static final RegistryObject<Item> CARAMEL_GUN = REGISTRY.register("caramel_gun", () -> {
        ItemRifleHoliday gun = new ItemRifleHoliday(new Item.Properties().durability(390), "caramel_gun", "caramel_gun_s", "caramel_gun_r", 30, 60, 20, 2, 240, 186, 1.6F, 0.2F, 2.5F, 0.5F, 0.07F, 1.5F, 0.15F, true, true, ZpAmmo.get(ZpItems.CARAMEL_AMMO.get())) {
            @Override
            public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
                tooltip.add(Component.literal(ChatFormatting.AQUA + Component.translatable("misc.newyear").getString()));
            }
        };
        gun.addModule(new ModuleInfo(ZpModules.LASER.get(), 6, 6));
        gun.addModule(new ModuleInfo(ZpModules.FLASH_SUPPRESSOR_RIFLE.get(), 11, 11));
        gun.addModule(new ModuleInfo(ZpModules.MUZZLEBRAKE_RIFLE.get(), 11, 11));
        gun.addModule(new ModuleInfo(ZpModules.SILENCER_RIFLE.get(), 11, 11));
        return gun;
    });

    public static final RegistryObject<Item> AKM = REGISTRY.register("akm", () -> {
        ItemRifle gun = new ItemRifle(new Item.Properties().durability(230), "akm", "akm_s", "akm_r", 30, 90, 22, 2, 238, 186, 1.85F, 0.3F, 3.5F, 1.5F, 0.075F, 2.0F, 0.25F, true, true, ZpAmmo.get(ZpItems.AMMO_7_62X39.get()));
        gun.addModule(new ModuleInfo(ZpModules.GP25.get(), 5, 1));
        gun.addModule(new ModuleInfo(ZpModules.SCOPE_KOBRA.get(), -2, 2));
        gun.addModule(new ModuleInfo(ZpModules.SCOPE_KASHTAN.get(), -2, 2));
        gun.addModule(new ModuleInfo(ZpModules.PSO4X.get(), -2, 2));
        gun.addModule(new ModuleInfo(ZpModules.PSO6X.get(), -2, 2));
        gun.addModule(new ModuleInfo(ZpModules.NSPU.get(), -2, 2));
        gun.addModule(new ModuleInfo(ZpModules.FLASH_SUPPRESSOR_RIFLE.get(), 11, 11));
        gun.addModule(new ModuleInfo(ZpModules.MUZZLEBRAKE_RIFLE.get(), 11, 11));
        return gun;
    });

    public static final RegistryObject<Item> AK12 = REGISTRY.register("ak12", () -> {
        ItemRifle gun = new ItemRifle(new Item.Properties().durability(275), "ak12", "ak12_s", "ak12_r", 30, 70, 20, 2, 256, 200, 1.7F, 0.25F, 3.0F, 1.0F, 0.06F, 1.5F, 0.2F, true, true, ZpAmmo.get(ZpItems.AMMO_5_45X39.get()));
        gun.addModule(new ModuleInfo(ZpModules.GP25.get(), 5, 1));
        gun.addModule(new ModuleInfo(ZpModules.LASER.get(), 6, 6));
        gun.addModule(new ModuleInfo(ZpModules.FOREGRIP.get(), 5, 1));
        gun.addModule(new ModuleInfo(ZpModules.ANGLE_FOREGRIP.get(), 5, 1));
        gun.addModule(new ModuleInfo(ZpModules.SCOPE_EOTECH.get(), -2, 1));
        gun.addModule(new ModuleInfo(ZpModules.SCOPE_KOBRA.get(), -2, 2));
        gun.addModule(new ModuleInfo(ZpModules.ACOG2X.get(), -2, 1));
        gun.addModule(new ModuleInfo(ZpModules.SCOPE_KASHTAN.get(), -2, 2));
        gun.addModule(new ModuleInfo(ZpModules.SCOPE4X.get(), -2, 1));
        gun.addModule(new ModuleInfo(ZpModules.SCOPE6X.get(), -2, 1));
        gun.addModule(new ModuleInfo(ZpModules.ANPVS4.get(), -2, 1));
        gun.addModule(new ModuleInfo(ZpModules.PSO4X.get(), -2, 2));
        gun.addModule(new ModuleInfo(ZpModules.PSO6X.get(), -2, 2));
        gun.addModule(new ModuleInfo(ZpModules.NSPU.get(), -2, 2));
        gun.addModule(new ModuleInfo(ZpModules.FLASH_SUPPRESSOR_RIFLE.get(), 11, 11));
        gun.addModule(new ModuleInfo(ZpModules.MUZZLEBRAKE_RIFLE.get(), 11, 11));
        gun.addModule(new ModuleInfo(ZpModules.SILENCER_RIFLE.get(), 11, 11));
        return gun;
    });

    public static final RegistryObject<Item> M16A1 = REGISTRY.register("m16a1", () -> {
        ItemRifle gun = new ItemRifle(new Item.Properties().durability(230), "m16a1", "m16_s", "m16_r", 20, 90, 22, 2, 256, 176, 1.6F, 0.3F, 2.75F, 0.75F, 0.08F, 3.0F, 0.25F, true, true, ZpAmmo.get(ZpItems.AMMO_5_56X45.get()));
        gun.addModule(new ModuleInfo(ZpModules.M203.get(), 5, 1));
        gun.addModule(new ModuleInfo(ZpModules.SCOPE_EOTECH.get(), -3, 0));
        gun.addModule(new ModuleInfo(ZpModules.ACOG2X.get(), -3, 0));
        gun.addModule(new ModuleInfo(ZpModules.SCOPE4X.get(), -3, 0));
        gun.addModule(new ModuleInfo(ZpModules.SCOPE6X.get(), -3, 0));
        gun.addModule(new ModuleInfo(ZpModules.ANPVS4.get(), -3, 0));
        gun.addModule(new ModuleInfo(ZpModules.FLASH_SUPPRESSOR_RIFLE.get(), 11, 11));
        gun.addModule(new ModuleInfo(ZpModules.MUZZLEBRAKE_RIFLE.get(), 11, 11));
        return gun;
    });

    public static final RegistryObject<Item> M4A1 = REGISTRY.register("m4a1", () -> {
        ItemRifle gun = new ItemRifle(new Item.Properties().durability(275), "m4a1", "m4_s", "m4_r", 30, 80, 20, 2, 236, 200, 1.75F, 0.2F, 3.0F, 1.0F, 0.06F, 1.75F, 0.2F, true, true, ZpAmmo.get(ZpItems.AMMO_5_56X45.get()));
        gun.addModule(new ModuleInfo(ZpModules.M203.get(), 5, 1));
        gun.addModule(new ModuleInfo(ZpModules.LASER.get(), 6, 6));
        gun.addModule(new ModuleInfo(ZpModules.FOREGRIP.get(), 5, 1));
        gun.addModule(new ModuleInfo(ZpModules.ANGLE_FOREGRIP.get(), 5, 1));
        gun.addModule(new ModuleInfo(ZpModules.SCOPE_EOTECH.get(), -2, 1));
        gun.addModule(new ModuleInfo(ZpModules.ACOG2X.get(), -2, 1));
        gun.addModule(new ModuleInfo(ZpModules.SCOPE4X.get(), -2, 1));
        gun.addModule(new ModuleInfo(ZpModules.SCOPE6X.get(), -2, 1));
        gun.addModule(new ModuleInfo(ZpModules.ANPVS4.get(), -2, 1));
        gun.addModule(new ModuleInfo(ZpModules.FLASH_SUPPRESSOR_RIFLE.get(), 11, 11));
        gun.addModule(new ModuleInfo(ZpModules.MUZZLEBRAKE_RIFLE.get(), 11, 11));
        gun.addModule(new ModuleInfo(ZpModules.SILENCER_RIFLE.get(), 11, 11));
        return gun;
    });

    public static final RegistryObject<Item> AKSU = REGISTRY.register("aksu", () -> {
        ItemRifle gun = new ItemRifle(new Item.Properties().durability(250), "aksu", "aksu_s", "aksu_r", 30, 60, 18, 2, 212, 152, 1.9F, 0.4F, 4.0F, 2.0F, 0.1F, 2.0F, 0.25F, true, true, ZpAmmo.get(ZpItems.AMMO_5_45X39.get()));
        gun.addModule(new ModuleInfo(ZpModules.FLASH_SUPPRESSOR_RIFLE.get(), 11, 11));
        gun.addModule(new ModuleInfo(ZpModules.MUZZLEBRAKE_RIFLE.get(), 11, 11));
        gun.addModule(new ModuleInfo(ZpModules.SILENCER_RIFLE.get(), 11, 11));
        return gun;
    });

    public static final RegistryObject<Item> VSS = REGISTRY.register("vss", () -> {
        ItemRifleSilenced gun = new ItemRifleSilenced(new Item.Properties().durability(210), "vss", "silenced_s", "vss_r", 20, 90, 24, 3, 256, 222, 1.7F, 0.3F, 2.5F, 0.5F, 0.1F, 1.0F, 0.2F, true, true, ZpAmmo.get(ZpItems.AMMO_9X39.get()));
        gun.addModule(new ModuleInfo(ZpModules.LASER.get(), 6, 6));
        gun.addModule(new ModuleInfo(ZpModules.FOREGRIP.get(), 5, 1));
        gun.addModule(new ModuleInfo(ZpModules.ANGLE_FOREGRIP.get(), 5, 1));
        gun.addModule(new ModuleInfo(ZpModules.BIPOD.get(), 5, 1));
        gun.addModule(new ModuleInfo(ZpModules.SCOPE_KOBRA.get(), -2, 2));
        gun.addModule(new ModuleInfo(ZpModules.SCOPE_KASHTAN.get(), -2, 2));
        gun.addModule(new ModuleInfo(ZpModules.PSO4X.get(), -2, 1));
        gun.addModule(new ModuleInfo(ZpModules.PSO6X.get(), -2, 1));
        gun.addModule(new ModuleInfo(ZpModules.NSPU.get(), -2, 1));
        return gun;
    });

    public static final RegistryObject<Item> OC14 = REGISTRY.register("oc14", () -> {
        ItemRifle gun = new ItemRifle(new Item.Properties().durability(200), "oc14", "oc14_s", "oc14_r", 20, 100, 26, 2, 226, 186, 1.7F, 0.3F, 3.0F, 1.0F, 0.1F, 2.0F, 0.2F, true, true, ZpAmmo.get(ZpItems.AMMO_9X39.get()));
        gun.addModule(new ModuleInfo(ZpModules.GP25.get(), 6, 2));
        gun.addModule(new ModuleInfo(ZpModules.FOREGRIP.get(), 7, 2));
        gun.addModule(new ModuleInfo(ZpModules.ANGLE_FOREGRIP.get(), 7, 3));
        gun.addModule(new ModuleInfo(ZpModules.FLASH_SUPPRESSOR_RIFLE.get(), 11, 11));
        gun.addModule(new ModuleInfo(ZpModules.MUZZLEBRAKE_RIFLE.get(), 11, 11));
        gun.addModule(new ModuleInfo(ZpModules.SILENCER_RIFLE.get(), 11, 11));
        gun.setRenderType(AGunBase.GunType.RIFLE2);
        return gun;
    });

    public static final RegistryObject<Item> G36K = REGISTRY.register("g36k", () -> {
        ItemRifle gun = new ItemRifle(new Item.Properties().durability(260), "g36k", "g36k_s", "g36k_r", 30, 60, 20, 2, 220, 164, 1.7F, 0.2F, 3.25F, 1.25F, 0.06F, 1.3F, 0.2F, true, true, ZpAmmo.get(ZpItems.AMMO_5_56X45.get()));
        gun.addModule(new ModuleInfo(ZpModules.LASER.get(), 6, 6));
        gun.addModule(new ModuleInfo(ZpModules.FOREGRIP.get(), 5, 1));
        gun.addModule(new ModuleInfo(ZpModules.ANGLE_FOREGRIP.get(), 5, 1));
        gun.addModule(new ModuleInfo(ZpModules.SCOPE_EOTECH.get(), -3, 2));
        gun.addModule(new ModuleInfo(ZpModules.ACOG2X.get(), -3, 2));
        gun.addModule(new ModuleInfo(ZpModules.SCOPE4X.get(), -3, 2));
        gun.addModule(new ModuleInfo(ZpModules.SCOPE6X.get(), -3, 2));
        gun.addModule(new ModuleInfo(ZpModules.ANPVS4.get(), -3, 2));
        gun.addModule(new ModuleInfo(ZpModules.FLASH_SUPPRESSOR_RIFLE.get(), 11, 11));
        gun.addModule(new ModuleInfo(ZpModules.MUZZLEBRAKE_RIFLE.get(), 11, 11));
        gun.addModule(new ModuleInfo(ZpModules.SILENCER_RIFLE.get(), 11, 11));
        return gun;
    });

    public static final RegistryObject<Item> AUG = REGISTRY.register("aug", () -> {
        ItemRifle gun = new ItemRifle(new Item.Properties().durability(280), "aug", "aug_s", "aug_r", 30, 80, 20, 2, 236, 186, 1.9F, 0.3F, 2.8F, 0.8F, 0.1F, 2.5F, 0.2F, true, true, ZpAmmo.get(ZpItems.AMMO_5_56X45.get()));
        gun.addModule(new ModuleInfo(ZpModules.LASER.get(), 6, 6));
        gun.addModule(new ModuleInfo(ZpModules.FOREGRIP.get(), 5, 0));
        gun.addModule(new ModuleInfo(ZpModules.ANGLE_FOREGRIP.get(), 5, 0));
        gun.addModule(new ModuleInfo(ZpModules.ACOG2X.get(), -3, 1));
        gun.addModule(new ModuleInfo(ZpModules.SCOPE4X.get(), -3, 1));
        gun.addModule(new ModuleInfo(ZpModules.SCOPE6X.get(), -3, 1));
        gun.addModule(new ModuleInfo(ZpModules.ANPVS4.get(), -3, 1));
        gun.addModule(new ModuleInfo(ZpModules.FLASH_SUPPRESSOR_RIFLE.get(), 11, 11));
        gun.addModule(new ModuleInfo(ZpModules.MUZZLEBRAKE_RIFLE.get(), 11, 11));
        gun.addModule(new ModuleInfo(ZpModules.SILENCER_RIFLE.get(), 11, 11));
        gun.setRenderType(AGunBase.GunType.RIFLE2);
        return gun;
    });

    public static final RegistryObject<Item> BIZON = REGISTRY.register("bizon", () -> {
        ItemRifle gun = new ItemRifle(new Item.Properties().durability(250), "bizon", "bizon_s", "bizon_r", 64, 80, 16, 3, 192, 136, 1.8F, 0.35F, 3.75F, 1.75F, 0.08F, 1.5F, 0.3F, true, true, ZpAmmo.get(ZpItems.AMMO_7_62X25.get()));
        gun.addModule(new ModuleInfo(ZpModules.LASER.get(), 6, 6));
        gun.addModule(new ModuleInfo(ZpModules.SCOPE_KOBRA.get(), -2, 2));
        gun.addModule(new ModuleInfo(ZpModules.SCOPE_KASHTAN.get(), -2, 2));
        gun.addModule(new ModuleInfo(ZpModules.FLASH_SUPPRESSOR_PISTOL.get(), 11, 11));
        gun.addModule(new ModuleInfo(ZpModules.MUZZLEBRAKE_PISTOL.get(), 11, 11));
        gun.addModule(new ModuleInfo(ZpModules.SILENCER_PISTOL.get(), 11, 11));
        return gun;
    });

    public static final RegistryObject<Item> UMP45 = REGISTRY.register("ump45", () -> {
        ItemRifle gun = new ItemRifle(new Item.Properties().durability(210), "ump45", "ump_s", "ump_r", 25, 60, 18, 3, 124, 96, 1.7F, 0.3F, 3.5F, 1.5F, 0.08F, 1.0F, 0.35F, true, true, ZpAmmo.get(ZpItems.AMMO_45ACP.get()));
        gun.addModule(new ModuleInfo(ZpModules.LASER.get(), 6, 6));
        gun.addModule(new ModuleInfo(ZpModules.FOREGRIP.get(), 5, 1));
        gun.addModule(new ModuleInfo(ZpModules.ANGLE_FOREGRIP.get(), 5, 1));
        gun.addModule(new ModuleInfo(ZpModules.SCOPE_EOTECH.get(), -1, 2));
        gun.addModule(new ModuleInfo(ZpModules.ACOG2X.get(), -1, 2));
        gun.addModule(new ModuleInfo(ZpModules.FLASH_SUPPRESSOR_PISTOL.get(), 11, 11));
        gun.addModule(new ModuleInfo(ZpModules.MUZZLEBRAKE_PISTOL.get(), 11, 11));
        gun.addModule(new ModuleInfo(ZpModules.SILENCER_PISTOL.get(), 11, 11));
        return gun;
    });

    public static final RegistryObject<Item> MP5 = REGISTRY.register("mp5", () -> {
        ItemRifle gun = new ItemRifle(new Item.Properties().durability(230), "mp5", "mp5_s", "mp5_r", 30, 70, 15, 2, 142, 112, 1.8F, 0.25F, 4.0F, 2.0F, 0.07F, 1.0F, 0.35F, true, true, ZpAmmo.get(ZpItems.AMMO_9MM.get()));
        gun.addModule(new ModuleInfo(ZpModules.M203.get(), 6, 1));
        gun.addModule(new ModuleInfo(ZpModules.LASER.get(), 6, 6));
        gun.addModule(new ModuleInfo(ZpModules.ANGLE_FOREGRIP.get(), 6, 1));
        gun.addModule(new ModuleInfo(ZpModules.SCOPE_EOTECH.get(), -1, 1));
        gun.addModule(new ModuleInfo(ZpModules.ACOG2X.get(), -1, 1));
        gun.addModule(new ModuleInfo(ZpModules.FLASH_SUPPRESSOR_PISTOL.get(), 11, 11));
        gun.addModule(new ModuleInfo(ZpModules.MUZZLEBRAKE_PISTOL.get(), 11, 11));
        gun.addModule(new ModuleInfo(ZpModules.SILENCER_PISTOL.get(), 11, 11));
        return gun;
    });

    public static final RegistryObject<Item> P90 = REGISTRY.register("p90", () -> {
        ItemRifle gun = new ItemRifle(new Item.Properties().durability(260), "p90", "p90_s", "p90_r", 50, 90, 14, 2, 182, 124, 1.6F, 0.5F, 3.75F, 1.75F, 0.05F, 2.0F, 0.3F, true, true, ZpAmmo.get(ZpItems.AMMO_5_7X28.get()));
        gun.addModule(new ModuleInfo(ZpModules.LASER.get(), 6, 6));
        gun.addModule(new ModuleInfo(ZpModules.SCOPE_EOTECH.get(), -1, 3));
        gun.addModule(new ModuleInfo(ZpModules.ACOG2X.get(), 0, 4));
        gun.addModule(new ModuleInfo(ZpModules.FLASH_SUPPRESSOR_PISTOL.get(), 11, 11));
        gun.addModule(new ModuleInfo(ZpModules.MUZZLEBRAKE_PISTOL.get(), 11, 11));
        gun.addModule(new ModuleInfo(ZpModules.SILENCER_PISTOL.get(), 11, 11));
        gun.setRenderType(AGunBase.GunType.RIFLE2);
        return gun;
    });

    public static final RegistryObject<Item> SPORTER = REGISTRY.register("sporter", () -> {
        ItemRifle gun = new ItemRifle(new Item.Properties().durability(140), "sporter", "sporter_s", "sporter_r", 20, 80, 12, 3, 156, 64, 2.0F, 0.2F, 4.0F, 2.0F, 0.2F, 4.0F, 0.3F, true, false, ZpAmmo.get(ZpItems.AMMO_22LR.get()));
        gun.addModule(new ModuleInfo(ZpModules.FLASH_SUPPRESSOR_RIFLE.get(), 11, 11));
        gun.addModule(new ModuleInfo(ZpModules.MUZZLEBRAKE_RIFLE.get(), 11, 11));
        gun.addModule(new ModuleInfo(ZpModules.HUNTING_SCOPE.get(), -2, 0));
        return gun;
    });

    public static final RegistryObject<Item> MINI14 = REGISTRY.register("mini14", () -> {
        ItemRifle gun = new ItemRifle(new Item.Properties().durability(200), "mini14", "mini14_s", "mini14_r", 15, 70, 32, 6, 182, 134, 2.8F, 0.6F, 3.5F, 1.5F, 0.1F, 1.2F, 0.3F, true, false, ZpAmmo.get(ZpItems.AMMO_5_56X45.get()));
        gun.addModule(new ModuleInfo(ZpModules.LASER.get(), 6, 6));
        gun.addModule(new ModuleInfo(ZpModules.SCOPE_EOTECH.get(), -2, 0));
        gun.addModule(new ModuleInfo(ZpModules.SCOPE_PU.get(), -2, 1));
        gun.addModule(new ModuleInfo(ZpModules.HUNTING_SCOPE.get(), -1, 1));
        gun.addModule(new ModuleInfo(ZpModules.FLASH_SUPPRESSOR_RIFLE.get(), 11, 11));
        gun.addModule(new ModuleInfo(ZpModules.MUZZLEBRAKE_RIFLE.get(), 11, 11));
        return gun;
    });

    public static final RegistryObject<Item> SCOUT = REGISTRY.register("scout", () -> {
        ItemRifle gun = new ItemRifle(new Item.Properties().durability(180), "scout", "scout_s", "scout_r", 10, 60, 45, 14, 224, 152, 3.0F, 0.5F, 3.5F, 1.5F, 0.2F, 1.0F, 0.3F, true, false, ZpAmmo.get(ZpItems.AMMO_5_56X45.get()));
        gun.addModule(new ModuleInfo(ZpModules.LASER.get(), 6, 6));
        gun.addModule(new ModuleInfo(ZpModules.BIPOD.get(), 5, 0));
        gun.addModule(new ModuleInfo(ZpModules.SCOPE_EOTECH.get(), -2, 0));
        gun.addModule(new ModuleInfo(ZpModules.ACOG2X.get(), -2, 0));
        gun.addModule(new ModuleInfo(ZpModules.SCOPE4X.get(), -2, 0));
        gun.addModule(new ModuleInfo(ZpModules.SCOPE6X.get(), -2, 0));
        gun.addModule(new ModuleInfo(ZpModules.ANPVS4.get(), -2, 0));
        gun.addModule(new ModuleInfo(ZpModules.FLASH_SUPPRESSOR_RIFLE.get(), 11, 11));
        gun.addModule(new ModuleInfo(ZpModules.MUZZLEBRAKE_RIFLE.get(), 11, 11));
        gun.addModule(new ModuleInfo(ZpModules.SILENCER_RIFLE.get(), 11, 11));
        gun.enableShutterAnim("sniper_r");
        return gun;
    });

    public static final RegistryObject<Item> CROSSBOW = REGISTRY.register("crossbow", () -> {
        ItemCrossbow gun = new ItemCrossbow(new Item.Properties().durability(164), "crossbow", "crossbow_s", "crossbow_r", 40, 10, 1.0F, 1.0F, ZpAmmo.get(net.minecraft.world.item.Items.ARROW)) {
            @Override
            public Item repairItem() {
                return ZpItems.CUSTOM_REPAIR.get();
            }
        };
        return gun;
    });
    public static final RegistryObject<Item> GAUSS = REGISTRY.register("gauss", () -> {
        ItemGauss gun = new ItemGauss(new Item.Properties().durability(50), "gauss", "gauss_s", "gauss_r", 5, 100, 60, 20, 128, 64, 1.0F, 0.0F, 1.75F, 0.75F, 0.2F, 1.0F, 0.0F, false, false, ZpAmmo.get(ZpItems.AMMO_GAUSS.get())) {
            @Override
            public Item repairItem() {
                return ZpItems.BATTERY.get();
            }
        };
        gun.addModule(new ModuleInfo(ZpModules.LASER.get(), 6, 6));
        return gun;
    });

    public static final RegistryObject<Item> RPK = REGISTRY.register("rpk", () -> {
        ItemRifle gun = new ItemRifle(new Item.Properties().durability(240), "rpk", "rpk_s", "rpk_r", 60, 130, 18, 2, 232, 202, 2.0F, 0.6F, 3.0F, 1.5F, 0.03F, 6.0F, 0.2F, true, true, ZpAmmo.get(ZpItems.AMMO_5_45X39.get()));
        gun.addModule(new ModuleInfo(ZpModules.MUZZLEBRAKE_RIFLE.get(), 11, 11));
        gun.addModule(new ModuleInfo(ZpModules.FLASH_SUPPRESSOR_RIFLE.get(), 11, 11));
        gun.addModule(new ModuleInfo(ZpModules.SCOPE_KOBRA.get(), -2, 2));
        gun.addModule(new ModuleInfo(ZpModules.SCOPE_KASHTAN.get(), -2, 2));
        gun.addModule(new ModuleInfo(ZpModules.PSO4X.get(), -2, 2));
        gun.addModule(new ModuleInfo(ZpModules.PSO6X.get(), -2, 2));
        gun.addModule(new ModuleInfo(ZpModules.NSPU.get(), -2, 2));
        gun.addModule(new ModuleInfo(ZpModules.BIPOD.get(), 7, 3));
        return gun;
    });

    public static final RegistryObject<Item> PKM = REGISTRY.register("pkm", () -> {
        ItemRifle gun = new ItemRifle(new Item.Properties().durability(250), "pkm", "pkm_s", "pkm_r", 80, 130, 20, 3, 220, 180, 2.2F, 0.5F, 3.75F, 1.75F, 0.05F, 6.0F, 0.2F, true, true, ZpAmmo.get(ZpItems.AMMO_7_62X39.get()));
        gun.addModule(new ModuleInfo(ZpModules.SCOPE_KOBRA.get(), -2, 2));
        gun.addModule(new ModuleInfo(ZpModules.SCOPE_KASHTAN.get(), -3, 2));
        gun.addModule(new ModuleInfo(ZpModules.PSO4X.get(), -3, 2));
        gun.addModule(new ModuleInfo(ZpModules.PSO6X.get(), -3, 2));
        gun.addModule(new ModuleInfo(ZpModules.NSPU.get(), -2, 2));
        gun.addModule(new ModuleInfo(ZpModules.BIPOD.get(), 7, 3));
        return gun;
    });

    public static final RegistryObject<Item> M249 = REGISTRY.register("m249", () -> {
        ItemRifle gun = new ItemRifle(new Item.Properties().durability(280), "m249", "m249_s", "m249_r", 100, 100, 16, 2, 220, 156, 2.0F, 0.6F, 4.5F, 2.5F, 0.025F, 6.0F, 0.2F, true, true, ZpAmmo.get(ZpItems.AMMO_5_56X45.get()));
        gun.addModule(new ModuleInfo(ZpModules.ACOG2X.get(), -2, 1));
        gun.addModule(new ModuleInfo(ZpModules.SCOPE4X.get(), -2, 1));
        gun.addModule(new ModuleInfo(ZpModules.SCOPE6X.get(), -2, 1));
        gun.addModule(new ModuleInfo(ZpModules.ANPVS4.get(), -2, 1));
        gun.addModule(new ModuleInfo(ZpModules.MUZZLEBRAKE_RIFLE.get(), 11, 11));
        gun.addModule(new ModuleInfo(ZpModules.FLASH_SUPPRESSOR_RIFLE.get(), 11, 11));
        gun.addModule(new ModuleInfo(ZpModules.BIPOD.get(), 7, 3));
        return gun;
    });

    public static final RegistryObject<Item> MP40 = REGISTRY.register("mp40", () -> {
        ItemRifle gun = new ItemRifle(new Item.Properties().durability(210), "mp40", "mp40_s", "mp40_r", 32, 50, 16, 2, 112, 92, 2.2F, 0.45F, 4.5F, 2.5F, 0.06F, 1.5F, 0.4F, true, true, ZpAmmo.get(ZpItems.AMMO_9MM.get()));
        return gun;
    });

    public static final RegistryObject<Item> PPSH = REGISTRY.register("ppsh", () -> {
        ItemRifle gun = new ItemRifle(new Item.Properties().durability(210), "ppsh", "ppsh_s", "ppsh_r", 71, 90, 16, 2, 110, 84, 2.2F, 0.45F, 6.0F, 4.0F, 0.03F, 2.0F, 0.4F, true, true, ZpAmmo.get(ZpItems.AMMO_7_62X25.get()));
        return gun;
    });

    public static final RegistryObject<Item> AR15 = REGISTRY.register("ar15", () -> {
        ItemRifle gun = new ItemRifle(new Item.Properties().durability(200), "ar15", "ar15_s", "ar15_r", 25, 60, 28, 3, 246, 192, 2.2F, 0.5F, 3.0F, 1.0F, 0.2F, 2.25F, 0.4F, true, false, ZpAmmo.get(ZpItems.AMMO_5_56X45.get()));
        gun.addModule(new ModuleInfo(ZpModules.LASER.get(), 6, 6));
        gun.addModule(new ModuleInfo(ZpModules.BIPOD.get(), 5, 1));
        gun.addModule(new ModuleInfo(ZpModules.FOREGRIP.get(), 5, 1));
        gun.addModule(new ModuleInfo(ZpModules.ANGLE_FOREGRIP.get(), 5, 1));
        gun.addModule(new ModuleInfo(ZpModules.SCOPE_EOTECH.get(), -2, 1));
        gun.addModule(new ModuleInfo(ZpModules.ACOG2X.get(), -2, 1));
        gun.addModule(new ModuleInfo(ZpModules.SCOPE4X.get(), -2, 1));
        gun.addModule(new ModuleInfo(ZpModules.SCOPE6X.get(), -2, 1));
        gun.addModule(new ModuleInfo(ZpModules.ANPVS4.get(), -2, 1));
        gun.addModule(new ModuleInfo(ZpModules.FLASH_SUPPRESSOR_RIFLE.get(), 11, 11));
        gun.addModule(new ModuleInfo(ZpModules.MUZZLEBRAKE_RIFLE.get(), 11, 11));
        gun.addModule(new ModuleInfo(ZpModules.SILENCER_RIFLE.get(), 11, 11));
        return gun;
    });

    public static final RegistryObject<Item> SG550 = REGISTRY.register("sg550", () -> {
        ItemRifle gun = new ItemRifle(new Item.Properties().durability(180), "sg550", "sg550_s", "sg550_r", 20, 80, 32, 6, 256, 186, 2.2F, 0.5F, 2.75F, 0.75F, 0.25F, 2.0F, 0.35F, true, true, ZpAmmo.get(ZpItems.AMMO_5_56X45.get()));
        gun.addModule(new ModuleInfo(ZpModules.LASER.get(), 6, 6));
        gun.addModule(new ModuleInfo(ZpModules.BIPOD.get(), 5, 1));
        gun.addModule(new ModuleInfo(ZpModules.FOREGRIP.get(), 5, 1));
        gun.addModule(new ModuleInfo(ZpModules.ANGLE_FOREGRIP.get(), 5, 1));
        gun.addModule(new ModuleInfo(ZpModules.SCOPE_EOTECH.get(), -2, 1));
        gun.addModule(new ModuleInfo(ZpModules.ACOG2X.get(), -1, 2));
        gun.addModule(new ModuleInfo(ZpModules.SCOPE4X.get(), -1, 2));
        gun.addModule(new ModuleInfo(ZpModules.SCOPE6X.get(), -1, 2));
        gun.addModule(new ModuleInfo(ZpModules.ANPVS4.get(), -1, 2));
        gun.addModule(new ModuleInfo(ZpModules.FLASH_SUPPRESSOR_RIFLE.get(), 11, 11));
        gun.addModule(new ModuleInfo(ZpModules.MUZZLEBRAKE_RIFLE.get(), 11, 11));
        gun.addModule(new ModuleInfo(ZpModules.SILENCER_RIFLE.get(), 11, 11));
        return gun;
    });

    public static final RegistryObject<Item> FAL = REGISTRY.register("fal", () -> {
        ItemRifle gun = new ItemRifle(new Item.Properties().durability(200), "fal", "fal_s", "fal_r", 20, 90, 36, 4, 256, 176, 3.2F, 0.6F, 3.5F, 1.5F, 0.35F, 2.0F, 0.35F, true, true, ZpAmmo.get(ZpItems.AMMO_308WIN.get()));
        gun.addModule(new ModuleInfo(ZpModules.LASER.get(), 6, 6));
        gun.addModule(new ModuleInfo(ZpModules.BIPOD.get(), 5, 1));
        gun.addModule(new ModuleInfo(ZpModules.SCOPE_EOTECH.get(), -2, 1));
        gun.addModule(new ModuleInfo(ZpModules.ACOG2X.get(), -2, 1));
        gun.addModule(new ModuleInfo(ZpModules.SCOPE4X.get(), -2, 1));
        gun.addModule(new ModuleInfo(ZpModules.SCOPE6X.get(), -2, 1));
        gun.addModule(new ModuleInfo(ZpModules.ANPVS4.get(), -2, 1));
        gun.addModule(new ModuleInfo(ZpModules.FLASH_SUPPRESSOR_RIFLE.get(), 11, 11));
        gun.addModule(new ModuleInfo(ZpModules.MUZZLEBRAKE_RIFLE.get(), 11, 11));
        gun.addModule(new ModuleInfo(ZpModules.SILENCER_RIFLE.get(), 11, 11));
        return gun;
    });

    public static final RegistryObject<Item> SKS = REGISTRY.register("sks", () -> {
        ItemRifle gun = new ItemRifle(new Item.Properties().durability(200), "sks", "sks_s", "sks_r", 10, 70, 55, 5, 256, 192, 3.8F, 1.0F, 3.0F, 1.0F, 0.25F, 2.5F, 0.35F, true, false, ZpAmmo.get(ZpItems.AMMO_7_62X39.get()));
        gun.addModule(new ModuleInfo(ZpModules.BIPOD.get(), 5, 1));
        gun.addModule(new ModuleInfo(ZpModules.SCOPE_KOBRA.get(), -3, 1));
        gun.addModule(new ModuleInfo(ZpModules.SCOPE_KASHTAN.get(), -3, 1));
        gun.addModule(new ModuleInfo(ZpModules.PSO4X.get(), -3, 1));
        gun.addModule(new ModuleInfo(ZpModules.PSO6X.get(), -3, 1));
        gun.addModule(new ModuleInfo(ZpModules.NSPU.get(), -3, 1));
        gun.addModule(new ModuleInfo(ZpModules.FLASH_SUPPRESSOR_RIFLE.get(), 11, 11));
        gun.addModule(new ModuleInfo(ZpModules.MUZZLEBRAKE_RIFLE.get(), 11, 11));
        return gun;
    });

    public static final RegistryObject<Item> SVD = REGISTRY.register("svd", () -> {
        ItemRifle gun = new ItemRifle(new Item.Properties().durability(180), "svd", "svd_s", "svd_r", 10, 80, 66, 10, 256, 216, 5.0F, 1.5F, 4.0F, 0.5F, 0.4F, 2.5F, 0.3F, true, false, ZpAmmo.get(ZpItems.AMMO_7_62X54R.get()));
        gun.addModule(new ModuleInfo(ZpModules.LASER.get(), 6, 6));
        gun.addModule(new ModuleInfo(ZpModules.BIPOD.get(), 5, 1));
        gun.addModule(new ModuleInfo(ZpModules.SCOPE_KASHTAN.get(), -3, 1));
        gun.addModule(new ModuleInfo(ZpModules.PSO4X.get(), -3, 1));
        gun.addModule(new ModuleInfo(ZpModules.PSO6X.get(), -3, 1));
        gun.addModule(new ModuleInfo(ZpModules.NSPU.get(), -3, 1));
        gun.addModule(new ModuleInfo(ZpModules.FLASH_SUPPRESSOR_RIFLE.get(), 11, 11));
        gun.addModule(new ModuleInfo(ZpModules.MUZZLEBRAKE_RIFLE.get(), 11, 11));
        gun.addModule(new ModuleInfo(ZpModules.SILENCER_RIFLE.get(), 11, 11));
        return gun;
    });

    public static final RegistryObject<Item> SCAR = REGISTRY.register("scar", () -> {
        ItemSniperRifle gun = new ItemSniperRifle(new Item.Properties().durability(180), "scar", "scar_s", "scar_r", 10, 80, 60, 8, 256, 206, 4.0F, 2.0F, 4.5F, 1.0F, 0.5F, 3.0F, 0.3F, true, false, ZpAmmo.get(ZpItems.AMMO_308WIN.get()));
        gun.addModule(new ModuleInfo(ZpModules.LASER.get(), 6, 6));
        gun.addModule(new ModuleInfo(ZpModules.BIPOD.get(), 5, 0));
        gun.addModule(new ModuleInfo(ZpModules.FOREGRIP.get(), 5, 0));
        gun.addModule(new ModuleInfo(ZpModules.ANGLE_FOREGRIP.get(), 5, 0));
        gun.addModule(new ModuleInfo(ZpModules.SCOPE_EOTECH.get(), -3, 0));
        gun.addModule(new ModuleInfo(ZpModules.SCOPE4X.get(), -3, 0));
        gun.addModule(new ModuleInfo(ZpModules.ACOG2X.get(), -2, 1));
        gun.addModule(new ModuleInfo(ZpModules.SCOPE6X.get(), -3, 0));
        gun.addModule(new ModuleInfo(ZpModules.ANPVS4.get(), -3, 0));
        gun.addModule(new ModuleInfo(ZpModules.FLASH_SUPPRESSOR_RIFLE.get(), 11, 11));
        gun.addModule(new ModuleInfo(ZpModules.MUZZLEBRAKE_RIFLE.get(), 11, 11));
        gun.addModule(new ModuleInfo(ZpModules.SILENCER_RIFLE.get(), 11, 11));
        return gun;
    });

    public static final RegistryObject<Item> BLASER93 = REGISTRY.register("blaser93", () -> {
        ItemSniperRifle gun = new ItemSniperRifle(new Item.Properties().durability(140), "blaser93", "blaser93_s", "blaser93_r", 5, 80, 80, 16, 256, 212, 4.0F, 4.0F, 4.0F, 0.5F, 0.5F, 2.0F, 0.3F, true, false, ZpAmmo.get(ZpItems.AMMO_308WIN.get()));
        gun.addModule(new ModuleInfo(ZpModules.SCOPE_PU.get(), -1, 2));
        gun.addModule(new ModuleInfo(ZpModules.HUNTING_SCOPE.get(), 0, 2));
        gun.addModule(new ModuleInfo(ZpModules.FLASH_SUPPRESSOR_RIFLE.get(), 11, 11));
        gun.addModule(new ModuleInfo(ZpModules.MUZZLEBRAKE_RIFLE.get(), 11, 11));
        gun.addModule(new ModuleInfo(ZpModules.SILENCER_RIFLE.get(), 11, 11));
        gun.enableShutterAnim("sniper_r");
        return gun;
    });

    public static final RegistryObject<Item> MOSIN = REGISTRY.register("mosin", () -> {
        ItemSniperRifleNomag gun = new ItemSniperRifleNomag(new Item.Properties().durability(160), "mosin", "mosin_s", "sniper_r", 6, 20, 60, 18, 256, 212, 5.0F, 2.0F, 4.0F, 0.5F, 0.5F, 3.0F, 0.5F, true, false, ZpAmmo.get(ZpItems.AMMO_7_62X54R.get()));
        gun.addModule(new ModuleInfo(ZpModules.BIPOD.get(), 5, 0));
        gun.addModule(new ModuleInfo(ZpModules.SCOPE_PU.get(), -2, 1));
        gun.addModule(new ModuleInfo(ZpModules.HUNTING_SCOPE.get(), -1, 1));
        gun.addModule(new ModuleInfo(ZpModules.FLASH_SUPPRESSOR_RIFLE.get(), 11, 11));
        gun.addModule(new ModuleInfo(ZpModules.MUZZLEBRAKE_RIFLE.get(), 11, 11));
        gun.enableShutterAnim("sniper_r");
        return gun;
    });

    public static final RegistryObject<Item> BARRETT_M82A1 = REGISTRY.register("barrett_m82a1", () -> {
        ItemSniperRifle gun = new ItemSniperRifle(new Item.Properties().durability(140), "barrett_m82a1", "barrett_m82a1_s", "barrett_m82a1_r", 5, 140, 100, 20, 256, 182, 12.0F, 6.0F, 3.75F, 0.25F, 1.0F, 5.0F, 0.25F, true, false, ZpAmmo.get(ZpItems.AMMO_50BMG.get()));
        gun.addModule(new ModuleInfo(ZpModules.LASER.get(), 6, 6));
        gun.addModule(new ModuleInfo(ZpModules.BIPOD.get(), 7, 3));
        gun.addModule(new ModuleInfo(ZpModules.ACOG2X.get(), -2, 1));
        gun.addModule(new ModuleInfo(ZpModules.SCOPE4X.get(), -2, 1));
        gun.addModule(new ModuleInfo(ZpModules.SCOPE6X.get(), -2, 1));
        gun.addModule(new ModuleInfo(ZpModules.ANPVS4.get(), -2, 1));
        return gun;
    });

    public static final RegistryObject<Item> M24 = REGISTRY.register("m24", () -> {
        ItemSniperRifleNomag gun = new ItemSniperRifleNomag(new Item.Properties().durability(140), "m24", "m24_s", "sniper_r", 5, 20, 85, 20, 256, 204, 6.0F, 2.5F, 3.75F, 0.25F, 0.6F, 3.0F, 0.35F, true, false, ZpAmmo.get(ZpItems.AMMO_308WIN.get()));
        gun.addModule(new ModuleInfo(ZpModules.LASER.get(), 6, 6));
        gun.addModule(new ModuleInfo(ZpModules.BIPOD.get(), 7, 3));
        gun.addModule(new ModuleInfo(ZpModules.ACOG2X.get(), -2, 0));
        gun.addModule(new ModuleInfo(ZpModules.SCOPE4X.get(), -2, 0));
        gun.addModule(new ModuleInfo(ZpModules.SCOPE6X.get(), -2, 0));
        gun.addModule(new ModuleInfo(ZpModules.ANPVS4.get(), -2, 0));
        gun.addModule(new ModuleInfo(ZpModules.FLASH_SUPPRESSOR_RIFLE.get(), 11, 11));
        gun.addModule(new ModuleInfo(ZpModules.MUZZLEBRAKE_RIFLE.get(), 11, 11));
        gun.addModule(new ModuleInfo(ZpModules.SILENCER_RIFLE.get(), 11, 11));
        gun.enableShutterAnim("sniper_r");
        return gun;
    });

    public static final RegistryObject<Item> M1895 = REGISTRY.register("m1895", () -> {
        ItemSniperRifleNomag gun = new ItemSniperRifleNomag(new Item.Properties().durability(140), "m1895", "m1895_s", "sniper_r", 5, 25, 48, 20, 246, 186, 4.5F, 0.9F, 5.0F, 1.5F, 0.5F, 2.0F, 0.5F, true, false, ZpAmmo.get(ZpItems.AMMO_7_62X54R.get()));
        gun.addModule(new ModuleInfo(ZpModules.SCOPE_PU.get(), -2, 1));
        gun.addModule(new ModuleInfo(ZpModules.HUNTING_SCOPE.get(), -1, 1));
        gun.enableShutterAnim("sniper_r");
        return gun;
    });

    public static final RegistryObject<Item> TOZ66 = REGISTRY.register("toz66", () -> {
        ItemShotgunNomag gun = new ItemShotgunNomag(new Item.Properties().durability(100), "toz66", "shotgun_s", "shotgun_r2", 2, 20, 9, 18, 42, 36, 8.0F, 4.0F, 20.0F, 18.0F, 0.5F, 1.0F, 0.0F, false, false, ZpAmmo.get(ZpItems.AMMO_12.get()));
        return gun;
    });

    public static final RegistryObject<Item> CUSTOM_SHOTGUN = REGISTRY.register("custom_shotgun", () -> {
        ItemShotgunNomag gun = new ItemShotgunNomag(new Item.Properties().durability(55), "custom_shotgun", "shotgun_s", "shotgun_r2", 1, 30, 9, 18, 42, 34, 12.0F, 12.0F, 20.0F, 18.0F, 0.15F, 2.0F, 1.0F, false, false, ZpAmmo.get(ZpItems.AMMO_12.get()));
        return gun;
    });

    public static final RegistryObject<Item> TOZ66_SHORT = REGISTRY.register("toz66_short", () -> {
        ItemShotgunNomag gun = new ItemShotgunNomag(new Item.Properties().durability(100), "toz66_short", "shotgun_s", "shotgun_r2", 2, 14, 9, 8, 34, 26, 10.0F, 5.0F, 22.0F, 22.0F, 0.5F, 1.0F, 0.0F, false, false, ZpAmmo.get(ZpItems.AMMO_12.get()));
        gun.setRenderType(AGunBase.GunType.PISTOL2);
        return gun;
    });

    public static final RegistryObject<Item> REM870 = REGISTRY.register("rem870", () -> {
        ItemShotgunNomag gun = new ItemShotgunNomag(new Item.Properties().durability(120), "rem870", "shotgun_s", "shotgun_r2", 4, 15, 9, 12, 42, 36, 7.0F, 3.5F, 18.0F, 16.0F, 0.25F, 1.0F, 0.4F, true, false, ZpAmmo.get(ZpItems.AMMO_12.get()));
        gun.addModule(new ModuleInfo(ZpModules.LASER.get(), 6, 6));
        gun.addModule(new ModuleInfo(ZpModules.FLASH_SUPPRESSOR_RIFLE.get(), 11, 11));
        gun.addModule(new ModuleInfo(ZpModules.MUZZLEBRAKE_RIFLE.get(), 11, 11));
        gun.enableShutterAnim("shotgun_r3");
        return gun;
    });

    public static final RegistryObject<Item> SAIGA12 = REGISTRY.register("saiga12", () -> {
        ItemShotgun gun = new ItemShotgun(new Item.Properties().durability(130), "saiga12", "shotgun_s", "saiga_r", 5, 80, 9, 10, 56, 42, 5.0F, 5.0F, 14.0F, 12.0F, 0.5F, 2.0F, 0.6F, true, false, ZpAmmo.get(ZpItems.AMMO_12.get()));
        gun.addModule(new ModuleInfo(ZpModules.LASER.get(), 6, 6));
        gun.addModule(new ModuleInfo(ZpModules.FLASH_SUPPRESSOR_RIFLE.get(), 11, 11));
        gun.addModule(new ModuleInfo(ZpModules.MUZZLEBRAKE_RIFLE.get(), 11, 11));
        gun.addModule(new ModuleInfo(ZpModules.FOREGRIP.get(), 5, 0));
        gun.addModule(new ModuleInfo(ZpModules.ANGLE_FOREGRIP.get(), 5, 0));
        return gun;
    });

    public static final RegistryObject<Item> SPAS12 = REGISTRY.register("spas12", () -> {
        ItemShotgunNomag gun = new ItemShotgunNomag(new Item.Properties().durability(140), "spas12", "shotgun_s", "shotgun_r2", 8, 16, 9, 10, 42, 36, 7.0F, 3.5F, 22.0F, 20.0F, 0.5F, 3.0F, 0.35F, true, true, ZpAmmo.get(ZpItems.AMMO_12.get()));
        gun.addModule(new ModuleInfo(ZpModules.LASER.get(), 6, 6));
        gun.addModule(new ModuleInfo(ZpModules.FLASH_SUPPRESSOR_RIFLE.get(), 11, 11));
        gun.addModule(new ModuleInfo(ZpModules.MUZZLEBRAKE_RIFLE.get(), 11, 11));
        gun.addModule(new ModuleInfo(ZpModules.SILENCER_RIFLE.get(), 11, 11));
        return gun;
    });

    public static final RegistryObject<Item> SODAGUN = REGISTRY.register("sodagun", () -> {
        ItemSodaGun gun = new ItemSodaGun(new Item.Properties().durability(140), "sodagun", "soda_s", "shotgun_r2", 4, 16, 12, 12, 52, 32, 7.0F, 3.5F, 32.0F, 30.0F, 0.5F, 3.0F, 0.0F, false, true, ZpAmmo.get(ZpItems.BURN.get()));
        return gun;
    });

    private ZpGuns() {
    }
}
