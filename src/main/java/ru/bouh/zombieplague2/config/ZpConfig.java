package ru.bouh.zombieplague2.config;

import net.minecraftforge.common.ForgeConfigSpec;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.config.ModConfigEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import ru.bouh.zombieplague2.ZombiePlague2Mod;

/**
 * 1.7.10 ru.BouH_.ConfigZp (config/zpm2.cfg) ported to a ForgeConfigSpec COMMON config.
 * Keys, order, defaults, ranges and comments follow the 1.7.10 register() method, including the
 * swapped 1.7.10 keys: skillsSystemCrafts reads "skillsSystemProgression" and
 * skillsSystemProgression reads "skillsSystemCrafts".
 */
@Mod.EventBusSubscriber(modid = ZombiePlague2Mod.MODID, bus = Mod.EventBusSubscriber.Bus.MOD)
public final class ZpConfig {
    public static final ForgeConfigSpec SPEC;
    private static final ForgeConfigSpec.BooleanValue NIGHT7;
    private static final ForgeConfigSpec.BooleanValue FORCE_ZOMBIE_TRACKING_UPDATE;
    private static final ForgeConfigSpec.BooleanValue FORCE_PLAYER_TRACKING_UPDATE;
    private static final ForgeConfigSpec.BooleanValue ENABLE_KIT_START;
    private static final ForgeConfigSpec.BooleanValue EXPLOSION_DESTRUCTION;
    private static final ForgeConfigSpec.IntValue PLAGUE_ZONE_TYPE;
    private static final ForgeConfigSpec.DoubleValue LOOT_MULTIPLIER;
    private static final ForgeConfigSpec.BooleanValue LONG_DAYS;
    private static final ForgeConfigSpec.BooleanValue LONG_NIGHTS;
    private static final ForgeConfigSpec.BooleanValue IS_AIRDROP_ENABLED;
    private static final ForgeConfigSpec.BooleanValue CLIENT_HIGHER_BRIGHTNESS;
    private static final ForgeConfigSpec.BooleanValue ACHIEVEMENTS_SYSTEM;
    private static final ForgeConfigSpec.BooleanValue SKILLS_SYSTEM_CRAFTS;
    private static final ForgeConfigSpec.BooleanValue SKILLS_SYSTEM_PROGRESSION;
    private static final ForgeConfigSpec.BooleanValue DYNAMIC_EVENTS;
    private static final ForgeConfigSpec.BooleanValue ZOMBIE_DIFFICULTY_PROGRESSION;
    private static final ForgeConfigSpec.DoubleValue ZOMBIE_SPAWN_SCALE;
    private static final ForgeConfigSpec.BooleanValue NEGATIVE_LEVEL;
    private static final ForgeConfigSpec.BooleanValue INCREASED_BLOCK_HARDNESS;
    private static final ForgeConfigSpec.BooleanValue NEW_STACK_SIZES;
    private static final ForgeConfigSpec.IntValue CITY_BIOME_SPAWN_WEIGHTS;
    private static final ForgeConfigSpec.BooleanValue ACID_WORKS_IN_PRIVATES;
    private static final ForgeConfigSpec.BooleanValue DISABLED_WATER_INF_SOURCES;
    private static final ForgeConfigSpec.BooleanValue DISABLE_MILITARY_CITIES;
    private static final ForgeConfigSpec.BooleanValue DISABLE_INDUSTRIAL_CITIES;
    private static final ForgeConfigSpec.BooleanValue DISABLE_COMMON_CITIES;
    private static final ForgeConfigSpec.BooleanValue OPEN_ENDER_CHESTS_VIA_EYE;
    private static final ForgeConfigSpec.DoubleValue BAGS_FROM_ZOMBIES_CHANCE_MULTIPLIER;
    private static final ForgeConfigSpec.DoubleValue BLEEDING_CHANCE_MULTIPLIER;
    private static final ForgeConfigSpec.BooleanValue DIM2_DIM0_SYNC;
    private static final ForgeConfigSpec.DoubleValue HUNGER_EXHAUSTION_MULTIPLIER;
    private static final ForgeConfigSpec.DoubleValue THIRST_EXHAUSTION_MULTIPLIER;
    private static final ForgeConfigSpec.DoubleValue RAIN_AND_FOG_CHANCE_MULTIPLIER;
    private static final ForgeConfigSpec.IntValue LOOT_RESPAWN_LOOTCASE_TIME;
    private static final ForgeConfigSpec.DoubleValue ZOMBIE_CLEAR_EYE_MULTIPLIER;
    private static final ForgeConfigSpec.DoubleValue ZOMBIE_XRAY_EYE_MULTIPLIER;

