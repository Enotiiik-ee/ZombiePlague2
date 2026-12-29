package ru.bouh.zombieplague2.items.gun.modules;

import net.minecraft.world.item.Item;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import ru.bouh.zombieplague2.ZombiePlague2Mod;
import ru.bouh.zombieplague2.items.gun.modules.base.ItemModule;

/**
 * 1.7.10 ItemsZp module block (init, lines 1299..1385): every mod item is created with an
 * explicit numeric id. The id is what AGunBase stores under the "SCOPE"/"BARREL"/"UNDERBARREL"
 * keys in the item NBT and resolves via ItemModule.getModById(int) (AGunBase 879..881, 1064),
 * so ids must match 1.7.10 exactly.
 * m203 (3), gp25 (4) and bipod (5) are deferred: launchers depend on entities (stage F) and bipod
 * on PlayerMiscData. Modifiers are the same as ItemsZp sets after construction.
 */
public final class ZpModules {
    public static final DeferredRegister<Item> REGISTRY =
            DeferredRegister.create(ForgeRegistries.ITEMS, ZombiePlague2Mod.MODID);

    private ZpModules() {
    }

    // --- underbarrel ---
    // id 0: laser
    public static final RegistryObject<ItemModule> LASER = reg("laser", () -> {
        ItemLaser m = new ItemLaser(0, "laser");
        m.setInaccuracyModifier(-0.05F);
        return m;
    });
    // id 1: angle_foregrip
    public static final RegistryObject<ItemModule> ANGLE_FOREGRIP = reg("angle_foregrip", () -> {
        ItemForegrip m = new ItemForegrip(1, "angle_foregrip");
        m.setRecoilHorizontalModifier(-0.1F);
        m.setRecoilVerticalModifier(-0.05F);
        m.setStabilityModifier(0.3F);
        return m;
    });
    // id 2: foregrip
    public static final RegistryObject<ItemModule> FOREGRIP = reg("foregrip", () -> {
        ItemForegrip m = new ItemForegrip(2, "foregrip");
        m.setRecoilHorizontalModifier(-0.05F);
        m.setRecoilVerticalModifier(-0.1F);
        m.setStabilityModifier(0.3F);
        return m;
    });
    // id 3: m203 (1.7.10 ItemsZp:1312)
    public static final RegistryObject<ItemModule> M203 = reg("m203",
            () -> new ItemM203(3, "m203", "m79_s", "m79_r", 20, 50, ru.bouh.zombieplague2.items.gun.ammo.ZpAmmo.get(ru.bouh.zombieplague2.registry.ZpItems.AMMO_GRENADE40MM.get()), 1));
    // id 4: gp25 (1.7.10 ItemsZp:1314)
    public static final RegistryObject<ItemModule> GP25 = reg("gp25",
            () -> new ItemGP25(4, "gp25", "m79_s", "m79_r", 20, 50, ru.bouh.zombieplague2.items.gun.ammo.ZpAmmo.get(ru.bouh.zombieplague2.registry.ZpItems.AMMO_WOG25.get()), 1));
    // id 5: bipod (modifiers only while the player is lying, see ItemBipod)
    public static final RegistryObject<ItemModule> BIPOD = reg("bipod", () -> new ItemBipod(5, "bipod"));

