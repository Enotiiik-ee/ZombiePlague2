package ru.bouh.zombieplague2.gameplay;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.event.entity.EntityEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.network.PacketDistributor;
import ru.bouh.zombieplague2.ZombiePlague2Mod;
import ru.bouh.zombieplague2.network.LyingMsg;
import ru.bouh.zombieplague2.network.ZpNetwork;
import ru.bouh.zombieplague2.player.PlayerMiscData;

/**
 * 1.7.10 LivingMovingEvents (server part): a lying player is 0.6 x 0.8 (the standing box is
 * 0.6 x 1.8), the crouching box 0.6 x 1.5 is vanilla. The lying flag is reset on login/logout so
 * a saved player never comes back prone, and late trackers receive the current state.
 */
@Mod.EventBusSubscriber(modid = ZombiePlague2Mod.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class ZpMoveEvents {
    private static final EntityDimensions LYING_SIZE = EntityDimensions.scalable(0.6F, 0.8F);

    private ZpMoveEvents() {
    }

    @SubscribeEvent
    public static void onEntitySize(EntityEvent.Size event) {
        if (event.getEntity() instanceof Player player && PlayerMiscData.getPlayerData(player).isLying()) {
            event.setNewSize(LYING_SIZE);
            event.setNewEyeHeight(0.68F);
        }
    }

    @SubscribeEvent
    public static void onStartTracking(PlayerEvent.StartTracking event) {
        if (event.getEntity() instanceof ServerPlayer target && event.getTarget() instanceof ServerPlayer tracker
                && target.level() instanceof ServerLevel && PlayerMiscData.getPlayerData(target).isLying()) {
            ZpNetwork.CHANNEL.send(PacketDistributor.PLAYER.with(() -> tracker),
                    new LyingMsg.S2C(target.getId(), true));
        }
    }

    @SubscribeEvent
    public static void onLoggedIn(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            PlayerMiscData.getPlayerData(player).setLying(false);
            player.refreshDimensions();
        }
    }

    @SubscribeEvent
    public static void onLoggedOut(PlayerEvent.PlayerLoggedOutEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            PlayerMiscData.getPlayerData(player).setLying(false);
        }
    }
}
