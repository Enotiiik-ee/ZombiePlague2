package ru.bouh.zombieplague2.misc;

import java.util.function.Function;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraftforge.common.util.ITeleporter;

/**
 * 1.7.10 ru.BouH_.misc.EmptyTeleport (used by ItemTransmitter): no portal search; the player is
 * placed at their bed/respawn position in the destination dimension when set, otherwise at the
 * destination world spawn.
 */
public class EmptyTeleporter implements ITeleporter {
    @Override
    public Entity placeEntity(Entity entity, ServerLevel currentWorld, ServerLevel destWorld, float yaw,
                              Function<Boolean, Entity> repositionEntity) {
        Entity placed = repositionEntity.apply(false);
        if (placed instanceof ServerPlayer player) {
            BlockPos target = null;
            BlockPos bed = player.getRespawnPosition();
            if (bed != null && player.getRespawnDimension() == destWorld.dimension()) {
                target = bed;
            }
            if (target == null) {
                target = destWorld.getSharedSpawnPos();
            }
            destWorld.getChunkAt(target);
            player.teleportTo(destWorld, target.getX() + 0.5D, target.getY(), target.getZ() + 0.5D, 0.0F, 0.0F);
        }
        return placed;
    }
}
