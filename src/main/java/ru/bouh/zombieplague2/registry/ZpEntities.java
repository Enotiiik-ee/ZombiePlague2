package ru.bouh.zombieplague2.registry;

import java.util.LinkedHashMap;
import java.util.Map;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import ru.bouh.zombieplague2.ZombiePlague2Mod;
import ru.bouh.zombieplague2.entity.zombie.AZombieBase;
import ru.bouh.zombieplague2.entity.zombie.ZpZombieKind;
import ru.bouh.zombieplague2.entity.projectile.EntityAcid;
import ru.bouh.zombieplague2.entity.projectile.EntityCustomRocket;
import ru.bouh.zombieplague2.entity.projectile.EntityGlassBottle;
import ru.bouh.zombieplague2.entity.projectile.EntityPlate;
import ru.bouh.zombieplague2.entity.projectile.EntityTrashProjectile;
import ru.bouh.zombieplague2.fun.rockets.EntityIglaRocket;
import ru.bouh.zombieplague2.fun.rockets.EntityJavelinRocket;
import ru.bouh.zombieplague2.entity.projectile.EntityFlare;
import ru.bouh.zombieplague2.entity.projectile.EntityFlare2;
import ru.bouh.zombieplague2.entity.projectile.EntityGrenade40;
import ru.bouh.zombieplague2.entity.projectile.EntityRocket;
import ru.bouh.zombieplague2.entity.projectile.EntityWog25;

