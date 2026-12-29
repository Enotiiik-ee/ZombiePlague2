package ru.bouh.zombieplague2.fun.rockets;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.chunk.LevelChunk;
import ru.bouh.zombieplague2.blocks.ZpTacticalBlockEntity;
import ru.bouh.zombieplague2.fun.rockets.base.EntityDetectableRocketZp;
import ru.bouh.zombieplague2.fun.rockets.base.RocketFx;
import ru.bouh.zombieplague2.registry.ZpEntities;
import ru.bouh.zombieplague2.utils.ExplosionUtils;

import java.util.ArrayList;

/**
 * 1.7.10 EntityBastionRocket: anti-radar missile hunting tactical blocks (C300/Pancir/Kalibr)
 * within 54 blocks (charge 65, gravity 0.05, explosion 10 smoking). From tick 20 it dodges an
 * interceptor within 10 blocks (motionY 10, 5-tick seek punishment for both) unless its entity
 * id % 10 == 5, steers toward the block (speed 3.8) while farther than 5 and damps vertical
 * speed by *0.92 while it has no target. Trail: clouds 1.2, flames 10*multiplier+1 at
 * 4.0*multiplier+0.25 (factor 0.4) while tickCount < charging + 15.
 */
public class EntityBastionRocket extends EntityDetectableRocketZp {
    public ZpTacticalBlockEntity defenceToDestroy;
    private int seekPunishment;

    public EntityBastionRocket(EntityType<? extends EntityBastionRocket> type, Level level) {
        super(type, level);
    }

    public static EntityBastionRocket create(Level level, double x, double y, double z) {
        EntityBastionRocket rocket = new EntityBastionRocket(ZpEntities.BASTION_ROCKET.get(), level);
        rocket.setPos(x, y, z);
        return rocket;
    }

    @Override
    public void explode() {
        ExplosionUtils.makeExplosion(this.level(), null, this, this.getX(), this.getY() + this.getBbHeight() / 16.0F,
                this.getZ(), 10.0F, false, true, false);
        this.discard();
    }

    public void spawnParticles() {
        float multiplier = Math.min((float) (this.chargingTicks() + 15 - this.tickCount) / this.chargingTicks(), 1.0F);
        int flameCount = (int) (10.0F * multiplier) + 1;
        float flameScale = 4.0F * multiplier + 0.25F;
        RocketFx.clouds(this, 1.2F);
        RocketFx.flames(this, flameCount, flameScale, 0.4F);
    }

    private boolean canBlockAD() {
        return this.getId() % 10 != 5;
    }

    private void punishSeek() {
        this.seekPunishment = 5;
    }

    private boolean isTargetGone() {
        return this.defenceToDestroy == null || this.defenceToDestroy.isRemoved()
                || this.level().getBlockState(this.defenceToDestroy.getBlockPos()).isAir();
    }

    private ZpTacticalBlockEntity seekForBlock() {
        BlockPos center = this.blockPosition();
        int range = 54 / 16 + 1;
        int cx = center.getX() >> 4;
        int cz = center.getZ() >> 4;
        ZpTacticalBlockEntity best = null;
        double bestDist = Double.MAX_VALUE;
        for (int dx = -range; dx <= range; dx++) {
            for (int dz = -range; dz <= range; dz++) {
                LevelChunk chunk = this.level().getChunk(cx + dx, cz + dz);
                for (BlockEntity be : new ArrayList<>(chunk.getBlockEntities().values())) {
                    if (!(be instanceof ZpTacticalBlockEntity tactical) || be.isRemoved()) {
                        continue;
                    }
                    BlockPos p = be.getBlockPos();
                    double horiz = Math.sqrt((p.getX() - this.getX()) * (p.getX() - this.getX())
                            + (p.getZ() - this.getZ()) * (p.getZ() - this.getZ()));
                    if (horiz <= 54.0) {
                        double d = this.distanceToSqr(p.getX(), p.getY(), p.getZ());
                        if (best == null || d < bestDist) {
                            best = tactical;
                            bestDist = d;
                        }
                    }
                }
            }
        }
        return best;
    }

    @Override
    public void tick() {
        super.tick();
        if (this.tickCount >= 20) {
            if (this.canBlockAD() && this.homingRocket != null && this.seekPunishment == 0
                    && this.getDeltaMovement().x != 0.0 && this.getDeltaMovement().z != 0.0
                    && this.distanceTo(this.homingRocket) <= 10.0F) {
                this.setDeltaMovement(this.getDeltaMovement().x, 10.0, this.getDeltaMovement().z);
                this.punishSeek();
                this.homingRocket.punishSeek();
            }
            if (this.defenceToDestroy != null) {
                if (this.seekPunishment == 0) {
                    if (!this.isTargetGone()) {
                        BlockPos p = this.defenceToDestroy.getBlockPos();
                        double dist = Math.sqrt(this.distanceToSqr(p.getX(), p.getY(), p.getZ()));
                        if (dist > 5.0) {
                            this.aimAt(p.getX(), p.getY(), p.getZ(), 3.8F);
                        } else {
                            this.punishSeek();
                        }
                    }
                } else {
                    this.seekPunishment--;
                }
                if (this.isTargetGone()) {
                    this.defenceToDestroy = null;
                }
            } else {
                this.defenceToDestroy = this.seekForBlock();
                this.setDeltaMovement(this.getDeltaMovement().x, this.getDeltaMovement().y * 0.92, this.getDeltaMovement().z);
            }
        }
        if (this.level().isClientSide) {
            if (this.tickCount < this.chargingTicks() + 15) {
                this.spawnParticles();
            }
            this.playSound();
        }
    }

    @Override
    public int chargingTicks() {
        return 65;
    }

    @Override
    protected float getGravityVelocity() {
        return 0.05F;
    }
}
