package ru.bouh.zombieplague2.gameplay;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import ru.bouh.zombieplague2.ZombiePlague2Mod;
import ru.bouh.zombieplague2.misc.ZpTeleporter;
import ru.bouh.zombieplague2.network.ParticleMessages;
import ru.bouh.zombieplague2.registry.ZpBlocks;

/**
 * 1.7.10 EntityManager portal handling: a player touching portal_zp (portalZp fluid) who was not
 * already in a portal gets teleported: overworld -> dim 2 (Plague Zone), any other dimension ->
 * overworld, with a white ParticleCloud sent around the player before and after the transfer.
 * The persistent "wasInPortal" flag prevents an immediate bounce back while still standing in
 * the portal block after arrival.
 */
@Mod.EventBusSubscriber(modid = ZombiePlague2Mod.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class ZpPortalEvents {
    private ZpPortalEvents() {
    }

    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }
        Player player = event.player;
        if (player.level().isClientSide || !(player instanceof ServerPlayer serverPlayer)) {
            return;
        }
        CompoundTag data = serverPlayer.getPersistentData();
        if (!isInPortalBlock(serverPlayer)) {
            data.putBoolean("wasInPortal", false);
            return;
        }
        if (data.getBoolean("wasInPortal")) {
            return;
        }
        ServerLevel dest;
        if (serverPlayer.level().dimension() == Level.OVERWORLD) {
            dest = serverPlayer.server.getLevel(ZpWorldManager.DIM2);
        } else {
            dest = serverPlayer.server.overworld();
        }
        if (dest == null) {
            return;
        }
        sendPortalCloud(serverPlayer);
        serverPlayer.changeDimension(dest, new ZpTeleporter());
        sendPortalCloud(serverPlayer);
        data.putBoolean("wasInPortal", true);
    }

    private static void sendPortalCloud(ServerPlayer player) {
        ParticleMessages.sendCloud(player.level(), player.getX(), player.getY() + 0.25D, player.getZ(),
                0.0D, 0.1D, 0.0D, 0.85F, 0.85F, 1.0F, 0.5F, 18);
    }

    /** 1.7.10 EntityUtils.isInBlock(player, portalZp): any portal_zp block overlapping the AABB. */
    private static boolean isInPortalBlock(Player player) {
        AABB box = player.getBoundingBox();
        BlockPos min = BlockPos.containing(box.minX, box.minY, box.minZ);
        BlockPos max = new BlockPos(Mth.floor(box.maxX + 0.999D) - 1,
                Mth.floor(box.maxY + 0.999D) - 1, Mth.floor(box.maxZ + 0.999D) - 1);
        for (BlockPos pos : BlockPos.betweenClosed(min, max)) {
            if (player.level().getBlockState(pos).is(ZpBlocks.PORTAL_ZP.get())) {
                return true;
            }
        }
        return false;
    }
}
