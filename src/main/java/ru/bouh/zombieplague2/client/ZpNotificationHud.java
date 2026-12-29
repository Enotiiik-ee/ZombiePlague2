package ru.bouh.zombieplague2.client;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderGuiEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import ru.bouh.zombieplague2.ZombiePlague2Mod;

/**
 * 1.7.10 ru.BouH_.gameplay.client.NotificationHud: slides the queued notification down from the
 * top-left corner, holds it for 100 ticks, then slides it back up.
 */
@Mod.EventBusSubscriber(modid = ZombiePlague2Mod.MODID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class ZpNotificationHud {
    public static final ResourceLocation COMPONENT = new ResourceLocation("zombieplague2", "textures/gui/gui_special.png");
    private static ZpNotification notification;
    private static int notificationTicks;
    private static int prevY;
    private static int currentY;

    private ZpNotificationHud() {
    }

    @SubscribeEvent
    public static void onTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.START) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        if (mc.player != null) {
            if (!mc.isPaused()) {
                prevY = currentY;
                if (notificationTicks > 0) {
                    if (currentY > 0) {
                        currentY -= 2;
                    }
                    notificationTicks--;
                } else if (currentY < 32) {
                    currentY += 2;
                } else if (ZpNotificationManager.instance.canPop()) {
                    notificationTicks = 100;
                    notification = ZpNotificationManager.instance.popNotification();
                } else {
                    notification = null;
                }
            }
        } else {
            currentY = -32;
            notification = null;
            ZpNotificationManager.instance.getNotificationDeque().clear();
        }
    }

    @SubscribeEvent
    public static void onRender(RenderGuiEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        if (notification == null || mc.options.hideGui || mc.player == null) {
            return;
        }
        GuiGraphics graphics = event.getGuiGraphics();
        PoseStack pose = graphics.pose();
        pose.pushPose();
        float partialTicks = event.getPartialTick();
        pose.translate(0.0D, -(prevY + (currentY - prevY) * partialTicks), 0.0D);
        graphics.blit(COMPONENT, 2, 2, 96, 202, 160, 32);
        notification.drawWindow(graphics, event.getWindow().getGuiScaledWidth(), event.getWindow().getGuiScaledHeight());
        pose.popPose();
    }
}
