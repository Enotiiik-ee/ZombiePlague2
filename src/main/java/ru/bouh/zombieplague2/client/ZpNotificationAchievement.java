package ru.bouh.zombieplague2.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import ru.bouh.zombieplague2.achievements.AchievementZp;

/** 1.7.10 ru.BouH_.notifications.NotificationAchievement. */
public class ZpNotificationAchievement implements ZpNotification {
    private final AchievementZp achievement;

    public ZpNotificationAchievement(AchievementZp achievement) {
        this.achievement = achievement;
    }

    public AchievementZp getAchievement() {
        return this.achievement;
    }

    @Override
    public Item getLogo() {
        return this.achievement.getLogo();
    }

    @Override
    public void drawWindow(GuiGraphics graphics, int scaledWidth, int scaledHeight) {
        Minecraft mc = Minecraft.getInstance();
        graphics.drawString(mc.font, Component.translatable("achievement.zp.completed"), 34, 8, 11665305, false);
        graphics.drawString(mc.font, Component.translatable(this.achievement.getUnlocalizedName()), 34, 20,
                this.achievement.getLvlEnum().getColorCode(), false);
        graphics.blit(ZpNotificationHud.COMPONENT, 7, 5, 26, 202, 26, 26);
        Item logo = this.getLogo();
        if (logo != null) {
            graphics.renderItem(new ItemStack(logo), 12, 10);
        }
    }
}