/** Entity registry (stage F): 40mm underbarrel grenades. */
public final class ZpEntities {
    public static final DeferredRegister<EntityType<?>> REGISTRY =
            DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, ZombiePlague2Mod.MODID);

    /** 1.7.10 addEntityZombieMob registrations: 13 custom zombies with their skin sets. */
    public static final Map<RegistryObject<EntityType<AZombieBase>>, ZpZombieKind> ZOMBIES = new LinkedHashMap<>();
    public static final RegistryObject<EntityType<AZombieBase>> CITIZEN = zombie("citizenzp", ZpZombieKind.CITIZEN);
    public static final RegistryObject<EntityType<AZombieBase>> MINER = zombie("minerzp", ZpZombieKind.MINER);
    public static final RegistryObject<EntityType<AZombieBase>> DROWNED = zombie("drownedzp", ZpZombieKind.DROWNED);
    public static final RegistryObject<EntityType<AZombieBase>> STRONG = zombie("strongzp", ZpZombieKind.STRONG);
    public static final RegistryObject<EntityType<AZombieBase>> HUNTER = zombie("hunterzp", ZpZombieKind.HUNTER);
    public static final RegistryObject<EntityType<AZombieBase>> TANK = zombie("tankzp", ZpZombieKind.TANK);
    public static final RegistryObject<EntityType<AZombieBase>> MILITARY = zombie("militaryzp", ZpZombieKind.MILITARY);
    public static final RegistryObject<EntityType<AZombieBase>> SPRINTER = zombie("sprinterzp", ZpZombieKind.SPRINTER);
    public static final RegistryObject<EntityType<AZombieBase>> SWAMP = zombie("swampzp", ZpZombieKind.SWAMP);
    public static final RegistryObject<EntityType<AZombieBase>> BURNED = zombie("burnedzp", ZpZombieKind.BURNED);
    public static final RegistryObject<EntityType<AZombieBase>> WOLF = zombie("wolfzp", ZpZombieKind.WOLF);
    public static final RegistryObject<EntityType<AZombieBase>> HALLOWEEN = zombie("halloweenzp", ZpZombieKind.HALLOWEEN);
    public static final RegistryObject<EntityType<AZombieBase>> NEW_YEAR = zombie("new_yearzp", ZpZombieKind.NEW_YEAR);

    private static RegistryObject<EntityType<AZombieBase>> zombie(String id, ZpZombieKind kind) {
        RegistryObject<EntityType<AZombieBase>> object = REGISTRY.register(id, () ->
                EntityType.Builder.<AZombieBase>of((type, level) -> new AZombieBase(type, level, kind), MobCategory.MONSTER)
                        .sized(0.6F, kind == ZpZombieKind.WOLF ? 0.8F : 1.8F).clientTrackingRange(96).updateInterval(2)
                        .build(new ResourceLocation(ZombiePlague2Mod.MODID, id).toString()));
        ZOMBIES.put(object, kind);
        return object;
    }

    public static AZombieBase create(ZpZombieKind kind, net.minecraft.world.level.Level level) {
        for (Map.Entry<RegistryObject<EntityType<AZombieBase>>, ZpZombieKind> entry : ZOMBIES.entrySet()) {
            if (entry.getValue() == kind) {
                return entry.getKey().get().create(level);
            }
        }
        return null;
    }
    public static final RegistryObject<EntityType<EntityGrenade40>> GRENADE_40 = REGISTRY.register("grenade_40",
            () -> EntityType.Builder.<EntityGrenade40>of(EntityGrenade40::new, MobCategory.MISC)
                    .sized(0.2F, 0.2F).clientTrackingRange(4).updateInterval(10)
                    .build(new ResourceLocation(ZombiePlague2Mod.MODID, "grenade_40").toString()));
    public static final RegistryObject<EntityType<EntityWog25>> WOG_25 = REGISTRY.register("wog_25",
            () -> EntityType.Builder.<EntityWog25>of(EntityWog25::new, MobCategory.MISC)
                    .sized(0.2F, 0.2F).clientTrackingRange(4).updateInterval(10)
                    .build(new ResourceLocation(ZombiePlague2Mod.MODID, "wog_25").toString()));
    public static final RegistryObject<EntityType<EntityRocket>> ROCKET = REGISTRY.register("rocket",
            () -> EntityType.Builder.<EntityRocket>of(EntityRocket::new, MobCategory.MISC)
                    .sized(0.25F, 0.25F).clientTrackingRange(4).updateInterval(10)
                    .build(new ResourceLocation(ZombiePlague2Mod.MODID, "rocket").toString()));
    public static final RegistryObject<EntityType<EntityCustomRocket>> CUSTOM_ROCKET = REGISTRY.register("custom_rocket",
            () -> EntityType.Builder.<EntityCustomRocket>of(EntityCustomRocket::new, MobCategory.MISC)
                    .sized(0.25F, 0.25F).clientTrackingRange(4).updateInterval(10)
                    .build(new ResourceLocation(ZombiePlague2Mod.MODID, "custom_rocket").toString()));
    public static final RegistryObject<EntityType<EntityFlare>> FLARE = REGISTRY.register("flare",
            () -> EntityType.Builder.<EntityFlare>of(EntityFlare::new, MobCategory.MISC)
                    .sized(0.2F, 0.2F).clientTrackingRange(4).updateInterval(10)
                    .build(new ResourceLocation(ZombiePlague2Mod.MODID, "flare").toString()));
    public static final RegistryObject<EntityType<EntityFlare2>> FLARE_2 = REGISTRY.register("flare_2",
            () -> EntityType.Builder.<EntityFlare2>of(EntityFlare2::new, MobCategory.MISC)
                    .sized(0.25F, 0.25F).clientTrackingRange(4).updateInterval(10)
                    .build(new ResourceLocation(ZombiePlague2Mod.MODID, "flare_2").toString()));
    public static final RegistryObject<EntityType<EntityJavelinRocket>> JAVELIN_ROCKET = REGISTRY.register("javelin_rocket",
            () -> EntityType.Builder.<EntityJavelinRocket>of(EntityJavelinRocket::new, MobCategory.MISC)
                    .sized(0.25F, 0.25F).clientTrackingRange(8).updateInterval(10)
                    .build(new ResourceLocation(ZombiePlague2Mod.MODID, "javelin_rocket").toString()));
    public static final RegistryObject<EntityType<EntityIglaRocket>> IGLA_ROCKET = REGISTRY.register("igla_rocket",
            () -> EntityType.Builder.<EntityIglaRocket>of(EntityIglaRocket::new, MobCategory.MISC)
                    .sized(0.25F, 0.25F).clientTrackingRange(8).updateInterval(10)
                    .build(new ResourceLocation(ZombiePlague2Mod.MODID, "igla_rocket").toString()));

    /** 1.7.10 EntityRock / EntityTrashBrick / EntityTrashBone / EntityTrashRottenFlesh. */
    public static final RegistryObject<EntityType<EntityTrashProjectile>> TRASH_ROCK = trash("trash_rock", EntityTrashProjectile.Variant.ROCK);
    public static final RegistryObject<EntityType<EntityTrashProjectile>> TRASH_BRICK = trash("trash_brick", EntityTrashProjectile.Variant.BRICK);
    public static final RegistryObject<EntityType<EntityTrashProjectile>> TRASH_BONE = trash("trash_bone", EntityTrashProjectile.Variant.BONE);
    public static final RegistryObject<EntityType<EntityTrashProjectile>> TRASH_FLESH = trash("trash_flesh", EntityTrashProjectile.Variant.FLESH);

    private static RegistryObject<EntityType<EntityTrashProjectile>> trash(String id, EntityTrashProjectile.Variant variant) {
        return REGISTRY.register(id, () -> EntityType.Builder.<EntityTrashProjectile>of(
                        (type, level) -> new EntityTrashProjectile(type, level, variant), MobCategory.MISC)
                .sized(0.25F, 0.25F).clientTrackingRange(4).updateInterval(10)
                .build(new ResourceLocation(ZombiePlague2Mod.MODID, id).toString()));
    }

    public static final RegistryObject<EntityType<EntityAcid>> ACID = REGISTRY.register("acid", () ->
            EntityType.Builder.<EntityAcid>of(EntityAcid::new, MobCategory.MISC)
                    .sized(0.25F, 0.25F).clientTrackingRange(4).updateInterval(10)
                    .build(new ResourceLocation(ZombiePlague2Mod.MODID, "acid").toString()));
    public static final RegistryObject<EntityType<EntityGlassBottle>> GLASS_BOTTLE = REGISTRY.register("glass_bottle", () ->
            EntityType.Builder.<EntityGlassBottle>of(EntityGlassBottle::new, MobCategory.MISC)
                    .sized(0.25F, 0.25F).clientTrackingRange(4).updateInterval(10)
                    .build(new ResourceLocation(ZombiePlague2Mod.MODID, "glass_bottle").toString()));
    public static final RegistryObject<EntityType<EntityPlate>> PLATE = REGISTRY.register("plate", () ->
            EntityType.Builder.<EntityPlate>of(EntityPlate::new, MobCategory.MISC)
                    .sized(0.25F, 0.25F).clientTrackingRange(4).updateInterval(10)
                    .build(new ResourceLocation(ZombiePlague2Mod.MODID, "plate").toString()));

    /** 1.7.10 EntitiesZp throwables (ItemsZp): frag/gas/smoke grenades, holy water, tnt, rock, rot, trap, plate bait. */
    public static final RegistryObject<EntityType<ru.bouh.zombieplague2.entity.projectile.EntityGrenade>> GRENADE =
            throwable("grenade", ru.bouh.zombieplague2.entity.projectile.EntityGrenade::new);
    public static final RegistryObject<EntityType<ru.bouh.zombieplague2.entity.projectile.EntityGrenadeGas>> GRENADE_GAS =
            throwable("grenade_gas", ru.bouh.zombieplague2.entity.projectile.EntityGrenadeGas::new);
    public static final RegistryObject<EntityType<ru.bouh.zombieplague2.entity.projectile.EntityGrenadeSmoke>> GRENADE_SMOKE =
            throwable("grenade_smoke", ru.bouh.zombieplague2.entity.projectile.EntityGrenadeSmoke::new);
    public static final RegistryObject<EntityType<ru.bouh.zombieplague2.entity.projectile.EntityHolywater>> HOLYWATER =
            throwable("holywater", ru.bouh.zombieplague2.entity.projectile.EntityHolywater::new);
    public static final RegistryObject<EntityType<ru.bouh.zombieplague2.entity.projectile.EntityTnt>> TNT =
            throwable("tnt", ru.bouh.zombieplague2.entity.projectile.EntityTnt::new);
    public static final RegistryObject<EntityType<ru.bouh.zombieplague2.entity.projectile.EntityRock>> ROCK =
            throwable("rock", ru.bouh.zombieplague2.entity.projectile.EntityRock::new);
    public static final RegistryObject<EntityType<ru.bouh.zombieplague2.entity.projectile.EntityRot>> ROT =
            throwable("rot", ru.bouh.zombieplague2.entity.projectile.EntityRot::new);
    public static final RegistryObject<EntityType<ru.bouh.zombieplague2.entity.projectile.EntityTrapGrenade>> TRAP_GRENADE =
            throwable("trap_grenade", ru.bouh.zombieplague2.entity.projectile.EntityTrapGrenade::new);
    public static final RegistryObject<EntityType<ru.bouh.zombieplague2.entity.projectile.EntityPlateBait>> PLATE_BAIT =
            throwable("plate_bait", ru.bouh.zombieplague2.entity.projectile.EntityPlateBait::new);

    private static <T extends net.minecraft.world.entity.Entity> RegistryObject<EntityType<T>> throwable(
            String id, EntityType.EntityFactory<T> factory) {
        return REGISTRY.register(id, () -> EntityType.Builder.of(factory, MobCategory.MISC)
                .sized(0.25F, 0.25F).clientTrackingRange(4).updateInterval(10)
                .build(new ResourceLocation(ZombiePlague2Mod.MODID, id).toString()));
    }

    // ---- 1.7.10 fun rockets (EntitiesZp.addEntity ids; kinchal_rocket keeps the 1.7.10 spelling) ----
    public static final RegistryObject<EntityType<ru.bouh.zombieplague2.fun.rockets.EntityGeran2>> GERAN2 =
            rocket("geran2", ru.bouh.zombieplague2.fun.rockets.EntityGeran2::new);
    public static final RegistryObject<EntityType<ru.bouh.zombieplague2.fun.rockets.EntitySolncepekRocket>> SOLNCEPEK_ROCKET =
            rocket("solncepek_rocket", ru.bouh.zombieplague2.fun.rockets.EntitySolncepekRocket::new);
    public static final RegistryObject<EntityType<ru.bouh.zombieplague2.fun.rockets.EntityKatyushaRocket>> KATYUSHA_ROCKET =
            rocket("katyusha_rocket", ru.bouh.zombieplague2.fun.rockets.EntityKatyushaRocket::new);
    public static final RegistryObject<EntityType<ru.bouh.zombieplague2.fun.rockets.EntityGradRocket>> GRAD_ROCKET =
            rocket("grad_rocket", ru.bouh.zombieplague2.fun.rockets.EntityGradRocket::new);
    public static final RegistryObject<EntityType<ru.bouh.zombieplague2.fun.rockets.EntityKalibrRocket>> KALIBR_ROCKET =
            rocket("kalibr_rocket", ru.bouh.zombieplague2.fun.rockets.EntityKalibrRocket::new);
    public static final RegistryObject<EntityType<ru.bouh.zombieplague2.fun.rockets.EntityKalibrGuidedRocket>> KALIBR_GUIDED_ROCKET =
            rocket("kalibr_guided_rocket", ru.bouh.zombieplague2.fun.rockets.EntityKalibrGuidedRocket::new);
    public static final RegistryObject<EntityType<ru.bouh.zombieplague2.fun.rockets.EntityIskanderRocket>> ISKANDER_ROCKET =
            rocket("iskander_rocket", ru.bouh.zombieplague2.fun.rockets.EntityIskanderRocket::new);
    public static final RegistryObject<EntityType<ru.bouh.zombieplague2.fun.rockets.EntityC300Rocket>> C300_ROCKET =
            rocket("c300_rocket", ru.bouh.zombieplague2.fun.rockets.EntityC300Rocket::new);
    public static final RegistryObject<EntityType<ru.bouh.zombieplague2.fun.rockets.EntityR27Rocket>> R27_ROCKET =
            rocket("r27_rocket", ru.bouh.zombieplague2.fun.rockets.EntityR27Rocket::new);
    public static final RegistryObject<EntityType<ru.bouh.zombieplague2.fun.rockets.EntityOvodRocket>> OVOD_ROCKET =
            rocket("ovod_rocket", ru.bouh.zombieplague2.fun.rockets.EntityOvodRocket::new);
    public static final RegistryObject<EntityType<ru.bouh.zombieplague2.fun.rockets.EntityX101Rocket>> X101_ROCKET =
            rocket("x101_rocket", ru.bouh.zombieplague2.fun.rockets.EntityX101Rocket::new);
    public static final RegistryObject<EntityType<ru.bouh.zombieplague2.fun.rockets.EntityPancirRocket>> PANCIR_ROCKET =
            rocket("pancir_rocket", ru.bouh.zombieplague2.fun.rockets.EntityPancirRocket::new);
    public static final RegistryObject<EntityType<ru.bouh.zombieplague2.fun.rockets.EntityBastionRocket>> BASTION_ROCKET =
            rocket("bastion_rocket", ru.bouh.zombieplague2.fun.rockets.EntityBastionRocket::new);
    public static final RegistryObject<EntityType<ru.bouh.zombieplague2.fun.rockets.EntityUraganRocket>> URAGAN_ROCKET =
            rocket("uragan_rocket", ru.bouh.zombieplague2.fun.rockets.EntityUraganRocket::new);
    public static final RegistryObject<EntityType<ru.bouh.zombieplague2.fun.rockets.EntityKinzhalRocket>> KINZHAL_ROCKET =
            rocket("kinchal_rocket", ru.bouh.zombieplague2.fun.rockets.EntityKinzhalRocket::new);

    private static <T extends net.minecraft.world.entity.Entity> RegistryObject<EntityType<T>> rocket(
            String id, EntityType.EntityFactory<T> factory) {
        return REGISTRY.register(id, () -> EntityType.Builder.of(factory, MobCategory.MISC)
                .sized(0.25F, 0.25F).clientTrackingRange(8).updateInterval(10)
                .build(new ResourceLocation(ZombiePlague2Mod.MODID, id).toString()));
    }

    private ZpEntities() {
    }
}
