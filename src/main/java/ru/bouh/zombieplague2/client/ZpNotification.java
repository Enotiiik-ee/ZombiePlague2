package ru.bouh.zombieplague2.client;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.item.Item;

/** 1.7.10 ru.BouH_.notifications.INotification: a queued HUD notification window. */
public interface ZpNotification {
    Item getLogo();

    void drawWindow(GuiGraphics graphics, int scaledWidth, int scaledHeight);
}
