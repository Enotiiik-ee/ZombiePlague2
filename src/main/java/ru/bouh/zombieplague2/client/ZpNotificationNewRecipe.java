package ru.bouh.zombieplague2.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import ru.bouh.zombieplague2.player.skills.Skill;

/** 1.7.10 ru.BouH_.notifications.NotificationNewRecipe: "new recipe learned" HUD notification. */
public class ZpNotificationNewRecipe implements ZpNotification {
    private final Skill skill;
    private final boolean many;

    public ZpNotificationNewRecipe(Skill skill, boolean many) {
        this.skill = skill;
        this.many = many;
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
        graphics.drawString(mc.font, Component.translatable(this.many ? "recipes.zp.new_s" : "recipes.zp.new"),
                34, 14, 8905983, false);
        graphics.blit(ZpNotificationHud.COMPONENT, 7, 5, 26, 202, 26, 26);
        Item logo = this.getLogo();
        if (logo != null) {
            graphics.renderItem(new ItemStack(logo), 12, 10);
        }
    }
}
