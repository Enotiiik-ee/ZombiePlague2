package ru.bouh.zombieplague2.fun.rockets;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.network.PacketDistributor;
import ru.bouh.zombieplague2.fun.rockets.base.EntityDetectableRocketZp;
import ru.bouh.zombieplague2.fun.rockets.base.RocketFx;
import ru.bouh.zombieplague2.network.MiscMsg;
import ru.bouh.zombieplague2.network.ZpNetwork;
import ru.bouh.zombieplague2.registry.ZpEntities;
import ru.bouh.zombieplague2.utils.ExplosionUtils;

/**
 * 1.7.10 ru.BouH_.fun.rockets.EntityKalibrGuidedRocket: cruise missile launched by the Kalibr
 * block (TileKalibrBlock.startRocket) with target coordinates. It flies straight until it is
 * above y 180 (after 10 ticks), then turns toward the target: it climbs while the target is
 * farther than 186 horizontally or not visible and farther than 12, dives when it sees the
 * target, and stops guiding within 3 blocks. Explosion radius 13.5 with fire. Charge 300 ticks,
 * gravity 0.15.
 */
public class EntityKalibrGuidedRocket extends EntityDetectableRocketZp {
    private double targetX;
    private double targetY;
    private double targetZ;
    private boolean isValidTarget;

    public EntityKalibrGuidedRocket(EntityType<? extends EntityKalibrGuidedRocket> type, Level level) {
        super(type, level);
    }

    public static EntityKalibrGuidedRocket create(Level level, double x, double y, double z) {
        EntityKalibrGuidedRocket rocket = new EntityKalibrGuidedRocket(ZpEntities.KALIBR_GUIDED_ROCKET.get(), level);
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

    /** 1.7.10 PacketGuidedTarget: server tells nearby clients the target coordinates. */
    public void setTarget(double x, double y, double z) {
        this.targetX = x;
        this.targetY = y;
        this.targetZ = z;
        this.isValidTarget = true;
        if (!this.level().isClientSide && this.level() instanceof ServerLevel server) {
            ZpNetwork.CHANNEL.send(PacketDistributor.NEAR.with(() -> new PacketDistributor.TargetPoint(
                            this.getX(), this.getY(), this.getZ(), 256.0D, server.dimension())),
                    new MiscMsg.GuidedTarget(this.getId(), (int) x, (int) y, (int) z));
        }
    }

    /** Client side of PacketGuidedTarget. */
    public void applyTarget(int x, int y, int z) {
        this.targetX = x;
        this.targetY = y;
        this.targetZ = z;
        this.isValidTarget = true;
    }

    private boolean canSeeBlock(double x, double y, double z) {
        Vec3 from = new Vec3(this.getX(), this.getY() + this.getBbHeight() * 0.25, this.getZ());
        Vec3 to = new Vec3(x, y, z);
        BlockHitResult hit = this.level().clip(new ClipContext(from, to, ClipContext.Block.COLLIDER,
                ClipContext.Fluid.NONE, this));
        return hit.getType() == HitResult.Type.MISS;
    }

    @Override
    public void tick() {
        super.tick();
        if (this.tickCount > 10 && this.getY() >= 180.0 && this.isValidTarget) {
            double d0 = this.targetX - this.getX();
            double d1 = this.targetY - this.getY();
            double d2 = this.targetZ - this.getZ();
            double d3 = Math.sqrt(d0 * d0 + d2 * d2);
            float yaw = (float) (Math.atan2(d2, d0) * 180.0 / Math.PI) - 90.0F;
            float pitch = (float) (-(Math.atan2(d1, d3) * 180.0 / Math.PI));
            this.setXRot(pitch);
            this.setYRot(yaw);
            Vec3 motion = this.getDeltaMovement();
            double mx = this.aimX();
            double mz = this.aimZ();
            double horiz = Math.sqrt((this.targetX - this.getX()) * (this.targetX - this.getX())
                    + (this.targetZ - this.getZ()) * (this.targetZ - this.getZ()));
            double my;
            if ((!this.canSeeBlock(this.targetX, this.targetY, this.targetZ) || horiz > 186.0) && !(horiz < 12.0)) {
                my = motion.y * 0.25;
            } else {
                my = -Mth.sin((this.getXRot() + this.getGravityOffset()) / 180.0F * (float) Math.PI);
            }
            this.shoot(mx, my, mz, 3.0F, 0.0F);
            if (this.distanceToSqr(this.targetX, this.targetY, this.targetZ) < 9.0) {
                this.isValidTarget = false;
            }
        }
        if (this.level().isClientSide) {
            this.spawnParticles();
            this.playSound();
        }
    }

    @Override
    public int chargingTicks() {
        return 300;
    }

    @Override
    protected float getGravityVelocity() {
        return 0.15F;
    }
}
