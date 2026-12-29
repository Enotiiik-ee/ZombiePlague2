package ru.bouh.zombieplague2.registry;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import ru.bouh.zombieplague2.ZombiePlague2Mod;

/**
 * Custom sounds of 1.7.10 (assets/zombieplague2/sounds.json, 153 ogg files). Only the sounds
 * referenced by already ported code are added here; the rest arrive with their subsystems.
 * Variable-range events are enough to play them via Level#playSound; names match sounds.json keys.
 */
public final class ZpSounds {
    /** 1.7.10 "zombieplague2:cloth" (used by bandages and kits). */
    public static final SoundEvent CLOTH =
            SoundEvent.createVariableRangeEvent(new ResourceLocation(ZombiePlague2Mod.MODID, "cloth"));
    /** 1.7.10 "zombieplague2:syringe". */
    public static final SoundEvent SYRINGE =
            SoundEvent.createVariableRangeEvent(new ResourceLocation(ZombiePlague2Mod.MODID, "syringe"));

    public static final net.minecraftforge.registries.DeferredRegister<SoundEvent> REGISTRY =
            net.minecraftforge.registries.DeferredRegister.create(net.minecraftforge.registries.ForgeRegistries.SOUND_EVENTS,
                    ZombiePlague2Mod.MODID);
    public static final net.minecraftforge.registries.RegistryObject<SoundEvent> SAW = register("saw");
    public static final net.minecraftforge.registries.RegistryObject<SoundEvent> ELECTRO = register("electro");
    public static final net.minecraftforge.registries.RegistryObject<SoundEvent> BOOK = register("book");
    public static final net.minecraftforge.registries.RegistryObject<SoundEvent> NAUSEA = register("nausea");
    public static final net.minecraftforge.registries.RegistryObject<SoundEvent> PNV = register("pnv");
    public static final net.minecraftforge.registries.RegistryObject<SoundEvent> GEIGER1 = register("geiger1");
    public static final net.minecraftforge.registries.RegistryObject<SoundEvent> GEIGER2 = register("geiger2");
    public static final net.minecraftforge.registries.RegistryObject<SoundEvent> GEIGER3 = register("geiger3");
    /** Bullet impact sounds (1.7.10 RegisterHit: metal1 / concrete1 / wood1 / impact1 / dirt1). */
    public static final net.minecraftforge.registries.RegistryObject<SoundEvent> METAL1 = register("metal1");
    public static final net.minecraftforge.registries.RegistryObject<SoundEvent> CONCRETE1 = register("concrete1");
    public static final net.minecraftforge.registries.RegistryObject<SoundEvent> WOOD1 = register("wood1");
    public static final net.minecraftforge.registries.RegistryObject<SoundEvent> IMPACT1 = register("impact1");
    public static final net.minecraftforge.registries.RegistryObject<SoundEvent> DIRT1 = register("dirt1");

    private static net.minecraftforge.registries.RegistryObject<SoundEvent> register(String name) {
        return REGISTRY.register(name, () -> SoundEvent.createVariableRangeEvent(
                new ResourceLocation(ZombiePlague2Mod.MODID, name)));
    }

