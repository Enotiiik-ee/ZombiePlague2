package ru.bouh.zombieplague2.achievements;

import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import ru.bouh.zombieplague2.ZombiePlague2Mod;

/** Initialises the achievement flags (createAchievementBase) when a player joins the world. */
@Mod.EventBusSubscriber(modid = ZombiePlague2Mod.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class AchievementEvents {
    private AchievementEvents() {
    }

    @SubscribeEvent
    public static void onLogin(PlayerEvent.PlayerLoggedInEvent event) {
        AchievementManager.instance.createAchievementBase(event.getEntity());
    }
}
