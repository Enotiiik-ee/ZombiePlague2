package ru.bouh.zombieplague2.items.gun.tracer;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.monster.EnderMan;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import ru.bouh.zombieplague2.player.PlayerMiscData;
import ru.bouh.zombieplague2.utils.PluginUtils;

/**
 * 1.7.10 ru.BouH_.items.gun.tracer.Tracer: hitscan ray for firearms.
 * Ported: look vector with spread, custom world trace (1.7.10 newTrace: breaks soft blocks,
 * ignores leaves/plants/liquids, 512 block steps), entity scan with ping-compensated hitboxes
 * (PlayerMiscData AABBHistory) and the closest-hit selection.
 * Simplifications recorded against 1.7.10 block materials: ToBrake/ToIgnore are expressed with
 * 1.20.1 block tags (ICE, SNOW, IMPERMEABLE, CACTUS, pumpkin/melon/TNT, plant/wool; LEAVES/liquids).
 * 1.7.10's special "random hit on that ignored block" branch (Blocks.field_150411_aY) is dropped.
 * The server ping sound packet (PacketSound(2)) and client tracer rendering are deferred to the
 * network/client subbatches; AZombieBase AABB history arrives with stage F.
 */
public class Tracer {
    private static final RandomSource RAND = RandomSource.create();
    private static int materialsAreBroken;

    public static TracerHit trace(Level w, Vec3 fromVec, float yaw, float pitch, float spread, float maxLength, Player player) {
        return trace(w, fromVec, yaw, pitch, spread, maxLength, player, -1);
    }

    public static TracerHit trace(Level w, Vec3 fromVec, float yaw, float pitch, float spread, float maxLength, Player player, int ping) {
        Vec3 lookVec = createLookVec(yaw, pitch, Math.max(spread, 0.0F), maxLength);
        Vec3 toVec = fromVec.add(lookVec);
        return trace(w, fromVec, toVec, player, ping);
    }

    public static TracerHit trace(Level w, Vec3 fromVec, Vec3 toVec, Player player, int ping) {
        Vec3 fromVecCopy = new Vec3(fromVec.x, fromVec.y, fromVec.z);
        Vec3 toVecCopy = new Vec3(toVec.x, toVec.y, toVec.z);
        TracerHit collidingBlock = newTrace(player, w, fromVecCopy, toVecCopy, false, true, true);
        if (collidingBlock == null) {
            collidingBlock = new TracerHit((int) toVec.x, (int) toVec.y, (int) toVec.z, -1, toVec);
        }
        Vec3 newToVec = collidingBlock.hitVec;
        Map<Entity, Vec3> collidingEntities = traceEntitiesSimple(w, fromVec, newToVec, player, ping);
        materialsAreBroken = 0;
        return !collidingEntities.isEmpty() ? getClosestEntity(collidingEntities, fromVec, toVec, collidingBlock) : collidingBlock;
    }

    private static Map<Entity, Vec3> traceEntitiesSimple(Level w, Vec3 fromVec, Vec3 toVec, Player entityToExclude, int ping) {
        AABB scannedAabb = new AABB(
                Math.min(fromVec.x, toVec.x), Math.min(fromVec.y, toVec.y), Math.min(fromVec.z, toVec.z),
                Math.max(fromVec.x, toVec.x), Math.max(fromVec.y, toVec.y), Math.max(fromVec.z, toVec.z));
        List<Entity> tracedEntities = getEntitiesWithinAABBExcludingEntity(w, entityToExclude, scannedAabb, ping);
        Map<Entity, Vec3> collidingEntities = new HashMap<>();
        for (Entity entity : tracedEntities) {
            if (entity.isPickable() && (entityToExclude == null || entity != entityToExclude.getVehicle() && entity.isAlive())) {
                if (entity instanceof EnderMan) {
                    entity.hurt(w.damageSources().thrown(entity, entityToExclude), 1.0F);
                } else {
                    float borderSize = entity.getPickRadius();
                    AABB entityAabb = getNewAABB(entity, ping).inflate(borderSize);
                    if (entityAabb.contains(fromVec)) {
                        collidingEntities.put(entity, fromVec);
                    } else {
                        Optional<Vec3> hit = entityAabb.clip(fromVec, toVec);
                        if (hit.isEmpty()) {
                            if (entity instanceof ServerPlayer) {
                                AABB entityAabb2 = getNewAABB(entity, ping).inflate(0.65F);
                                if (entityAabb2.clip(fromVec, toVec).isPresent()) {
                                    // 1.7.10: NetworkHandler.sendTo(new PacketSound(2), (EntityPlayerMP) entity)
                                    // (whiz-by sound; ambient wav audio not ported, packet is sent for parity).
                                    ru.bouh.zombieplague2.network.WorldMessages.sendSoundToPlayer(
                                            (ServerPlayer) entity, 2);
                                }
                            }
                        } else {
                            collidingEntities.put(entity, hit.get());
                        }
                    }
                }
            }
        }
        return collidingEntities;
    }