    public static boolean night7 = true;
    public static boolean forceZombieTrackingUpdate = false;
    public static boolean forcePlayerTrackingUpdate = false;
    public static boolean enableKitStart = true;
    public static boolean explosionDestruction = true;
    public static int plagueZoneType = 2;
    public static float lootMultiplier = 1.0F;
    public static boolean longDays = true;
    public static boolean longNights = true;
    public static boolean isAirdropEnabled = true;
    public static boolean clientHigherBrightness = false;
    public static boolean achievementsSystem = true;
    public static boolean skillsSystemCrafts = true;
    public static boolean skillsSystemProgression = true;
    public static boolean dynamicEvents = true;
    public static boolean zombieDifficultyProgression = true;
    public static float zombieSpawnScale = 1.0F;
    public static boolean negativeLevel = true;
    public static boolean increasedBlockHardness = true;
    public static boolean newStackSizes = true;
    public static int cityBiomeSpawnWeights = 30;
    public static boolean acidWorksInPrivates = true;
    public static boolean disabledWaterInfSources = true;
    public static boolean disableMilitaryCities = false;
    public static boolean disableIndustrialCities = false;
    public static boolean disableCommonCities = false;
    public static boolean openEnderChestsViaEye = true;
    public static float bagsFromZombiesChanceMultiplier = 1.0F;
    public static float bleedingChanceMultiplier = 1.0F;
    public static boolean Dim2Dim0Sync = false;
    public static float hungerExhaustionMultiplier = 1.0F;
    public static float thirstExhaustionMultiplier = 1.0F;
    public static float rainAndFogChanceMultiplier = 1.0F;
    public static int lootRespawnLootcaseTime = 36000;
    public static float zombieClearEyeMultiplier = 1.0F;
    public static float zombieXRayEyeMultiplier = 1.0F;

