package ru.bouh.zombieplague2.player.skills;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import ru.bouh.zombieplague2.network.SkillMessages;
import ru.bouh.zombieplague2.player.PlayerMiscData;

/**
 * 1.7.10 ru.BouH_.skills.profiler.SkillProgressProfiler: the per-skill progress bar (0..1, or
 * negative down to -1 after the death penalty). In 1.7.10 the object was Java-serialised into the
 * player's "Miscellaneous" NBT; the port keeps one float per skill ("skill_prof_<id>") in the same
 * compound. Reaching 1.0 resets the bar, grants a skill point and 15 xp points, and the new value is
 * sent to the owner with PacketSkillProgressData.
 */
public final class SkillProgressProfiler {
    private final Player player;

    public SkillProgressProfiler(Player player) {
        this.player = player;
    }

    private CompoundTag tag() {
        return PlayerMiscData.getPlayerData(this.player).tag();
    }

    private static String key(Skill skill) {
        return "skill_prof_" + skill.id();
    }

    /** 1.7.10 getProgress: 0 for a skill with no stored progress yet. */
    public float getProgress(Skill skill) {
        return this.tag().getFloat(key(skill));
    }

    public void setProgress(Skill skill, Player entityPlayer, float points) {
        this.tag().putFloat(key(skill), Mth.clamp(points, -1.0F, 1.0F));
    }

    public void addProgress(Skill skill, Player entityPlayer, float points) {
        if (points <= 0.0F) {
            return;
        }
        if (SkillManager.instance.isMaxSkill(skill, entityPlayer)) {
            return;
        }
        int currLvl = SkillManager.instance.getSkillPoints(skill, entityPlayer);
        float f1 = 1.0F - currLvl * 0.025F;
        float progress = this.getProgress(skill) + points * f1;
        if (progress > 1.0F) {
            progress = 0.0F;
            SkillManager.instance.addSkillPoints(skill, entityPlayer, 1);
            entityPlayer.giveExperiencePoints(15);
        }
        this.tag().putFloat(key(skill), progress);
        if (!entityPlayer.level().isClientSide && entityPlayer instanceof ServerPlayer serverPlayer) {
            SkillMessages.sendProgress(serverPlayer, entityPlayer.getId(), skill.id(), progress);
        }
    }
}
