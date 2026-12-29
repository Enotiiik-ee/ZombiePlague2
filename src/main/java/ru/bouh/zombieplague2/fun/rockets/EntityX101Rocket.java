package ru.bouh.zombieplague2.fun.rockets;

import java.util.List;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import ru.bouh.zombieplague2.fun.rockets.base.EntityDetectableRocketZp;
import ru.bouh.zombieplague2.fun.rockets.base.RocketFx;
import ru.bouh.zombieplague2.registry.ZpEntities;
import ru.bouh.zombieplague2.utils.ExplosionUtils;

/**
 * 1.7.10 EntityX101Rocket: X-101 strike missile targeting players (charge 60, gravity 0.15,
 * explosion 13.5 with fire). From tick 40 it steers toward a player within 64 x 256 x 64 (not
 * its owner): dives when the target is within 8 horizontal blocks, otherwise damps vertical
 * speed by *0.1; when an interceptor (homingRocket) is within 5 blocks it pulls up (motionY 1.5)
 * and both rockets enter a 10-tick seek punishment. Without a target the charge damping is *0.85.
 */
public class EntityX101Rocket extends EntityDetectableRocketZp {
    public LivingEntity entityToDestroy;
    private int seekPunishment;

    public EntityX101Rocket(EntityType<? extends EntityX101Rocket> type, Level level) {
        super(type, level);
    }

    public static EntityX101Rocket create(Level level, double x, double y, double z) {
        EntityX101Rocket rocket = new EntityX101Rocket(ZpEntities.X101_ROCKET.get(), level);
        rocket.setPos(x, y, z);
        return rocket;
    }

    @Override
    public void explode() {
        ExplosionUtils.makeExplosion(this.level(), null, this, this.getX(), this.getY() + this.getBbHeight() / 16.0F,
                this.getZ(), 13.5F, true, true, false);
        this.discard();
    }

    public void spawnParticles() {
        RocketFx.clouds(this, 1.5F);
        RocketFx.flames(this, 12, 5.0F, 0.4F);
    }

    private void punishSeek() {
        this.seekPunishment = 10;
    }

    private LivingEntity seekForEnemy() {
        List<Player> list = this.level().getEntitiesOfClass(Player.class,
                this.getBoundingBox().inflate(64.0, 256.0, 64.0));
        for (Player player : list) {
            if (!this.equals(player.getScoreboardName())) {
                return player;
            }
        }
        return null;
    }

    @Override
    public void tick() {
        super.tick();
        if (this.tickCount >= 40) {
            if (this.entityToDestroy != null && !this.entityToDestroy.isRemoved()) {
                if (this.seekPunishment == 0) {
                    if (this.distanceTo(this.entityToDestroy) > 3.0F) {
                        double atX = this.entityToDestroy.getX();
                        double atY = this.entityToDestroy.getY();
                        double atZ = this.entityToDestroy.getZ();
                        this.setAimRotation(atX, atY, atZ);
                        double mx = this.aimX();
                        double mz = this.aimZ();
                        double my;
                        double horiz = Math.sqrt((atX - this.getX()) * (atX - this.getX()) + (atZ - this.getZ()) * (atZ - this.getZ()));
                        if (horiz <= 8.0) {
                            my = this.aimY();
                        } else {
                            my = this.getDeltaMovement().y * 0.1;
                        }
                        if (this.homingRocket != null && this.getDeltaMovement().x != 0.0 && this.getDeltaMovement().z != 0.0
                                && this.distanceTo(this.homingRocket) <= 5.0F) {
                            my = 1.5;
                            this.punishSeek();
                            this.homingRocket.punishSeek();
                        }
                        this.shoot(mx, my, mz, 3.8F, 0.0F);
                    } else {
                        this.punishSeek();
                    }
                } else {
                    this.seekPunishment--;
                }
            } else {
                if (this.isCharging) {
                    this.setDeltaMovement(this.getDeltaMovement().x, this.getDeltaMovement().y * 0.85, this.getDeltaMovement().z);
                }
                this.entityToDestroy = this.seekForEnemy();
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
