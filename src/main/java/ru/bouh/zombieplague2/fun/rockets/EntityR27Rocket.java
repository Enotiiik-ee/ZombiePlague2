package ru.bouh.zombieplague2.fun.rockets;

import java.util.List;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import ru.bouh.zombieplague2.fun.rockets.base.EntityDetectableRocketZp;
import ru.bouh.zombieplague2.fun.rockets.base.RocketFx;
import ru.bouh.zombieplague2.registry.ZpEntities;
import ru.bouh.zombieplague2.utils.ExplosionUtils;

/**
 * 1.7.10 EntityR27Rocket: R-27 anti-ship missile that targets players (charge 150, gravity 0.04,
 * explosion 3 smoking). From tick 40: after chargingTicks it explodes; it re-seeks a player
 * within 32 x 256 x 32 that is not its owner, steers toward the target (speed 2.5) while
 * farther than 3 blocks and otherwise starts the 40-tick seek punishment countdown.
 */
public class EntityR27Rocket extends EntityDetectableRocketZp {
    public LivingEntity entityToDestroy;
    private int seekPunishment;

    public EntityR27Rocket(EntityType<? extends EntityR27Rocket> type, Level level) {
        super(type, level);
    }

    public static EntityR27Rocket create(Level level, double x, double y, double z) {
        EntityR27Rocket rocket = new EntityR27Rocket(ZpEntities.R27_ROCKET.get(), level);
        rocket.setPos(x, y, z);
        return rocket;
    }

    @Override
    public void explode() {
        ExplosionUtils.makeExplosion(this.level(), null, this, this.getX(), this.getY() + this.getBbHeight() / 16.0F,
                this.getZ(), 3.0F, false, true, false);
        this.discard();
    }

    public void spawnParticles() {
        RocketFx.clouds(this, 1.0F);
        RocketFx.flames(this, 12, 2.0F, 0.4F);
    }

    private void punishSeek() {
        this.seekPunishment = 40;
    }

    private LivingEntity seekForEnemy() {
        List<Player> list = this.level().getEntitiesOfClass(Player.class,
                this.getBoundingBox().inflate(32.0, 256.0, 32.0));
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
            if (this.tickCount > this.chargingTicks()) {
                this.explode();
            }
            if (this.entityToDestroy == null || this.entityToDestroy.isRemoved()) {
                this.entityToDestroy = this.seekForEnemy();
                Vec3 motion = this.getDeltaMovement();
                this.setDeltaMovement(motion.x, motion.y * 0.9, motion.z);
            } else if (this.seekPunishment == 0) {
                if (this.distanceTo(this.entityToDestroy) > 3.0F) {
                    this.aimAt(this.entityToDestroy.getX(), this.entityToDestroy.getY(), this.entityToDestroy.getZ(), 2.5F);
                } else {
                    this.punishSeek();
                }
            } else {
                this.seekPunishment--;
            }
        }
        if (this.level().isClientSide) {
            this.spawnParticles();
            this.playSound();
        }
    }

    @Override
    public int chargingTicks() {
        return 150;
    }

    @Override
    protected float getGravityVelocity() {
        return 0.04F;
    }
}