    // --- generated from assets/zombieplague2/sounds/*.ogg (1.7.10 sound ids == file names) ---
    public static final net.minecraftforge.registries.RegistryObject<SoundEvent> AIRDROP = register("airdrop");
    public static final net.minecraftforge.registries.RegistryObject<SoundEvent> AK12_R = register("ak12_r");
    public static final net.minecraftforge.registries.RegistryObject<SoundEvent> AK12_S = register("ak12_s");
    public static final net.minecraftforge.registries.RegistryObject<SoundEvent> AKM_R = register("akm_r");
    public static final net.minecraftforge.registries.RegistryObject<SoundEvent> AKM_S = register("akm_s");
    public static final net.minecraftforge.registries.RegistryObject<SoundEvent> AKSU_R = register("aksu_r");
    public static final net.minecraftforge.registries.RegistryObject<SoundEvent> AKSU_S = register("aksu_s");
    public static final net.minecraftforge.registries.RegistryObject<SoundEvent> AR15_R = register("ar15_r");
    public static final net.minecraftforge.registries.RegistryObject<SoundEvent> AR15_S = register("ar15_s");
    public static final net.minecraftforge.registries.RegistryObject<SoundEvent> ASVAL_R = register("asval_r");
    public static final net.minecraftforge.registries.RegistryObject<SoundEvent> AUG_R = register("aug_r");
    public static final net.minecraftforge.registries.RegistryObject<SoundEvent> AUG_S = register("aug_s");
    public static final net.minecraftforge.registries.RegistryObject<SoundEvent> BARRETT_M82A1_R = register("barrett_m82a1_r");
    public static final net.minecraftforge.registries.RegistryObject<SoundEvent> BARRETT_M82A1_S = register("barrett_m82a1_s");
    public static final net.minecraftforge.registries.RegistryObject<SoundEvent> BIZON_R = register("bizon_r");
    public static final net.minecraftforge.registries.RegistryObject<SoundEvent> BIZON_S = register("bizon_s");
    public static final net.minecraftforge.registries.RegistryObject<SoundEvent> BLASER93_R = register("blaser93_r");
    public static final net.minecraftforge.registries.RegistryObject<SoundEvent> BLASER93_S = register("blaser93_s");
    public static final net.minecraftforge.registries.RegistryObject<SoundEvent> BONE = register("bone");
    public static final net.minecraftforge.registries.RegistryObject<SoundEvent> BREATH = register("breath");
    public static final net.minecraftforge.registries.RegistryObject<SoundEvent> BREATH2 = register("breath2");
    public static final net.minecraftforge.registries.RegistryObject<SoundEvent> CARAMEL_GUN_R = register("caramel_gun_r");
    public static final net.minecraftforge.registries.RegistryObject<SoundEvent> CARAMEL_GUN_S = register("caramel_gun_s");
    public static final net.minecraftforge.registries.RegistryObject<SoundEvent> CASULL290_R = register("casull290_r");
    public static final net.minecraftforge.registries.RegistryObject<SoundEvent> CASULL290_S = register("casull290_s");
    public static final net.minecraftforge.registries.RegistryObject<SoundEvent> CROSSBOW_R = register("crossbow_r");
    public static final net.minecraftforge.registries.RegistryObject<SoundEvent> CROSSBOW_S = register("crossbow_s");
    public static final net.minecraftforge.registries.RegistryObject<SoundEvent> CUSTOM_PISTOL_R = register("custom_pistol_r");
    public static final net.minecraftforge.registries.RegistryObject<SoundEvent> CUSTOM_PISTOL_S = register("custom_pistol_s");
    public static final net.minecraftforge.registries.RegistryObject<SoundEvent> CUSTOM_RIFLE_R = register("custom_rifle_r");
    public static final net.minecraftforge.registries.RegistryObject<SoundEvent> CUSTOM_RIFLE_S = register("custom_rifle_s");
    public static final net.minecraftforge.registries.RegistryObject<SoundEvent> CUSTOM_SNIPER_S = register("custom_sniper_s");
    public static final net.minecraftforge.registries.RegistryObject<SoundEvent> DEAGLE_R = register("deagle_r");
    public static final net.minecraftforge.registries.RegistryObject<SoundEvent> DEAGLE_S = register("deagle_s");
    public static final net.minecraftforge.registries.RegistryObject<SoundEvent> EXPLOSION = register("explosion");
    public static final net.minecraftforge.registries.RegistryObject<SoundEvent> EXPLOSION_FAR = register("explosion_far");
    public static final net.minecraftforge.registries.RegistryObject<SoundEvent> FAL_R = register("fal_r");
    public static final net.minecraftforge.registries.RegistryObject<SoundEvent> FAL_S = register("fal_s");
    public static final net.minecraftforge.registries.RegistryObject<SoundEvent> FAR_S = register("far_s");
    public static final net.minecraftforge.registries.RegistryObject<SoundEvent> FIVESEVEN_R = register("fiveseven_r");
    public static final net.minecraftforge.registries.RegistryObject<SoundEvent> FIVESEVEN_S = register("fiveseven_s");
    public static final net.minecraftforge.registries.RegistryObject<SoundEvent> FLARE = register("flare");
    public static final net.minecraftforge.registries.RegistryObject<SoundEvent> FLARE_R = register("flare_r");
    public static final net.minecraftforge.registries.RegistryObject<SoundEvent> FLARE_S = register("flare_s");
    public static final net.minecraftforge.registries.RegistryObject<SoundEvent> G36K_R = register("g36k_r");
    public static final net.minecraftforge.registries.RegistryObject<SoundEvent> G36K_S = register("g36k_s");
    public static final net.minecraftforge.registries.RegistryObject<SoundEvent> GAUSS_R = register("gauss_r");
    public static final net.minecraftforge.registries.RegistryObject<SoundEvent> GAUSS_S = register("gauss_s");
    public static final net.minecraftforge.registries.RegistryObject<SoundEvent> GLOCK_R = register("glock_r");
    public static final net.minecraftforge.registries.RegistryObject<SoundEvent> GLOCK_S = register("glock_s");
    public static final net.minecraftforge.registries.RegistryObject<SoundEvent> GRENADE_DETONATE = register("grenade_detonate");
    public static final net.minecraftforge.registries.RegistryObject<SoundEvent> GRENADE_RICO = register("grenade_rico");
    public static final net.minecraftforge.registries.RegistryObject<SoundEvent> HEADSHOT2 = register("headshot2");
    public static final net.minecraftforge.registries.RegistryObject<SoundEvent> HEADSHOT3 = register("headshot3");
    public static final net.minecraftforge.registries.RegistryObject<SoundEvent> HEART = register("heart");
    public static final net.minecraftforge.registries.RegistryObject<SoundEvent> HOLSTER = register("holster");
    public static final net.minecraftforge.registries.RegistryObject<SoundEvent> HURT1 = register("hurt1");
    public static final net.minecraftforge.registries.RegistryObject<SoundEvent> IMPACTMEAT = register("impactmeat");
    public static final net.minecraftforge.registries.RegistryObject<SoundEvent> LOCK_FAIL = register("lock_fail");
    public static final net.minecraftforge.registries.RegistryObject<SoundEvent> LOCK_OPEN = register("lock_open");
    public static final net.minecraftforge.registries.RegistryObject<SoundEvent> M16_R = register("m16_r");
    public static final net.minecraftforge.registries.RegistryObject<SoundEvent> M16_S = register("m16_s");
    public static final net.minecraftforge.registries.RegistryObject<SoundEvent> M1894_S = register("m1894_s");
    public static final net.minecraftforge.registries.RegistryObject<SoundEvent> M1895_S = register("m1895_s");
    public static final net.minecraftforge.registries.RegistryObject<SoundEvent> M1911_R = register("m1911_r");
    public static final net.minecraftforge.registries.RegistryObject<SoundEvent> M1911_S = register("m1911_s");
    public static final net.minecraftforge.registries.RegistryObject<SoundEvent> M24_S = register("m24_s");
    public static final net.minecraftforge.registries.RegistryObject<SoundEvent> M249_R = register("m249_r");
    public static final net.minecraftforge.registries.RegistryObject<SoundEvent> M249_S = register("m249_s");
    public static final net.minecraftforge.registries.RegistryObject<SoundEvent> M4_R = register("m4_r");
    public static final net.minecraftforge.registries.RegistryObject<SoundEvent> M4_S = register("m4_s");
    public static final net.minecraftforge.registries.RegistryObject<SoundEvent> M79_R = register("m79_r");
    public static final net.minecraftforge.registries.RegistryObject<SoundEvent> M79_S = register("m79_s");
    public static final net.minecraftforge.registries.RegistryObject<SoundEvent> MAC10_R = register("mac10_r");
    public static final net.minecraftforge.registries.RegistryObject<SoundEvent> MAC10_S = register("mac10_s");
    public static final net.minecraftforge.registries.RegistryObject<SoundEvent> MINI_UZI_R = register("mini_uzi_r");
    public static final net.minecraftforge.registries.RegistryObject<SoundEvent> MINI_UZI_S = register("mini_uzi_s");
    public static final net.minecraftforge.registries.RegistryObject<SoundEvent> MINI14_R = register("mini14_r");
    public static final net.minecraftforge.registries.RegistryObject<SoundEvent> MINI14_S = register("mini14_s");
    public static final net.minecraftforge.registries.RegistryObject<SoundEvent> MOSIN_S = register("mosin_s");
    public static final net.minecraftforge.registries.RegistryObject<SoundEvent> MP40_R = register("mp40_r");
    public static final net.minecraftforge.registries.RegistryObject<SoundEvent> MP40_S = register("mp40_s");
    public static final net.minecraftforge.registries.RegistryObject<SoundEvent> MP5_HL_S = register("mp5_hl_s");
    public static final net.minecraftforge.registries.RegistryObject<SoundEvent> MP5_R = register("mp5_r");
    public static final net.minecraftforge.registries.RegistryObject<SoundEvent> MP5_S = register("mp5_s");
    public static final net.minecraftforge.registries.RegistryObject<SoundEvent> OC14_R = register("oc14_r");
    public static final net.minecraftforge.registries.RegistryObject<SoundEvent> OC14_S = register("oc14_s");
    public static final net.minecraftforge.registries.RegistryObject<SoundEvent> P90_R = register("p90_r");
    public static final net.minecraftforge.registries.RegistryObject<SoundEvent> P90_S = register("p90_s");
    public static final net.minecraftforge.registries.RegistryObject<SoundEvent> PKM_R = register("pkm_r");
    public static final net.minecraftforge.registries.RegistryObject<SoundEvent> PKM_S = register("pkm_s");
    public static final net.minecraftforge.registries.RegistryObject<SoundEvent> PM_R = register("pm_r");
    public static final net.minecraftforge.registries.RegistryObject<SoundEvent> PM_S = register("pm_s");
    public static final net.minecraftforge.registries.RegistryObject<SoundEvent> PPSH_R = register("ppsh_r");
    public static final net.minecraftforge.registries.RegistryObject<SoundEvent> PPSH_S = register("ppsh_s");
    public static final net.minecraftforge.registries.RegistryObject<SoundEvent> RADAR = register("radar");
    public static final net.minecraftforge.registries.RegistryObject<SoundEvent> RELOAD_R = register("reload_r");
    public static final net.minecraftforge.registries.RegistryObject<SoundEvent> RELOAD_R2 = register("reload_r2");
    public static final net.minecraftforge.registries.RegistryObject<SoundEvent> REVOLVER_R = register("revolver_r");
    public static final net.minecraftforge.registries.RegistryObject<SoundEvent> REVOLVER_S = register("revolver_s");
    public static final net.minecraftforge.registries.RegistryObject<SoundEvent> ROCKET = register("rocket");
    public static final net.minecraftforge.registries.RegistryObject<SoundEvent> ROCKET2 = register("rocket2");
    public static final net.minecraftforge.registries.RegistryObject<SoundEvent> RPG_R = register("rpg_r");
    public static final net.minecraftforge.registries.RegistryObject<SoundEvent> RPG_S = register("rpg_s");
    public static final net.minecraftforge.registries.RegistryObject<SoundEvent> RPK_R = register("rpk_r");
    public static final net.minecraftforge.registries.RegistryObject<SoundEvent> RPK_S = register("rpk_s");
    public static final net.minecraftforge.registries.RegistryObject<SoundEvent> SAIGA_R = register("saiga_r");
    public static final net.minecraftforge.registries.RegistryObject<SoundEvent> SCAR_R = register("scar_r");
    public static final net.minecraftforge.registries.RegistryObject<SoundEvent> SCAR_S = register("scar_s");
    public static final net.minecraftforge.registries.RegistryObject<SoundEvent> SCARE_GUN_R = register("scare_gun_r");
    public static final net.minecraftforge.registries.RegistryObject<SoundEvent> SCARE_GUN_S = register("scare_gun_s");
    public static final net.minecraftforge.registries.RegistryObject<SoundEvent> SCOUT_R = register("scout_r");
    public static final net.minecraftforge.registries.RegistryObject<SoundEvent> SCOUT_S = register("scout_s");
    public static final net.minecraftforge.registries.RegistryObject<SoundEvent> SELECT = register("select");
    public static final net.minecraftforge.registries.RegistryObject<SoundEvent> SG550_R = register("sg550_r");
    public static final net.minecraftforge.registries.RegistryObject<SoundEvent> SG550_S = register("sg550_s");
    public static final net.minecraftforge.registries.RegistryObject<SoundEvent> SHELL_DROP = register("shell_drop");
    public static final net.minecraftforge.registries.RegistryObject<SoundEvent> SHELL_R = register("shell_r");
    public static final net.minecraftforge.registries.RegistryObject<SoundEvent> SHOTGUN_R = register("shotgun_r");
    public static final net.minecraftforge.registries.RegistryObject<SoundEvent> SHOTGUN_R2 = register("shotgun_r2");
    public static final net.minecraftforge.registries.RegistryObject<SoundEvent> SHOTGUN_R3 = register("shotgun_r3");
    public static final net.minecraftforge.registries.RegistryObject<SoundEvent> SHOTGUN_S = register("shotgun_s");
    public static final net.minecraftforge.registries.RegistryObject<SoundEvent> SILENCED_S = register("silenced_s");
    public static final net.minecraftforge.registries.RegistryObject<SoundEvent> SKS_R = register("sks_r");
    public static final net.minecraftforge.registries.RegistryObject<SoundEvent> SKS_S = register("sks_s");
    public static final net.minecraftforge.registries.RegistryObject<SoundEvent> SNIPER_R = register("sniper_r");
    public static final net.minecraftforge.registries.RegistryObject<SoundEvent> SODA_S = register("soda_s");
    public static final net.minecraftforge.registries.RegistryObject<SoundEvent> SPORTER_R = register("sporter_r");
    public static final net.minecraftforge.registries.RegistryObject<SoundEvent> SPORTER_S = register("sporter_s");
    public static final net.minecraftforge.registries.RegistryObject<SoundEvent> SVD_R = register("svd_r");
    public static final net.minecraftforge.registries.RegistryObject<SoundEvent> SVD_S = register("svd_s");
    public static final net.minecraftforge.registries.RegistryObject<SoundEvent> TT_R = register("tt_r");
    public static final net.minecraftforge.registries.RegistryObject<SoundEvent> TT_S = register("tt_s");
    public static final net.minecraftforge.registries.RegistryObject<SoundEvent> UMP_R = register("ump_r");
    public static final net.minecraftforge.registries.RegistryObject<SoundEvent> UMP_S = register("ump_s");
    public static final net.minecraftforge.registries.RegistryObject<SoundEvent> VSS_R = register("vss_r");
    public static final net.minecraftforge.registries.RegistryObject<SoundEvent> WALTHER_R = register("walther_r");
    public static final net.minecraftforge.registries.RegistryObject<SoundEvent> WALTHER_S = register("walther_s");
    private static final java.util.Map<String, net.minecraftforge.registries.RegistryObject<SoundEvent>> BY_NAME = new java.util.HashMap<>();
    static {
        for (net.minecraftforge.registries.RegistryObject<SoundEvent> ro : REGISTRY.getEntries()) {
            BY_NAME.put(ro.getId().getPath(), ro);
        }
    }

    /** Resolves a 1.7.10 sound id ("zombieplague2:deagle_s" or "deagle_s") to the registered event. */
    public static SoundEvent getByName(String name) {
        String path = name.startsWith(ZombiePlague2Mod.MODID + ":") ? name.substring(ZombiePlague2Mod.MODID.length() + 1) : name;
        if ("cloth".equals(path)) {
            return CLOTH;
        }
        if ("syringe".equals(path)) {
            return SYRINGE;
        }
        net.minecraftforge.registries.RegistryObject<SoundEvent> ro = BY_NAME.get(path);
        return ro == null ? null : ro.get();
    }

    private ZpSounds() {
    }
}
