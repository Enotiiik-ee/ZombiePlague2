package ru.bouh.zombieplague2.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvent;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderGuiEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import ru.bouh.zombieplague2.ZombiePlague2Mod;
import ru.bouh.zombieplague2.gameplay.ZpRadiationEvents;
import ru.bouh.zombieplague2.registry.ZpSounds;

@Mod.EventBusSubscriber(modid = ZombiePlague2Mod.MODID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class ZpDosimeterHud {
    private ZpDosimeterHud() {
    }

    @SubscribeEvent
    public static void tick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        Minecraft client = Minecraft.getInstance();
        LocalPlayer player = client.player;
        if (client.isPaused() || player == null || !player.isAlive() || !ZpRadiationEvents.hasDosimeter(player)) return;
        int interval = ZpRadiationEvents.isLowExposure(player) ? 4 : ZpRadiationEvents.isHighExposure(player) ? 2 : 0;
        if (interval == 0 || player.tickCount % interval != 0) return;
        SoundEvent click = switch (player.getRandom().nextInt(3)) {
            case 0 -> ZpSounds.GEIGER1.get();
            case 1 -> ZpSounds.GEIGER2.get();
            default -> ZpSounds.GEIGER3.get();
        };
        player.playSound(click, 1.5F, 1.0F + player.getRandom().nextFloat() * (interval * 0.1F));
    }

    @SubscribeEvent
    public static void render(RenderGuiEvent.Post event) {
        Minecraft client = Minecraft.getInstance();
        LocalPlayer player = client.player;
        if (player == null || client.options.hideGui || player.isSpectator() || !ZpRadiationEvents.hasDosimeter(player)) return;
        boolean high = ZpRadiationEvents.isHighExposure(player);
        boolean low = !high && ZpRadiationEvents.isLowExposure(player);
        String level = high ? "misc.rad.rad2" : low ? "misc.rad.rad1" : "misc.rad.no";
        int color = high ? 14498619 : low ? 13605273 : 13684944;
        Component label = Component.translatable("misc.rad.info").append(" ").append(Component.translatable(level));
        event.getGuiGraphics().drawCenteredString(client.font, label, event.getWindow().getGuiScaledWidth() / 2, 12, color);
    }
}
