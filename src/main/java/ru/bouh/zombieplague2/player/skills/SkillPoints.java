package ru.bouh.zombieplague2.player.skills;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;

/** Server-owned integer skill points saved in Forge player data. */
public final class SkillPoints {
    public static final int MIN_POINTS = 0;
    public static final int MAX_POINTS = 10;

    private SkillPoints() {
    }

    public static int getPoints(ServerPlayer player, Skill skill, boolean progressionEnabled) {
        return getPoints(player.getPersistentData(), skill, player.isCreative(), progressionEnabled);
    }

    /** Same read for any side (1.7.10 SkillManager.getSkillPoints reads entityData on client too). */
    public static int getPoints(Player player, Skill skill, boolean progressionEnabled) {
        return getPoints(player.getPersistentData(), skill, player.isCreative(), progressionEnabled);
    }

    /** Adds a signed delta and returns the resulting effective point total. */
    public static int addPoints(ServerPlayer player, Skill skill, int delta, boolean progressionEnabled) {
        return addPoints(player.getPersistentData(), skill, delta, player.isCreative(), progressionEnabled);
    }

    static int getPoints(CompoundTag data, Skill skill, boolean creative, boolean progressionEnabled) {
        return creative || !progressionEnabled ? MAX_POINTS : clamp(data.getInt(skill.nbtKey()));
    }

    static int addPoints(CompoundTag data, Skill skill, int delta, boolean creative, boolean progressionEnabled) {
        if (creative || !progressionEnabled) {
            return MAX_POINTS;
        }
        int current = getPoints(data, skill, false, true);
        int next = clamp((long) current + delta);
        if (next != current) {
            data.putInt(skill.nbtKey(), next);
        }
        return next;
    }

    static void copyPoints(CompoundTag original, CompoundTag clone) {
        for (Skill skill : Skill.values()) {
            String key = skill.nbtKey();
            clone.putInt(key, clamp(original.getInt(key)));
        }
    }

    private static int clamp(long points) {
        return (int) Math.max(MIN_POINTS, Math.min(MAX_POINTS, points));
    }
}
