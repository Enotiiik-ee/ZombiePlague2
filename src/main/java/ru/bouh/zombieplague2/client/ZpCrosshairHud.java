package ru.bouh.zombieplague2.client;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.client.event.RenderGuiOverlayEvent;
import net.minecraftforge.client.gui.overlay.VanillaGuiOverlay;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.lwjgl.opengl.GL11;
import ru.bouh.zombieplague2.ZombiePlague2Mod;
import ru.bouh.zombieplague2.items.gun.base.AGunBase;
import ru.bouh.zombieplague2.items.gun.base.EnumFireModes;
import ru.bouh.zombieplague2.options.ZpSettings;

/**
 * 1.7.10 ru.BouH_.gameplay.client.CrosshairManager: replaces the vanilla crosshair in first
 * person with the dynamic mod crosshair (dot, length, distance, dynamic strength, RGB colour
 * and additive "crossEffect" blending). The inaccuracy offset comes from the held gun:
 * (isInScope ? getInaccuracyInAim() : getInaccuracy()) * dynamicStr + 1, LAUNCHER mode uses
 * dynamicStr + 1, multiplied by inaccuracyModifier(...); + max(recoilVertical, recoilHorizontal)
 * * dynamicStr while the "cdShoot" timer runs; 0 when canActivateCross(...) is false. The value
 * moves toward the target by 5 per frame and bends the four lines. The 1.7.10 camera strafe /
 * bobbing roll (updateStrafe) is not ported. Rendered through RenderGuiOverlayEvent.Pre for
 * VanillaGuiOverlay.CROSSHAIR.
 */
@OnlyIn(Dist.CLIENT)
@Mod.EventBusSubscriber(modid = ZombiePlague2Mod.MODID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class ZpCrosshairHud {
    private static float inaccuracy;
    private static float inaccuracyPrev;

    private ZpCrosshairHud() {
    }

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase == TickEvent.Phase.START) {
            inaccuracyPrev = inaccuracy;
        }
    }

    @SubscribeEvent
    public static void onRenderOverlay(RenderGuiOverlayEvent.Pre event) {
        if (!VanillaGuiOverlay.CROSSHAIR.id().equals(event.getOverlay().id())) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer player = mc.player;
        if (player == null) {
            return;
        }
        if (!mc.options.getCameraType().isFirstPerson()) {
            inaccuracy = 0.0F;
            inaccuracyPrev = 0.0F;
            return;
        }
        event.setCanceled(true);
        if (mc.options.hideGui) {
            return;
        }
        float target = 0.0F;
        ItemStack stack = player.getMainHandItem();
        if (!stack.isEmpty() && stack.hasTag() && stack.getItem() instanceof AGunBase gun) {
            boolean inScope = ZpGunRenderState.isInScope();
            double inaccuracyStatic = (inScope ? gun.getInaccuracyInAim() : gun.getInaccuracy())
                    * ZpSettings.dynamicStr + 1.0;
            if (gun.getCurrentFireMode(stack) == EnumFireModes.LAUNCHER) {
                inaccuracyStatic = ZpSettings.dynamicStr + 1.0;
            }
            target = (float) Math.max(inaccuracyStatic * gun.inaccuracyModifier(player, stack, inScope), 0.0);
            if (player.getPersistentData().getInt("cdShoot") > 0) {
                target += (float) (Math.max(gun.getRecoilVertical(), gun.getRecoilHorizontal()) * ZpSettings.dynamicStr);
            }
            if (!gun.canActivateCross(stack, player)) {
                target = 0.0F;
            }
        }
        if (inaccuracy < target) {
            inaccuracy = Math.min(inaccuracyPrev + 5.0F, target);
        } else if (inaccuracy > target) {
            inaccuracy = Math.max(inaccuracyPrev - 5.0F, target);
        }
        float inaccuracyConst = (float) (Math.min(inaccuracyPrev + (inaccuracy - inaccuracyPrev) * event.getPartialTick(), 125.0F)
                * ZpSettings.dynamicStr);

        int scaledWidth = event.getWindow().getGuiScaledWidth();
        int scaledHeight = event.getWindow().getGuiScaledHeight();
        int color = 0xFF000000
                | ((int) (ZpSettings.crossRed * 255.0F) << 16)
                | ((int) (ZpSettings.crossGreen * 255.0F) << 8)
                | (int) (ZpSettings.crossBlue * 255.0F);
        double l = ZpSettings.length;
        double d = ZpSettings.distance;
        double cx = scaledWidth / 2.0;
        double cy = scaledHeight / 2.0;
        if (ZpSettings.crossEffect) {
            RenderSystem.blendFuncSeparate(GL11.GL_SRC_ALPHA, GL11.GL_ONE, GL11.GL_ONE, GL11.GL_ZERO);
        }
        if (ZpSettings.dot) {
            drawCross(event, cx, cy, cx + 1.0, cy + 1.0, color);
        }
        drawCross(event, cx - l - d - inaccuracyConst, cy, cx - d - inaccuracyConst, cy + 1.0, color);
        drawCross(event, cx + 1.0 + d + inaccuracyConst, cy, cx + 1.0 + d + l + inaccuracyConst, cy + 1.0, color);
        drawCross(event, cx, cy - l - d - inaccuracyConst, cx + 1.0, cy - d - inaccuracyConst, color);
        drawCross(event, cx, cy + 1.0 + d + inaccuracyConst, cx + 1.0, cy + 1.0 + d + l + inaccuracyConst, color);
        if (ZpSettings.crossEffect) {
            RenderSystem.defaultBlendFunc();
        }
    }

    private static void drawCross(RenderGuiOverlayEvent.Pre event, double x, double y, double w, double h, int color) {
        int x1 = (int) Math.round(Math.min(x, w));
        int y1 = (int) Math.round(Math.min(y, h));
        int x2 = (int) Math.round(Math.max(x, w));
        int y2 = (int) Math.round(Math.max(y, h));
        if (x2 > x1 && y2 > y1) {
            event.getGuiGraphics().fill(x1, y1, x2, y2, color);
        }
    }
}