    // --- scopes ---
    // id 6: acog2x
    public static final RegistryObject<ItemModule> ACOG2X = reg("acog2x", () -> {
        ItemScope m = new ItemScope(6, "acog2x", "acogCross", 0.5F);
        m.setInaccuracyModifier(-0.05F);
        return m;
    });
    // id 7: scope_eotech
    public static final RegistryObject<ItemModule> SCOPE_EOTECH = reg("scope_eotech", () -> {
        ItemScope m = new ItemScope(7, "scope_eotech", "null", -1.0F);
        m.setInaccuracyModifier(-0.12F);
        return m;
    });
    // id 8: scope_kobra
    public static final RegistryObject<ItemModule> SCOPE_KOBRA = reg("scope_kobra", () -> {
        ItemScope m = new ItemScope(8, "scope_kobra", "null", -1.0F);
        m.setInaccuracyModifier(-0.12F);
        return m;
    });
    // id 9: scope_kashtan
    public static final RegistryObject<ItemModule> SCOPE_KASHTAN = reg("scope_kashtan", () -> {
        ItemScope m = new ItemScope(9, "scope_kashtan", "psoCross", 0.5F);
        m.setInaccuracyModifier(-0.1F);
        return m;
    });
    // id 10: pistol_scope
    public static final RegistryObject<ItemModule> PISTOL_SCOPE = reg("pistol_scope", () -> {
        ItemScope m = new ItemScope(10, "pistol_scope", "huntingCross", 0.55F);
        m.setInaccuracyModifier(-0.05F);
        return m;
    });
    // id 11: scope_pu
    public static final RegistryObject<ItemModule> SCOPE_PU = reg("scope_pu", () -> {
        ItemScope m = new ItemScope(11, "scope_pu", "puCross", 0.6F);
        m.setInaccuracyModifier(-0.05F);
        return m;
    });
    // id 12: hunting_scope
    public static final RegistryObject<ItemModule> HUNTING_SCOPE = reg("hunting_scope", () -> {
        ItemScope m = new ItemScope(12, "hunting_scope", "huntingCross", 0.7F);
        m.setInaccuracyModifier(-0.08F);
        return m;
    });
    // id 13: scope4x
    public static final RegistryObject<ItemModule> SCOPE4X = reg("scope4x", () -> {
        ItemScope m = new ItemScope(13, "scope4x", "poCross", 0.65F);
        m.setInaccuracyModifier(-0.08F);
        return m;
    });
    // id 14: pso4x
    public static final RegistryObject<ItemModule> PSO4X = reg("pso4x", () -> {
        ItemScope m = new ItemScope(14, "pso4x", "psoCross", 0.65F);
        m.setInaccuracyModifier(-0.08F);
        return m;
    });
    // id 15: scope6x
    public static final RegistryObject<ItemModule> SCOPE6X = reg("scope6x", () -> {
        ItemScope m = new ItemScope(15, "scope6x", "poCross", 0.8F);
        m.setInaccuracyModifier(-0.1F);
        return m;
    });
    // id 16: pso6x
    public static final RegistryObject<ItemModule> PSO6X = reg("pso6x", () -> {
        ItemScope m = new ItemScope(16, "pso6x", "psoCross", 0.8F);
        m.setInaccuracyModifier(-0.1F);
        return m;
    });
    // id 17: anPvs4 (1.20.1 resource path must be lowercase: registry id anpvs4)
    public static final RegistryObject<ItemModule> ANPVS4 = reg("anpvs4", () -> {
        ItemNVScope m = new ItemNVScope(17, "anPvs4", "anPvsCross", 0.6F);
        m.setInaccuracyModifier(-0.08F);
        return m;
    });
    // id 18: nspu
    public static final RegistryObject<ItemModule> NSPU = reg("nspu", () -> {
        ItemNVScope m = new ItemNVScope(18, "nspu", "psoCross", 0.6F);
        m.setInaccuracyModifier(-0.08F);
        return m;
    });

    // --- barrel ---
    // id 19: flashSuppressor_pistol (1.20.1 resource path must be lowercase: id flashsuppressor_pistol)
    public static final RegistryObject<ItemModule> FLASH_SUPPRESSOR_PISTOL = reg("flashsuppressor_pistol", () -> {
        ItemFlashSuppressor m = new ItemFlashSuppressor(19, "flashSuppressor_pistol");
        m.setRecoilHorizontalModifier(-0.06F);
        return m;
    });
    // id 20: flashSuppressor_rifle (1.20.1 resource path must be lowercase: id flashsuppressor_rifle)
    public static final RegistryObject<ItemModule> FLASH_SUPPRESSOR_RIFLE = reg("flashsuppressor_rifle", () -> {
        ItemFlashSuppressor m = new ItemFlashSuppressor(20, "flashSuppressor_rifle");
        m.setRecoilHorizontalModifier(-0.06F);
        return m;
    });
    // id 21: muzzlebrake_rifle
    public static final RegistryObject<ItemModule> MUZZLEBRAKE_RIFLE = reg("muzzlebrake_rifle", () -> {
        ItemMuzzleBrake m = new ItemMuzzleBrake(21, "muzzlebrake_rifle");
        m.setRecoilVerticalModifier(-0.1F);
        m.setRecoilHorizontalModifier(-0.1F);
        m.setDistanceModifier(-0.1F);
        return m;
    });
    // id 22: muzzlebrake_pistol
    public static final RegistryObject<ItemModule> MUZZLEBRAKE_PISTOL = reg("muzzlebrake_pistol", () -> {
        ItemMuzzleBrake m = new ItemMuzzleBrake(22, "muzzlebrake_pistol");
        m.setRecoilVerticalModifier(-0.1F);
        m.setRecoilHorizontalModifier(-0.1F);
        m.setDistanceModifier(-0.1F);
        return m;
    });
    // id 23: silencer_rifle
    public static final RegistryObject<ItemModule> SILENCER_RIFLE = reg("silencer_rifle", () -> {
        ItemSilencer m = new ItemSilencer(23, "silencer_rifle");
        m.setRecoilVerticalModifier(-0.05F);
        m.setRecoilHorizontalModifier(0.05F);
        m.setInaccuracyModifier(-0.05F);
        return m;
    });
    // id 24: silencer_pistol
    public static final RegistryObject<ItemModule> SILENCER_PISTOL = reg("silencer_pistol", () -> {
        ItemSilencer m = new ItemSilencer(24, "silencer_pistol");
        m.setRecoilVerticalModifier(-0.05F);
        m.setRecoilHorizontalModifier(0.05F);
        m.setInaccuracyModifier(-0.05F);
        return m;
    });

    @SuppressWarnings("unchecked")
    private static RegistryObject<ItemModule> reg(String name, java.util.function.Supplier<ItemModule> supplier) {
        return (RegistryObject<ItemModule>) (RegistryObject<?>) REGISTRY.register(name, supplier);
    }

    /** Resolves a ported module by its 1.7.10 numeric id. */
    public static ItemModule byId(int id) {
        return ItemModule.getModById(id);
    }
}
