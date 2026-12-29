package ru.bouh.zombieplague2.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraftforge.event.TickEvent;
import ru.bouh.zombieplague2.registry.ZpSounds;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ViewportEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import ru.bouh.zombieplague2.ZombiePlague2Mod;
import ru.bouh.zombieplague2.registry.ZpItems;

/** Legacy night-vision fog tint. Lightmap changes are separate from the tint. */
@Mod.EventBusSubscriber(modid = ZombiePlague2Mod.MODID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class ZpNightVisionView {
    private static LocalPlayer lastPlayer;
    private static int soundTicks;

    @SubscribeEvent
    public static void tickSound(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        Minecraft client = Minecraft.getInstance();
        LocalPlayer player = client.player;
        if (player != lastPlayer) {
            lastPlayer = player;
            soundTicks = 0;
        }
        if (player == null || !player.getItemBySlot(EquipmentSlot.HEAD).is(ZpItems.PNV.get())) {
            soundTicks = 0;
            return;
        }
        if (client.isPaused()) return;
        if (++soundTicks == 5) {
            client.getSoundManager().play(SimpleSoundInstance.forUI(ZpSounds.PNV.get(), 1.0F));
        }
        if (soundTicks > 25) soundTicks = 4;
    }
    private ZpNightVisionView() {
    }

    @SubscribeEvent
    public static void tintFog(ViewportEvent.ComputeFogColor event) {
        Minecraft client = Minecraft.getInstance();
        if (client.player == null || event.getCamera().getEntity() != client.player
                || !client.options.getCameraType().isFirstPerson()
                || !client.player.getItemBySlot(EquipmentSlot.HEAD).is(ZpItems.PNV.get())) {
            return;
        }
        event.setRed(0.0F);
        event.setGreen(1.0F);
        event.setBlue(0.6F);
    }
}