    private static Vec3 createLookVec(float yaw, float pitch, float spread, float length) {
        float cosYaw = Mth.cos((float) (-yaw * (Math.PI / 180.0) - Math.PI));
        float sinYaw = Mth.sin((float) (-yaw * (Math.PI / 180.0) - Math.PI));
        float cosPitch = -Mth.cos((float) (-pitch * (Math.PI / 180.0)));
        float sinPitch = Mth.sin((float) (-pitch * (Math.PI / 180.0)));
        Vec3 lookVec = new Vec3(sinYaw * cosPitch * length, sinPitch * length, cosYaw * cosPitch * length);
        if (spread > 0.0F) {
            lookVec = addSpreadToVec3(lookVec, spread);
        }
        return lookVec;
    }

    /** Rotation of the look vector around a random axis; 1.7.10 mutates the Vec3 in place (x, then y with new x, then z). */
    private static Vec3 addSpreadToVec3(Vec3 vec, float spread) {
        float randAngle = (float) ((RAND.nextFloat() - 0.5F) * spread * 2.0F * (Math.PI / 180.0));
        double ax = RAND.nextFloat() - 0.5F;
        double ay = RAND.nextFloat() - 0.5F;
        double az = RAND.nextFloat() - 0.5F;
        double len = Math.sqrt(ax * ax + ay * ay + az * az);
        if (len > 0.0D) {
            ax /= len;
            ay /= len;
            az /= len;
        }
        float s = Mth.sin(randAngle);
        float c = Mth.cos(randAngle);
        float oc = 1.0F - c;
        double[] m = new double[]{
                oc * ax * ax + c,
                oc * ax * ay - az * s,
                oc * az * ax + ay * s,
                oc * ax * ay + az * s,
                oc * ay * ay + c,
                oc * ay * az - ax * s,
                oc * az * ax - ay * s,
                oc * ay * az + ax * s,
                oc * az * az + c
        };
        double x = vec.x;
        double y = vec.y;
        double z = vec.z;
        double nx = m[0] * x + m[1] * y + m[2] * z;
        double ny = m[3] * nx + m[4] * y + m[5] * z;
        double nz = m[6] * nx + m[7] * ny + m[8] * z;
        return new Vec3(nx, ny, nz);
    }

    private static TracerHit getClosestEntity(Map<Entity, Vec3> entityToHitVecMap, Vec3 fromVec, Vec3 toVec, TracerHit collidingBlock) {
        Entity closestEntity = null;
        Vec3 closestHitVec = null;
        double distanceSq = Double.MAX_VALUE;
        for (Map.Entry<Entity, Vec3> entry : entityToHitVecMap.entrySet()) {
            double entryDistanceSq = fromVec.distanceToSqr(entry.getValue());
            if (!(entryDistanceSq >= distanceSq)) {
                closestEntity = entry.getKey();
                closestHitVec = entry.getValue();
                distanceSq = entryDistanceSq;
            }
        }
        return closestEntity != null ? new TracerHit(closestEntity, closestHitVec) : collidingBlock;
    }

