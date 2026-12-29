package ru.bouh.zombieplague2.client;

import java.util.LinkedHashSet;
import java.util.Set;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import ru.bouh.zombieplague2.items.gun.base.AGunBase;
import ru.bouh.zombieplague2.items.gun.modules.base.EnumModule;
import ru.bouh.zombieplague2.items.gun.modules.base.ItemModule;
import ru.bouh.zombieplague2.items.gun.modules.base.ModuleInfo;
import ru.bouh.zombieplague2.network.ModuleMessages;
import ru.bouh.zombieplague2.network.ZpNetwork;
import ru.bouh.zombieplague2.utils.SoundUtils;

/**
 * 1.7.10 ru.BouH_.items.gun.render.modules.gui.GuiModules + Selection/SelectorMouse in a compact
 * form: opened with the "Modules" key (C, button.seeGun) while holding a gun. For each module
 * slot (SCOPE / BARREL / UNDERBARREL) it shows the installed module with an X button that sends
 * PacketClearModule and calls AGunBase.clearModifier, and one button per distinct compatible
 * module item the player carries: clicking sends PacketSetModule and locally calls
 * AGunBase.setModifier (the server consumes one item from the inventory). The 1.7.10 3D gun
 * display with slot overlays is replaced by this plain list.
 */
@OnlyIn(Dist.CLIENT)
public class ZpModulesScreen extends Screen {
    private static final int ROW = 76;

    public ZpModulesScreen() {
        super(Component.translatable("button.seeGun"));
    }

    @Override
    protected void init() {
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer player = mc.player;
        int cx = this.width / 2;
        Button done = Button.builder(Component.translatable("gui.done"), b -> this.onClose())
                .bounds(cx - 50, this.height - 28, 100, 20).build();
        this.addRenderableWidget(done);
        if (player == null || !(player.getMainHandItem().getItem() instanceof AGunBase gun)) {
            return;
        }
        ItemStack gunStack = player.getMainHandItem();
        int y = 36;
        for (EnumModule module : EnumModule.values()) {
            ModuleInfo info = gun.getCurrentModule(gunStack, module);
            if (info != null) {
                this.addRenderableWidget(Button.builder(Component.literal("X"), b -> {
                    ZpNetwork.CHANNEL.sendToServer(new ModuleMessages.ClearModule(module));
                    gun.clearModifier(player, gunStack, module);
                    SoundUtils.playMonoSound("zombieplague2:select");
                    this.rebuildWidgets();
                }).bounds(cx + 96, y, 20, 20).build());
            }
            int bx = cx - 116;
            int by = y + 24;
            Set<Integer> seen = new LinkedHashSet<>();
            for (ItemStack inv : player.getInventory().items) {
                if (inv.getItem() instanceof ItemModule itemModule && itemModule.getEnumModule() == module
                        && seen.add(itemModule.getId())) {
                    int modId = itemModule.getId();
                    this.addRenderableWidget(Button.builder(new ItemStack(itemModule).getHoverName(), b -> {
                        ZpNetwork.CHANNEL.sendToServer(new ModuleMessages.SetModule(modId));
                        gun.setModifier(gunStack, modId);
                        SoundUtils.playMonoSound("zombieplague2:select");
                        this.rebuildWidgets();
                    }).bounds(bx, by, 112, 20).build());
                    bx += 116;
                    if (bx > cx + 60) {
                        bx = cx - 116;
                        by += 22;
                    }
                }
            }
            y += ROW;
        }
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTicks) {
        this.renderBackground(graphics);
        super.render(graphics, mouseX, mouseY, partialTicks);
        int cx = this.width / 2;
        graphics.drawCenteredString(this.font, this.getTitle(), cx, 14, 0xFFFFFF);
        LocalPlayer player = Minecraft.getInstance().player;
        if (player == null || !(player.getMainHandItem().getItem() instanceof AGunBase gun)) {
            return;
        }
        ItemStack gunStack = player.getMainHandItem();
        int y = 36;
        for (EnumModule module : EnumModule.values()) {
            ModuleInfo info = gun.getCurrentModule(gunStack, module);
            Component value = info != null ? new ItemStack(info.getMod()).getHoverName()
                    : Component.translatable("gui.none");
            graphics.drawString(this.font, Component.empty().append(module.getTranslation()).append(" ").append(value),
                    cx - 116, y + 4, info != null ? 0xFFFFFF : 0xAAAAAA, false);
            y += ROW;
        }
    }
}
