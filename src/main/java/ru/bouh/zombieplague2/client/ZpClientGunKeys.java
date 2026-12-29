package ru.bouh.zombieplague2.client;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import ru.bouh.zombieplague2.ZombiePlague2Mod;

/**
 * 1.7.10 ClientProxy key bindings for the guns: keyReload = key code 19 (R), keyUnReload = 21 (Y).
 * LWJGL2 codes map to GLFW: 19 -> KEY_R, 21 -> KEY_Y.
 */
@OnlyIn(Dist.CLIENT)
@Mod.EventBusSubscriber(modid = ZombiePlague2Mod.MODID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD)
public final class ZpClientGunKeys {
    public static final KeyMapping KEY_RELOAD =
            new KeyMapping("button.reload", InputConstants.KEY_R, "button.category.gunCategory");
    public static final KeyMapping KEY_UNRELOAD =
            new KeyMapping("button.unReload", InputConstants.KEY_Y, "button.category.gunCategory");
    public static final KeyMapping KEY_SWITCH =
            new KeyMapping("button.switch", InputConstants.KEY_V, "button.category.gunCategory");
    /** 1.7.10 ClientProxy.keySeeGun (key code 46 = C): module screen. */
    public static final KeyMapping KEY_SEE_GUN =
            new KeyMapping("button.seeGun", InputConstants.KEY_C, "button.category.gunCategory");
    /** 1.7.10 ClientProxy.keyPick (key code 33 = F, "ZPM"): pick up the item under the crosshair. */
    public static final KeyMapping KEY_PICK =
            new KeyMapping("button.pickUp", InputConstants.KEY_F, "ZPM");

    private ZpClientGunKeys() {
    }

    @SubscribeEvent
    public static void onRegisterKeys(RegisterKeyMappingsEvent event) {
        event.register(KEY_RELOAD);
        event.register(KEY_UNRELOAD);
        event.register(KEY_SWITCH);
        event.register(KEY_SEE_GUN);
        event.register(KEY_PICK);
    }
}
