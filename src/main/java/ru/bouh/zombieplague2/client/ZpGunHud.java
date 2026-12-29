package ru.bouh.zombieplague2.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderGuiEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import ru.bouh.zombieplague2.ZombiePlague2Mod;
import ru.bouh.zombieplague2.items.gun.base.AGunBase;
import ru.bouh.zombieplague2.items.gun.base.EnumFireModes;
import ru.bouh.zombieplague2.items.gun.modules.base.ALauncherModuleBase;
import ru.bouh.zombieplague2.items.gun.modules.base.EnumModule;
import ru.bouh.zombieplague2.items.gun.modules.base.ModuleInfo;

/**
 * Port of the 1.7.10 GunItemRender.onOverlayRender HUD part: ammo / reserve ammo, underbarrel
 * launcher ammo, firing mode and jam/reload state colours. Renders in the top-right corner while
 * a gun is held (RenderGuiEvent.Post, 1.20.1 equivalent of RenderGameOverlayEvent.Pre).
 */
@Mod.EventBusSubscriber(modid = ZombiePlague2Mod.MODID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class ZpGunHud {
    private ZpGunHud() {
    }

    @SubscribeEvent
    public static void render(RenderGuiEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer player = mc.player;
        if (player == null || mc.options.hideGui || player.isSpectator()) {
            return;
        }
        ItemStack stack = player.getMainHandItem();
        if (stack.isEmpty() || !(stack.getItem() instanceof AGunBase gun)) {
            return;
        }
        GuiGraphics gg = event.getGuiGraphics();
        int width = event.getWindow().getGuiScaledWidth();
        EnumFireModes mode = gun.getCurrentFireMode(stack);
        if (mode == null) {
            mode = gun.getStandardFireMode();
        }
        int ammo = AGunBase.getGunTag(stack).getInt("ammo");
        int reserve = reserveAmmo(player, gun.getAmmo());
        String ammoText = ammo + " / " + reserve;
        int color = mode != EnumFireModes.SAFE && player.getPersistentData().getInt("cdShoot") == 0 ? 16777215 : 12632256;
        if (AGunBase.getGunTag(stack).getBoolean("isJammed")) {
            color = 16711680;
            ammoText = Component.translatable("weapon.jam").getString() + " / " + reserve;
        }
        if (gun.isInReloadingAnim(player)) {
            color = gun.isInUnReloading(player) ? 16744272 : 65280;
        }
        int y = 16;
        gg.drawString(mc.font, ammoText, width - mc.font.width(ammoText) - 25, y, color, true);
        ModuleInfo underBarrel = gun.getCurrentModule(stack, EnumModule.UNDERBARREL);
        if (underBarrel != null && underBarrel.getMod() instanceof ALauncherModuleBase launcher) {
            y += 10;
            int metaAmmo = AGunBase.getGunTag(stack).getInt("metaAmmo");
            String metaText = metaAmmo + " / " + reserveAmmo(player, launcher.getAmmo());
            gg.drawString(mc.font, metaText, width - mc.font.width(metaText) - 25, y, color, true);
        }
        y += 10;
        String fireModeText = "[" + ZpClientGunKeys.KEY_SWITCH.getTranslatedKeyMessage().getString() + "] "
                + mode.getTranslation().getString();
        gg.drawString(mc.font, fireModeText, width - mc.font.width(fireModeText) - 25, y, color, true);
    }

    private static int reserveAmmo(LocalPlayer player, Item item) {
        int total = 0;
        for (ItemStack stack : player.getInventory().items) {
            if (!stack.isEmpty() && stack.getItem() == item) {
                total += stack.getCount();
            }
        }
        return total;
    }
}
