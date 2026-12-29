package ru.bouh.zombieplague2.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderGuiEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import ru.bouh.zombieplague2.ZombiePlague2Mod;
import ru.bouh.zombieplague2.items.gun.base.AGunBase;
import ru.bouh.zombieplague2.items.gun.modules.ItemScope;
import ru.bouh.zombieplague2.items.gun.modules.base.EnumModule;
import ru.bouh.zombieplague2.items.gun.modules.base.ModuleInfo;

/**
 * 1.7.10 RenderManager/RenderUtils scope overlay: crosshair texture centered as a square,
 * followed by the scope mask (scopeOverlay.png) stretched to the screen height.
 */
@Mod.EventBusSubscriber(modid = ZombiePlague2Mod.MODID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class ZpScopeOverlay {
    private static final ResourceLocation SCOPE_OVERLAY =
            new ResourceLocation(ZombiePlague2Mod.MODID, "textures/gui/scopeoverlay.png");

    private ZpScopeOverlay() {
    }

    @SubscribeEvent
    public static void onRenderGui(RenderGuiEvent.Pre event) {
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer player = mc.player;
        if (player == null || mc.options.hideGui) {
            return;
        }
        ItemStack stack = player.getMainHandItem();
        if (stack.isEmpty() || !(stack.getItem() instanceof AGunBase gun) || !gun.isPlayerInOpticScope(stack)) {
            return;
        }
        ModuleInfo modScope = gun.getCurrentModule(stack, EnumModule.SCOPE);
        if (modScope == null || !(modScope.getMod() instanceof ItemScope scope) || scope.getFov() <= 0.0F) {
            return;
        }
        GuiGraphics gg = event.getGuiGraphics();
        int w = event.getWindow().getGuiScaledWidth();
        int h = event.getWindow().getGuiScaledHeight();
        int whCross = h * 2;
        int cx = w / 2 - whCross / 2;
        int cy = h / 2 - whCross / 2;
        gg.blit(scope.getScopeGuiLocation(), cx, cy, 0.0F, 0.0F, whCross, whCross, 2048, 2048);
        int overlayW = h * 4;
        gg.blit(SCOPE_OVERLAY, w / 2 - overlayW / 2, 0, 0.0F, 0.0F, overlayW, h, 2048, 512);
    }
}
