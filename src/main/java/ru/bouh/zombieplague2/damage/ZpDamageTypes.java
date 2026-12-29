package ru.bouh.zombieplague2.damage;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.damagesource.DamageType;
import ru.bouh.zombieplague2.ZombiePlague2Mod;

/**
 * Custom damage types of the 1.7.10 mod (ru.BouH_.misc.DamageSourceZp).
 * Descriptions live in data/zombieplague2/damage_type/&lt;id&gt;.json.
 */
public final class ZpDamageTypes {
    public static final ResourceKey<DamageType> STAKES = key("stakes");
    public static final ResourceKey<DamageType> WIRE = key("wire");
    /** 1.7.10 DamageSourceZp.virus: setDamageIsAbsolute + setDamageBypassesArmor. */
    public static final ResourceKey<DamageType> VIRUS = key("virus");
    /** 1.7.10 DamageSourceZp.blood: setDamageIsAbsolute + setDamageBypassesArmor. */
    public static final ResourceKey<DamageType> BLOOD = key("blood");
    /** 1.7.10 DamageSourceZp.causePlayerBulletDamage: EntityDamageSource("bullet") + setDamageBypassesArmor. */
    public static final ResourceKey<DamageType> BULLET = key("bullet");
    /** 1.7.10 DamageSourceZp.causePlayerBulletHeadShotDamage: EntityDamageSource("bullet_headshot") + setDamageBypassesArmor. */
    public static final ResourceKey<DamageType> BULLET_HEADSHOT = key("bullet_headshot");
    /** 1.7.10 DamageSourceZp.acid: 1 damage from the acid counter (EntityManager onUpdate). */
    public static final ResourceKey<DamageType> ACID = key("acid");
    /** 1.7.10 DamageSourceZp.boil: 1 damage from boiling water. */
    public static final ResourceKey<DamageType> BOIL = key("boil");

    private static ResourceKey<DamageType> key(String name) {
        return ResourceKey.create(Registries.DAMAGE_TYPE, new ResourceLocation(ZombiePlague2Mod.MODID, name));
    }

    private ZpDamageTypes() {
    }
}
