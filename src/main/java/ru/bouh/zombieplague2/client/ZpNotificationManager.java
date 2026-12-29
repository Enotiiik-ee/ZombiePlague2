package ru.bouh.zombieplague2.client;

import java.util.ArrayDeque;
import java.util.Deque;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import ru.bouh.zombieplague2.achievements.AchievementZp;
import ru.bouh.zombieplague2.options.ZpSettings;
import ru.bouh.zombieplague2.player.skills.Skill;

/**
 * 1.7.10 ru.BouH_.notifications.NotificationManager (client): chat line when notificationChat is on,
 * HUD queue when notificationHud is on.
 */
public final class ZpNotificationManager {
    public static final ZpNotificationManager instance = new ZpNotificationManager();
    private final Deque<ZpNotification> notificationDeque = new ArrayDeque<>();

    private ZpNotificationManager() {
    }

    public void setNotificationMessage(Player player, Component text) {
        if (ZpSettings.notificationChat) {
            player.displayClientMessage(text, false);
        }
    }

    public void triggerNotification(AchievementZp achievementZp) {
        this.triggerNotification(new ZpNotificationAchievement(achievementZp));
    }

    public void triggerNotification(Skill skill, int lvl) {
        this.triggerNotification(new ZpNotificationSkill(skill, lvl));
    }

    public void triggerNotification(Skill skill, boolean many) {
        this.triggerNotification(new ZpNotificationNewRecipe(skill, many));
    }

    public void triggerNotification(ZpNotification notification) {
        if (ZpSettings.notificationHud) {
            this.notificationDeque.add(notification);
        }
    }

    public ZpNotification popNotification() {
        return this.getNotificationDeque().pop();
    }

    public boolean canPop() {
        return !this.getNotificationDeque().isEmpty();
    }

    public Deque<ZpNotification> getNotificationDeque() {
        return this.notificationDeque;
    }
}