    /**
     * 1.7.10 Tracer.newTrace (custom World.rayTraceBlocks): DDA ray over 512 steps, breaks soft
     * blocks up to 3 per shot, passes through ignored blocks, returns the last non-collidable cell
     * if returnLastUncollidable is set.
     */
    public static TracerHit newTrace(
            Player player,
            Level level,
            Vec3 fromVec,
            Vec3 toVec,
            boolean stopOnLiquid,
            boolean ignoreBlockWithoutBoundingBox,
            boolean returnLastUncollidable
    ) {
        if (Double.isNaN(fromVec.x) || Double.isNaN(fromVec.y) || Double.isNaN(fromVec.z)) {
            return null;
        }
        if (Double.isNaN(toVec.x) || Double.isNaN(toVec.y) || Double.isNaN(toVec.z)) {
            return null;
        }
        int i = Mth.floor(toVec.x);
        int j = Mth.floor(toVec.y);
        int k = Mth.floor(toVec.z);
        int l = Mth.floor(fromVec.x);
        int i1 = Mth.floor(fromVec.y);
        int j1 = Mth.floor(fromVec.z);
        BlockPos startPos = new BlockPos(l, i1, j1);
        BlockState startState = level.getBlockState(startPos);
        if (hasCollision(level, startPos, startState)) {
            BlockHitResult hit = startState.getCollisionShape(level, startPos).clip(fromVec, toVec, startPos);
            if (hit != null) {
                if (!tryBreakByBullet(player, level, startPos, startState) && !isToIgnore(startState)) {
                    return toTracerHit(hit);
                }
            }
        }

        TracerHit lastUncollidable = null;
        int steps = 512;
        double px = fromVec.x;
        double py = fromVec.y;
        double pz = fromVec.z;
        while (steps-- >= 0) {
            if (Double.isNaN(px) || Double.isNaN(py) || Double.isNaN(pz)) {
                return null;
            }
            if (l == i && i1 == j && j1 == k) {
                return returnLastUncollidable ? lastUncollidable : null;
            }
            boolean flagX = true;
            boolean flagY = true;
            boolean flagZ = true;
            double d0 = 999.0;
            double d1 = 999.0;
            double d2 = 999.0;
            if (i > l) {
                d0 = l + 1.0;
            } else if (i < l) {
                d0 = l;
            } else {
                flagX = false;
            }
            if (j > i1) {
                d1 = i1 + 1.0;
            } else if (j < i1) {
                d1 = i1;
            } else {
                flagY = false;
            }
            if (k > j1) {
                d2 = j1 + 1.0;
            } else if (k < j1) {
                d2 = j1;
            } else {
                flagZ = false;
            }
            double d3 = 999.0;
            double d4 = 999.0;
            double d5 = 999.0;
            double dx = toVec.x - px;
            double dy = toVec.y - py;
            double dz = toVec.z - pz;
            if (flagX) {
                d3 = (d0 - px) / dx;
            }
            if (flagY) {
                d4 = (d1 - py) / dy;
            }
            if (flagZ) {
                d5 = (d2 - pz) / dz;
            }
            int side;
            if (d3 < d4 && d3 < d5) {
                side = i > l ? 4 : 5;
                px = d0;
                py += dy * d3;
                pz += dz * d3;
            } else if (d4 < d5) {
                side = j > i1 ? 0 : 1;
                px += dx * d4;
                py = d1;
                pz += dz * d4;
            } else {
                side = k > j1 ? 2 : 3;
                px += dx * d5;
                py += dy * d5;
                pz = d2;
            }
            l = Mth.floor(px);
            if (side == 5) {
                l--;
            }
            i1 = Mth.floor(py);
            if (side == 1) {
                i1--;
            }
            j1 = Mth.floor(pz);
            if (side == 3) {
                j1--;
            }
            BlockPos pos = new BlockPos(l, i1, j1);
            BlockState state = level.getBlockState(pos);
            Vec3 stepStart = new Vec3(px, py, pz);
            if (hasCollision(level, pos, state)) {
                BlockHitResult hit = state.getCollisionShape(level, pos).clip(stepStart, toVec, pos);
                if (!tryBreakByBullet(player, level, pos, state) && !isToIgnore(state)) {
                    if (hit != null) {
                        return toTracerHit(hit);
                    } else {
                        lastUncollidable = new TracerHit(l, i1, j1, side, stepStart);
                    }
                }
            }
        }
        return returnLastUncollidable ? lastUncollidable : null;
    }