    static {
        ForgeConfigSpec.Builder b = new ForgeConfigSpec.Builder();
        NIGHT7 = b.comment("7 Days To Die").define("night7", true);
        FORCE_ZOMBIE_TRACKING_UPDATE = b.comment("Zombie tracking update. Bugfix").define("forceZombieTrackingUpdate", false);
        FORCE_PLAYER_TRACKING_UPDATE = b.comment("Player tracking update. Bugfix").define("forcePlayerTrackingUpdate", false);
        ENABLE_KIT_START = b.comment("Kit start").define("enableKitStart", true);
        EXPLOSION_DESTRUCTION = b.comment("Explosion destruction").define("explosionDestruction", true);
        PLAGUE_ZONE_TYPE = b.comment("Type of Plague Zone generation[0 = FLAT, 1 = DEFAULT, 2 = ZPW, 3 = ZPF]").defineInRange("plagueZoneType", 2, 0, 3);
        LOOT_MULTIPLIER = b.comment("Loot-luckiness chance multiplier").defineInRange("lootMultiplier", 1.0D, 0.0D, 100.0D);
        LONG_DAYS = b.comment("Longer Days").define("longDays", true);
        LONG_NIGHTS = b.comment("Longer Nights").define("longNights", true);
        IS_AIRDROP_ENABLED = b.comment("Airdrops").define("isAirdropEnabled", true);
        CLIENT_HIGHER_BRIGHTNESS = b.comment("Increases the brightness of the players. ATTENTION! Setting can spoil the impression of the game. If the value is \"false\" on the server, the setting will not work on the client").define("clientHigherBrightness", false);
        ACHIEVEMENTS_SYSTEM = b.comment("Advancements").define("achievementsSystem", true);
        // 1.7.10 keys are swapped on purpose (kept as in ConfigZp.register).
        SKILLS_SYSTEM_CRAFTS = b.comment("Skills Crafts").define("skillsSystemProgression", true);
        SKILLS_SYSTEM_PROGRESSION = b.comment("Skills Progression").define("skillsSystemCrafts", true);
        DYNAMIC_EVENTS = b.comment("Dynamic Events").define("dynamicEvents", true);
        ZOMBIE_DIFFICULTY_PROGRESSION = b.comment("Zombie Progression").define("zombieDifficultyProgression", true);
        ZOMBIE_SPAWN_SCALE = b.comment("Zombie Spawn Scale").defineInRange("zombieSpawnScale", 1.0D, 0.0D, 100.0D);
        NEGATIVE_LEVEL = b.comment("Negative Level").define("negativeLevel", true);
        INCREASED_BLOCK_HARDNESS = b.comment("Increased Block Hardness").define("increasedBlockHardness", true);
        NEW_STACK_SIZES = b.comment("New Stack Sizes").define("newStackSizes", true);
        CITY_BIOME_SPAWN_WEIGHTS = b.comment("Chance to spawn city in ZPW").defineInRange("cityBiomeSpawnWeights", 30, 1, 300);
        ACID_WORKS_IN_PRIVATES = b.comment("Acid bottles disabled/enabled in private zones(WG)").define("acidWorksInPrivates", true);
        DISABLED_WATER_INF_SOURCES = b.comment("Disable infinite water sources").define("disabledWaterInfSources", true);
        DISABLE_MILITARY_CITIES = b.comment("Disable Military Cities").define("disableMilitaryCities", false);
        DISABLE_INDUSTRIAL_CITIES = b.comment("Disable Industrial Cities").define("disableIndustrialCities", false);
        DISABLE_COMMON_CITIES = b.comment("Disable Common Cities").define("disableCommonCities", false);
        OPEN_ENDER_CHESTS_VIA_EYE = b.comment("Open Ender Chests with ender-eye").define("openEnderChestsViaEye", true);
        BAGS_FROM_ZOMBIES_CHANCE_MULTIPLIER = b.comment("Bag drop from zombies chance multiplier").defineInRange("bagsFromZombiesChanceMultiplier", 1.0D, 0.0D, 100.0D);
        BLEEDING_CHANCE_MULTIPLIER = b.comment("Bleeding Chance Multiplier").defineInRange("bleedingChanceMultiplier", 1.0D, 0.0D, 100.0D);
        DIM2_DIM0_SYNC = b.comment("Enable, if you have issues with Dim-0 and Dim-2 time-sync.").define("Dim2Dim0Sync", false);
        HUNGER_EXHAUSTION_MULTIPLIER = b.comment("Hunger Exhaustion Multiplier").defineInRange("hungerExhaustionMultiplier", 1.0D, 0.0D, 100.0D);
        THIRST_EXHAUSTION_MULTIPLIER = b.comment("Thirst Exhaustion Multiplier").defineInRange("thirstExhaustionMultiplier", 1.0D, 0.0D, 100.0D);
        RAIN_AND_FOG_CHANCE_MULTIPLIER = b.comment("Rain And Fog Chance Multiplier").defineInRange("rainAndFogChanceMultiplier", 1.0D, 0.0D, 100.0D);
        LOOT_RESPAWN_LOOTCASE_TIME = b.comment("Loot Respawn Lootcase Time(ticks). (20 ticks = 1 sec)").defineInRange("lootRespawnLootcaseTime", 36000, 1, 3600000);
        ZOMBIE_CLEAR_EYE_MULTIPLIER = b.comment("Use it to edit zombie's regular seek distance").defineInRange("zombieClearEyeMultiplier", 1.0D, 0.0D, 100.0D);
        ZOMBIE_XRAY_EYE_MULTIPLIER = b.comment("Use it to edit zombie's x-ray(wall-through) seek distance").defineInRange("zombieXRayEyeMultiplier", 1.0D, 0.0D, 100.0D);
        SPEC = b.build();
    }

