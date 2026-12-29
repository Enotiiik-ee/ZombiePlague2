package ru.bouh.zombieplague2.gameplay;

import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;

/**
 * 1.7.10 WorldManager custom game rules (onWorldLoad defaults): changeChestsToLootCases false,
 * drawTracersForAll false, doWeaponUnbreakable false, disableBlockPlacement false, canWeaponJam
 * true, disableNightSkipping false, zombiesCanMine true, zombiesCanEatFood true,
 * zombiesCanPickItems true, zombiesSeekXRay true, achievementMessagesForAll true,
 * keepSkillsAfterDeath false. The rules are registered once at mod construction (init()) so every
 * world's GameRules contains them; the accessors read the per-world values.
 */
public final class ZpGameRules {
    public static final GameRules.Key<GameRules.BooleanValue> CHANGE_CHESTS_TO_LOOT_CASES =
            GameRules.register("changeChestsToLootCases", GameRules.Category.MISC, GameRules.BooleanValue.create(false));
    public static final GameRules.Key<GameRules.BooleanValue> DRAW_TRACERS_FOR_ALL =
            GameRules.register("drawTracersForAll", GameRules.Category.MISC, GameRules.BooleanValue.create(false));
    public static final GameRules.Key<GameRules.BooleanValue> DO_WEAPON_UNBREAKABLE =
            GameRules.register("doWeaponUnbreakable", GameRules.Category.MISC, GameRules.BooleanValue.create(false));
    public static final GameRules.Key<GameRules.BooleanValue> DISABLE_BLOCK_PLACEMENT =
            GameRules.register("disableBlockPlacement", GameRules.Category.MISC, GameRules.BooleanValue.create(false));
    public static final GameRules.Key<GameRules.BooleanValue> CAN_WEAPON_JAM =
            GameRules.register("canWeaponJam", GameRules.Category.MISC, GameRules.BooleanValue.create(true));
    public static final GameRules.Key<GameRules.BooleanValue> DISABLE_NIGHT_SKIPPING =
            GameRules.register("disableNightSkipping", GameRules.Category.MISC, GameRules.BooleanValue.create(false));
    public static final GameRules.Key<GameRules.BooleanValue> ZOMBIES_CAN_MINE =
            GameRules.register("zombiesCanMine", GameRules.Category.MOBS, GameRules.BooleanValue.create(true));
    public static final GameRules.Key<GameRules.BooleanValue> ZOMBIES_CAN_EAT_FOOD =
            GameRules.register("zombiesCanEatFood", GameRules.Category.MOBS, GameRules.BooleanValue.create(true));
    public static final GameRules.Key<GameRules.BooleanValue> ZOMBIES_CAN_PICK_ITEMS =
            GameRules.register("zombiesCanPickItems", GameRules.Category.MOBS, GameRules.BooleanValue.create(true));
    public static final GameRules.Key<GameRules.BooleanValue> ZOMBIES_SEEK_XRAY =
            GameRules.register("zombiesSeekXRay", GameRules.Category.MOBS, GameRules.BooleanValue.create(true));
    public static final GameRules.Key<GameRules.BooleanValue> ACHIEVEMENT_MESSAGES_FOR_ALL =
            GameRules.register("achievementMessagesForAll", GameRules.Category.CHAT, GameRules.BooleanValue.create(true));
    public static final GameRules.Key<GameRules.BooleanValue> KEEP_SKILLS_AFTER_DEATH =
            GameRules.register("keepSkillsAfterDeath", GameRules.Category.PLAYER, GameRules.BooleanValue.create(false));

    private ZpGameRules() {
    }

    /** Forces rule registration before any world builds its GameRules (called from the mod constructor). */
    public static void init() {
    }

    public static boolean canWeaponJam(Level level) {
        return level.getGameRules().getBoolean(CAN_WEAPON_JAM);
    }

    public static boolean doWeaponUnbreakable(Level level) {
        return level.getGameRules().getBoolean(DO_WEAPON_UNBREAKABLE);
    }

    public static boolean drawTracersForAll(Level level) {
        return level.getGameRules().getBoolean(DRAW_TRACERS_FOR_ALL);
    }

    public static boolean achievementMessagesForAll(Level level) {
        return level.getGameRules().getBoolean(ACHIEVEMENT_MESSAGES_FOR_ALL);
    }

    public static boolean disableBlockPlacement(Level level) {
        return level.getGameRules().getBoolean(DISABLE_BLOCK_PLACEMENT);
    }

    public static boolean disableNightSkipping(Level level) {
        return level.getGameRules().getBoolean(DISABLE_NIGHT_SKIPPING);
    }

    public static boolean keepSkillsAfterDeath(Level level) {
        return level.getGameRules().getBoolean(KEEP_SKILLS_AFTER_DEATH);
    }

    public static boolean zombiesCanMine(Level level) {
        return level.getGameRules().getBoolean(ZOMBIES_CAN_MINE);
    }

    public static boolean zombiesCanEatFood(Level level) {
        return level.getGameRules().getBoolean(ZOMBIES_CAN_EAT_FOOD);
    }

    public static boolean zombiesCanPickItems(Level level) {
        return level.getGameRules().getBoolean(ZOMBIES_CAN_PICK_ITEMS);
    }

    public static boolean zombiesSeekXRay(Level level) {
        return level.getGameRules().getBoolean(ZOMBIES_SEEK_XRAY);
    }

    public static boolean changeChestsToLootCases(Level level) {
        return level.getGameRules().getBoolean(CHANGE_CHESTS_TO_LOOT_CASES);
    }
}