    private static TracerHit toTracerHit(BlockHitResult hit) {
        BlockPos p = hit.getBlockPos();
        return new TracerHit(p.getX(), p.getY(), p.getZ(), hit.getDirection().get3DDataValue(), hit.getLocation());
    }

    private static boolean hasCollision(Level level, BlockPos pos, BlockState state) {
        return !state.getCollisionShape(level, pos).isEmpty();
    }

    /** 1.7.10 ToBrake materials: glass, ice, plants, cactus, gourd, tnt, web, cloth + lamp blocks. */
    public static boolean isToBrake(BlockState state) {
        return state.is(BlockTags.ICE) || state.is(BlockTags.SNOW) || state.is(BlockTags.IMPERMEABLE)
                || state.is(Blocks.CACTUS) || state.is(Blocks.PUMPKIN) || state.is(Blocks.MELON)
                || state.is(Blocks.TNT) || state.is(BlockTags.WOOL) || state.is(BlockTags.FLOWERS)
                || state.is(BlockTags.SAPLINGS) || state.is(Blocks.GRASS) || state.is(Blocks.TALL_GRASS)
                || state.is(Blocks.FERN) || state.is(Blocks.LARGE_FERN) || state.is(Blocks.COBWEB);
    }

    /** 1.7.10 ToIgnore materials: leaves, water/lava, tall grass/plants, snow layers, fire, webs/layers. */
    private static boolean isToIgnore(BlockState state) {
        return state.is(BlockTags.LEAVES) || !state.getFluidState().isEmpty()
                || state.is(BlockTags.FLOWERS) || state.is(BlockTags.SAPLINGS) || state.is(BlockTags.REPLACEABLE)
                || state.is(Blocks.FIRE) || state.is(Blocks.SOUL_FIRE) || state.is(BlockTags.SNOW);
    }

    /**
     * 1.7.10 break branch of newTrace: not client, fewer than 3 blocks broken per shot, ToBrake
     * material, hardness in (0, 3], allowed by PluginUtils. Returns true when the branch applies
     * (the bullet then passes on, whether or not the block was actually destroyed).
     */
    private static boolean tryBreakByBullet(Player player, Level level, BlockPos pos, BlockState state) {
        float speed = state.getDestroySpeed(level, pos);
        if (!level.isClientSide && materialsAreBroken < 3 && isToBrake(state) && speed <= 3.0F && speed > 0.0F) {
            if (PluginUtils.canBreak(player, pos.getX(), pos.getY(), pos.getZ())) {
                level.destroyBlock(pos, false);
                materialsAreBroken++;
            }
            return true;
        }
        return false;
    }

    /** 1.7.10 getNewAABB: lag-compensated hitbox from the 20-entry AABB history of a player. */
    public static AABB getNewAABB(Entity entity, int ping) {
        AABB tempAABB = entity.getBoundingBox();
        if (!entity.level().isClientSide) {
            if (entity instanceof Player player) {
                PlayerMiscData playerMiscData = PlayerMiscData.getPlayerData(player);
                if (playerMiscData.getAABBHistory().size() == 20) {
                    AABB historyAabb = playerMiscData.getAABBHistory().get(Math.min((int) (ping / 20.0F), 19));
                    if (historyAabb != null) {
                        tempAABB = historyAabb;
                    }
                }
            }
            // 1.7.10 also uses AZombieBase AABBHistory for mod zombies — stage F.
        }
        return tempAABB;
    }

    /** 1.7.10 getEntitiesWithinAABBExcludingEntity: entities whose history hitbox intersects the scan box. */
    public static List<Entity> getEntitiesWithinAABBExcludingEntity(Level level, Entity exclude, AABB area, int ping) {
        List<Entity> found = new ArrayList<>();
        level.getEntities(exclude, area, entity -> entity != null && getNewAABB(entity, ping).intersects(area)).forEach(found::add);
        return found;
    }
}