    private ZpConfig() {
    }

    @SubscribeEvent
    public static void onLoad(ModConfigEvent event) {
        if (event.getConfig().getSpec() == SPEC) {
            load();
        }
    }

    public static void load() {
        night7 = NIGHT7.get();
        forceZombieTrackingUpdate = FORCE_ZOMBIE_TRACKING_UPDATE.get();
        forcePlayerTrackingUpdate = FORCE_PLAYER_TRACKING_UPDATE.get();
        enableKitStart = ENABLE_KIT_START.get();
        explosionDestruction = EXPLOSION_DESTRUCTION.get();
        plagueZoneType = PLAGUE_ZONE_TYPE.get();
        lootMultiplier = LOOT_MULTIPLIER.get().floatValue();
        longDays = LONG_DAYS.get();
        longNights = LONG_NIGHTS.get();
        isAirdropEnabled = IS_AIRDROP_ENABLED.get();
        clientHigherBrightness = CLIENT_HIGHER_BRIGHTNESS.get();
        achievementsSystem = ACHIEVEMENTS_SYSTEM.get();
        skillsSystemCrafts = SKILLS_SYSTEM_CRAFTS.get();
        skillsSystemProgression = SKILLS_SYSTEM_PROGRESSION.get();
        dynamicEvents = DYNAMIC_EVENTS.get();
        zombieDifficultyProgression = ZOMBIE_DIFFICULTY_PROGRESSION.get();
        zombieSpawnScale = ZOMBIE_SPAWN_SCALE.get().floatValue();
        negativeLevel = NEGATIVE_LEVEL.get();
        increasedBlockHardness = INCREASED_BLOCK_HARDNESS.get();
        newStackSizes = NEW_STACK_SIZES.get();
        cityBiomeSpawnWeights = CITY_BIOME_SPAWN_WEIGHTS.get();
        acidWorksInPrivates = ACID_WORKS_IN_PRIVATES.get();
        disabledWaterInfSources = DISABLED_WATER_INF_SOURCES.get();
        disableMilitaryCities = DISABLE_MILITARY_CITIES.get();
        disableIndustrialCities = DISABLE_INDUSTRIAL_CITIES.get();
        disableCommonCities = DISABLE_COMMON_CITIES.get();
        openEnderChestsViaEye = OPEN_ENDER_CHESTS_VIA_EYE.get();
        bagsFromZombiesChanceMultiplier = BAGS_FROM_ZOMBIES_CHANCE_MULTIPLIER.get().floatValue();
        bleedingChanceMultiplier = BLEEDING_CHANCE_MULTIPLIER.get().floatValue();
        Dim2Dim0Sync = DIM2_DIM0_SYNC.get();
        hungerExhaustionMultiplier = HUNGER_EXHAUSTION_MULTIPLIER.get().floatValue();
        thirstExhaustionMultiplier = THIRST_EXHAUSTION_MULTIPLIER.get().floatValue();
        rainAndFogChanceMultiplier = RAIN_AND_FOG_CHANCE_MULTIPLIER.get().floatValue();
        lootRespawnLootcaseTime = LOOT_RESPAWN_LOOTCASE_TIME.get();
        zombieClearEyeMultiplier = ZOMBIE_CLEAR_EYE_MULTIPLIER.get().floatValue();
        zombieXRayEyeMultiplier = ZOMBIE_XRAY_EYE_MULTIPLIER.get().floatValue();
    }
}
