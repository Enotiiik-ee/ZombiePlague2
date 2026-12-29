package ru.bouh.zombieplague2.fun.rockets;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.DispenserBlockEntity;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.phys.Vec3;
import ru.bouh.zombieplague2.fun.rockets.base.EntityDetectableRocketZp;
import ru.bouh.zombieplague2.fun.rockets.base.RocketFx;
import ru.bouh.zombieplague2.registry.ZpEntities;
import ru.bouh.zombieplague2.utils.ExplosionUtils;

/**
 * 1.7.10 EntityGeran2: loitering munition that hunts dispensers (charge 60, gravity 0.15,
 * explosion 5 smoking). From tick 30 it looks for the nearest dispenser within 42 horizontal
 * blocks at deltaY 0, flies toward it (speed 2.6) and starts the 5-tick seek punishment within
 * 5 blocks; without a target the vertical speed is damped by *0.92. Trail: grey clouds 0.6.
 */
public class EntityGeran2 extends EntityDetectableRocketZp {
    public DispenserBlockEntity dispencerToDestroy;
    private int seekPunishment;

    public EntityGeran2(EntityType<? extends EntityGeran2> type, Level level) {
        super(type, level);
    }

    public static EntityGeran2 create(Level level, double x, double y, double z) {
        EntityGeran2 rocket = new EntityGeran2(ZpEntities.GERAN2.get(), level);
        rocket.setPos(x, y, z);
        return rocket;
    }

    @Override
    public void explode() {
        ExplosionUtils.makeExplosion(this.level(), null, this, this.getX(), this.getY() + this.getBbHeight() / 16.0F,
                this.getZ(), 5.0F, false, true, false);
        this.discard();
    }

    public void spawnParticles() {
        RocketFx.clouds(this, 0.6F);
    }

    private void punishSeek() {
        this.seekPunishment = 5;
    }

    private boolean targetGone() {
        return this.dispencerToDestroy == null || this.dispencerToDestroy.isRemoved()
                || this.level().getBlockState(this.dispencerToDestroy.getBlockPos()).isAir();
    }

    private DispenserBlockEntity seekForBlock() {
        BlockPos center = this.blockPosition();
        int range = 42 / 16 + 1;
        int cx = center.getX() >> 4;
        int cz = center.getZ() >> 4;
        DispenserBlockEntity best = null;
        double bestDist = Double.MAX_VALUE;
        for (int dx = -range; dx <= range; dx++) {
            for (int dz = -range; dz <= range; dz++) {
                LevelChunk chunk = this.level().getChunk(cx + dx, cz + dz);
                for (BlockEntity be : new ArrayList<>(chunk.getBlockEntities().values())) {
                    if (!(be instanceof DispenserBlockEntity dispenser) || be.isRemoved()) {
                        continue;
                    }
                    BlockPos p = be.getBlockPos();
                    double horiz = Math.sqrt((p.getX() - this.getX()) * (p.getX() - this.getX())
                            + (p.getZ() - this.getZ()) * (p.getZ() - this.getZ()));
                    if (horiz <= 42.0 && (best == null || this.distanceToSqr(p.getX(), p.getY(), p.getZ())
                            < bestDist)) {
                        best = dispenser;
                        bestDist = this.distanceToSqr(p.getX(), p.getY(), p.getZ());
                    }
                }
            }
        }
        return best;
    }

    @Override
    public void tick() {
        super.tick();
        if (this.tickCount >= 30) {
            if (this.dispencerToDestroy != null) {
                if (this.seekPunishment == 0) {
                    if (!this.targetGone()) {
                        BlockPos p = this.dispencerToDestroy.getBlockPos();
                        double dist = Math.sqrt(this.distanceToSqr(p.getX(), p.getY(), p.getZ()));
                        if (dist > 5.0) {
                            this.aimAt(p.getX(), p.getY(), p.getZ(), 2.6F);
                        } else {
                            this.punishSeek();
                        }
                    }
                } else {
                    this.seekPunishment--;
                }
                if (this.targetGone()) {
                    this.dispencerToDestroy = null;
                }
            } else {
                this.dispencerToDestroy = this.seekForBlock();
                Vec3 motion = this.getDeltaMovement();
                this.setDeltaMovement(motion.x, motion.y * 0.92, motion.z);
            }
        }
        if (this.level().isClientSide) {
            this.spawnParticles();
            this.playSound();
        }
    }

    @Override
    public int chargingTicks() {
        return 60;
    }

    @Override
    protected float getGravityVelocity() {
        return 0.15F;
    }
}
