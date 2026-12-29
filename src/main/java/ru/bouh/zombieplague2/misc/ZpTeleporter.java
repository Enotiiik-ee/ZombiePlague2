package ru.bouh.zombieplague2.misc;

import java.util.function.Function;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.util.ITeleporter;
import ru.bouh.zombieplague2.registry.ZpBlocks;

/**
 * 1.7.10 ru.BouH_.misc.ZpTeleport: teleport into the Plague Zone (dim 2) and back.
 * Looks for the nearest portal_zp block within 128 blocks on x/z (scanning from the build height
 * down; a portal column is walked down to its bottom block) and places the entity there; when
 * no portal exists the entity stays at the destination world spawn (1.7.10
 * getRandomizedSpawnPoint). Directional speed rotation and the portal-position cache of the
 * 1.7.10 Teleporter are not reproduced.
 */
public class ZpTeleporter implements ITeleporter {
    private static final int RANGE = 128;

    @Override
    public Entity placeEntity(Entity entity, ServerLevel currentWorld, ServerLevel destWorld, float yaw,
                              Function<Boolean, Entity> repositionEntity) {
        Entity placed = repositionEntity.apply(false);
        if (placed instanceof ServerPlayer player) {
            BlockPos portal = findNearestPortal(destWorld, player.getX(), player.getY(), player.getZ());
            if (portal != null) {
                player.teleportTo(destWorld, portal.getX() + 0.5D, portal.getY() + 0.5D, portal.getZ() + 0.5D,
                        yaw, player.getXRot());
                player.setDeltaMovement(Vec3.ZERO);
            } else {
                BlockPos spawn = destWorld.getSharedSpawnPos();
                player.teleportTo(destWorld, spawn.getX() + 0.5D, spawn.getY(), spawn.getZ() + 0.5D, 0.0F, 0.0F);
            }
        }
        return placed;
    }

    private static BlockPos findNearestPortal(ServerLevel level, double x, double y, double z) {
        int bx = net.minecraft.util.Mth.floor(x);
        int bz = net.minecraft.util.Mth.floor(z);
        BlockPos best = null;
        double bestDist = -1.0D;
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        int minY = level.getMinBuildHeight();
        int maxY = level.getMaxBuildHeight() - 1;
        for (int lx = bx - RANGE; lx <= bx + RANGE; lx++) {
            double dx = lx + 0.5D - x;
            for (int lz = bz - RANGE; lz <= bz + RANGE; lz++) {
                double dz = lz + 0.5D - z;
                for (int ly = maxY; ly >= minY; ly--) {
                    pos.set(lx, ly, lz);
                    if (!level.getBlockState(pos).is(ZpBlocks.PORTAL_ZP.get())) {
                        continue;
                    }
                    while (ly > minY && level.getBlockState(pos.set(lx, ly - 1, lz)).is(ZpBlocks.PORTAL_ZP.get())) {
                        ly--;
                    }
                    double dy = ly + 0.5D - y;
                    double dist = dx * dx + dy * dy + dz * dz;
                    if (bestDist < 0.0D || dist < bestDist) {
                        bestDist = dist;
                        best = new BlockPos(lx, ly, lz);
                    }
                }
            }
        }
        return best;
    }
}
