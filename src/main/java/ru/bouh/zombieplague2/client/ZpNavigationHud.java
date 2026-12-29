package ru.bouh.zombieplague2.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderGuiEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import ru.bouh.zombieplague2.ZombiePlague2Mod;
import ru.bouh.zombieplague2.registry.ZpItems;

/** Heading of the held compass/GPS and block coordinates of the held GPS. */
@Mod.EventBusSubscriber(modid = ZombiePlague2Mod.MODID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class ZpNavigationHud {
    private static final net.minecraft.resources.ResourceLocation BINOCULAR_OVERLAY = new net.minecraft.resources.ResourceLocation(ZombiePlague2Mod.MODID, "textures/gui/binoculars.png");
    private static int scope;
    private static int scopePrev;
    private static net.minecraft.client.player.LocalPlayer scopePlayer;

    /** Interpolated scope animation progress 0..25 for the first-person item render (1.7.10 scopeConst). */
    public static float getScopeInterp(float partial) {
        return scopePrev + (scope - scopePrev) * partial;
    }

    /** True while the binocular mask is fully zoomed in (1.7.10 BinocularsItemRender.isInScope). */
    public static boolean isScopedNow() {
        Minecraft client = Minecraft.getInstance();
        return scope >= 25 && client.player != null && client.screen == null
                && client.options.getCameraType().isFirstPerson() && !client.player.isSprinting()
                && client.player.getMainHandItem().is(ZpItems.BINOCULARS.get());
    }

    @SubscribeEvent
    public static void updateScope(net.minecraftforge.event.TickEvent.ClientTickEvent event) {
        if (event.phase != net.minecraftforge.event.TickEvent.Phase.END) return;
        Minecraft client = Minecraft.getInstance();
        if (scopePlayer != client.player) {
            scopePlayer = client.player;
            scope = 0;
            scopePrev = 0;
        }
        scopePrev = scope;
        if (client.player == null || !client.player.getMainHandItem().is(ZpItems.BINOCULARS.get())) {
            scope = 0;
            return;
        }
        boolean active = client.screen == null && client.options.getCameraType().isFirstPerson()
                && !client.player.isSprinting() && !client.player.isSpectator() && client.options.keyUse.isDown();
        scope = active ? Math.min(25, scope + 4) : Math.max(0, scope - 8);
    }

    private static boolean isScoped(Minecraft client) {
        return scope >= 25 && client.player != null && client.screen == null
                && client.options.getCameraType().isFirstPerson() && !client.player.isSprinting()
                && client.player.getMainHandItem().is(ZpItems.BINOCULARS.get());
    }

    @SubscribeEvent
    public static void zoom(net.minecraftforge.client.event.ComputeFovModifierEvent event) {
        Minecraft client = Minecraft.getInstance();
        if (event.getPlayer() == client.player && isScoped(client)) {
            event.setNewFovModifier(Math.max(0.05F, event.getNewFovModifier() - 0.8F));
        }
    }

    @SubscribeEvent
    public static void hideOverlays(net.minecraftforge.client.event.RenderGuiOverlayEvent.Pre event) {
        if (isScoped(Minecraft.getInstance())) event.setCanceled(true);
    }
    private static final String[] HEADINGS = {
        "[ +x ]( +Z )[ -x ]", "[ +z ]( -X )[ -z ]", "[ -x ]( -Z )[ +x ]", "[ -z ]( +X )[ +z ]"
    };

    private ZpNavigationHud() {
    }

    @SubscribeEvent
    public static void render(RenderGuiEvent.Post event) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player == null || minecraft.options.hideGui || minecraft.player.isSpectator()) return;
        if (isScoped(minecraft)) {
            int width = event.getWindow().getGuiScaledWidth();
            int height = event.getWindow().getGuiScaledHeight();
            com.mojang.blaze3d.systems.RenderSystem.enableBlend();
            event.getGuiGraphics().blit(BINOCULAR_OVERLAY, 0, 0, width, height, 0.0F, 0.0F, 256, 256, 256, 256);
            com.mojang.blaze3d.systems.RenderSystem.disableBlend();
            return;
        }
        ItemStack held = minecraft.player.getMainHandItem();
        boolean gps = held.is(ZpItems.GPS.get());
        if (!gps && !held.is(Items.COMPASS)) return;

        GuiGraphics graphics = event.getGuiGraphics();
        int center = event.getWindow().getGuiScaledWidth() / 2;
        int heading = Mth.floor(minecraft.player.getYRot() / 90.0F + 0.5F) & 3;
        if (gps) {
            String pos = "[" + Mth.floor(minecraft.player.getX()) + " | " + Mth.floor(minecraft.player.getZ()) + "]";
            graphics.drawCenteredString(minecraft.font, pos, center, 6, 0xFFFFFF);
        }
        graphics.drawCenteredString(minecraft.font, HEADINGS[heading], center, 16, 0x00FF00);
    }
}
