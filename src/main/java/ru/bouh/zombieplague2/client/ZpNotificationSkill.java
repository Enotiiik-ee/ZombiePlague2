package ru.bouh.zombieplague2.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import ru.bouh.zombieplague2.player.skills.Skill;
import ru.bouh.zombieplague2.player.skills.SkillManager;

/** 1.7.10 ru.BouH_.notifications.NotificationSkill: skill name, level counter and the level bar. */
public class ZpNotificationSkill implements ZpNotification {
    private final Skill skill;
    private final int level;

    public ZpNotificationSkill(Skill skill, int level) {
        this.skill = skill;
        this.level = level;
    }

    public Skill getSkill() {
        return this.skill;
    }

    @Override
    public Item getLogo() {
        return this.skill.getLogo();
    }

    @Override
    public void drawWindow(GuiGraphics graphics, int scaledWidth, int scaledHeight) {
        Minecraft mc = Minecraft.getInstance();
        int color = this.level == SkillManager.instance.max ? 11167223 : 11665305;
        graphics.drawString(mc.font, Component.translatable(this.skill.translationKey()), 34, 8, color, false);
        graphics.drawString(mc.font, this.level + "/" + SkillManager.instance.max, 36, 18, 16777215, false);
        float f1 = (float) this.level / SkillManager.instance.max;
        graphics.blit(ZpNotificationHud.COMPONENT, 36, 26, 0, 0, 100, 3);
        graphics.blit(ZpNotificationHud.COMPONENT, 36, 26, 0, 3, (int) (100.0F * f1), 3);
        graphics.blit(ZpNotificationHud.COMPONENT, 7, 5, 26, 202, 26, 26);
        Item logo = this.getLogo();
        if (logo != null) {
            graphics.renderItem(new ItemStack(logo), 12, 10);
        }
    }
}
