package ru.bouh.zombieplague2.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.client.event.RenderGuiEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import ru.bouh.zombieplague2.ZombiePlague2Mod;
import ru.bouh.zombieplague2.options.ZpSettings;

/**
 * 1.7.10 RenderManager CROSSHAIRS overlay: when the pick-up-on-F option is on, an item under
 * the crosshair is selected (ItemChecker.selectedItem) and the screen shows the [F] key,
 * the "misc.pickUp" label, the item name and the item icon.
 * Shown only while fancyDrop is disabled (same condition as the reference).
 */
@OnlyIn(Dist.CLIENT)
@Mod.EventBusSubscriber(modid = ZombiePlague2Mod.MODID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class ZpPickUpHud {
    private ZpPickUpHud() {
    }

    @SubscribeEvent
    public static void render(RenderGuiEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer player = mc.player;
        if (player == null || mc.options.hideGui) {
            return;
        }
        if (ZpSettings.fancyDrop) {
            return;
        }
        ItemEntity entityItem = ZpItemPicker.selectedItem;
        if (entityItem == null) {
            return;
        }
        ItemStack itemStack = entityItem.getItem();
        if (itemStack.isEmpty()) {
            return;
        }
        GuiGraphics gg = event.getGuiGraphics();
        int width = event.getWindow().getGuiScaledWidth();
        int height = event.getWindow().getGuiScaledHeight();
        String pickUpFText = "[" + ZpClientGunKeys.KEY_PICK.getTranslatedKeyMessage().getString() + "]";
        String pickUpText = Component.translatable("misc.pickUp").getString();
        String itemName = itemStack.getHoverName().getString();
        gg.drawCenteredString(mc.font, pickUpFText, width / 2, height / 2 + 15, 16777215);
        gg.drawCenteredString(mc.font, pickUpText, width / 2, height / 2 + 25, 16777215);
        gg.drawCenteredString(mc.font, itemName, width / 2, height / 2 + 35, 9498256);
        gg.renderItem(itemStack, width / 2 - 24, height / 2 + 30);
    }
}
