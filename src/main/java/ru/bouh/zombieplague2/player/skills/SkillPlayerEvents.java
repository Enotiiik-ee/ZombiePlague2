package ru.bouh.zombieplague2.player.skills;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import ru.bouh.zombieplague2.ZombiePlague2Mod;
import ru.bouh.zombieplague2.achievements.AchievementManager;
import ru.bouh.zombieplague2.achievements.AchievementZp;
import ru.bouh.zombieplague2.player.PlayerMiscData;

@Mod.EventBusSubscriber(modid = ZombiePlague2Mod.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class SkillPlayerEvents {
    private SkillPlayerEvents() {
    }

    /** 1.7.10 PlayerManager.createSkillBase + EntityManager -> sendAchievementData on login. */
    @SubscribeEvent
    public static void onLogin(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            AchievementManager.instance.createAchievementBase(player);
            SkillManager.instance.createSkillBase(player);
            SkillManager.instance.sendSkillData(player);
        }
    }

    @SubscribeEvent
    public static void onPlayerClone(PlayerEvent.Clone event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            Player original = event.getOriginal();
            CompoundTag originalData = original.getPersistentData();
            for (AchievementZp achievementZp : AchievementManager.instance.getAchievementZpList()) {
                if (originalData.contains(achievementZp.getNBT())) {
                    player.getPersistentData().putByte(achievementZp.getNBT(), originalData.getByte(achievementZp.getNBT()));
                }
            }
            // Like 1.7.10: retain integer points on every clone, regardless of keepInventory,
            // and reduce every progress bar by 0.3 (setProgress clamps to [-1, 1]).
            SkillPoints.copyPoints(originalData, player.getPersistentData());
            for (Skill skill : SkillManager.instance.getSkillZpList()) {
                float f1 = PlayerMiscData.getPlayerData(original).getSkillProgressProfiler().getProgress(skill);
                player.getPersistentData().putInt(skill.nbtKey(), originalData.getByte(skill.nbtKey()));
                PlayerMiscData.getPlayerData(player).getSkillProgressProfiler().setProgress(skill, player, f1 - 0.3F);
            }
        }
    }
}
