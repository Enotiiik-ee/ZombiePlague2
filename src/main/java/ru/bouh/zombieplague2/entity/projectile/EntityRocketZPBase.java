package ru.bouh.zombieplague2.entity.projectile;

import java.util.Optional;
import java.util.UUID;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.decoration.HangingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import ru.bouh.zombieplague2.utils.PluginUtils;
import ru.bouh.zombieplague2.utils.SoundUtils;

/**
 * 1.7.10 ru.BouH_.entity.projectile.EntityRocketZPBase: rocket base (rpg28, custom rockets,
 * javelin and igla extend it in the reference). Unlike a grenade the rocket keeps its horizontal
 * speed, ignores gravity while charging (chargingTicks) and only then decays Y by 0.99 and
 * subtracts the gravity velocity (0.02 / 0.05). Client playSound plays rocket/rocket2 following
 * the entity every 20 / 60 ticks. Same 1.20.1 rewrite choices as EntityThrowableZPBase.
 */
public abstract class EntityRocketZPBase extends Entity {
    public int throwableShake;
    public boolean isCharging = true;
    protected boolean inGround;
    protected BlockPos inGroundPos = BlockPos.ZERO;
    protected BlockState inGroundState = Blocks.AIR.defaultBlockState();
    @Nullable
    protected LivingEntity thrower;
    @Nullable
    protected String ownerUuid;
    protected int ticksInGround;
    protected int ticksInAir;

    protected EntityRocketZPBase(EntityType<? extends EntityRocketZPBase> type, Level level) {
        super(type, level);
    }

    protected void initFromThrower(LivingEntity thrower, float speed, float inaccuracy) {
        this.thrower = thrower;
        this.setPos(thrower.getX(), thrower.getY() + thrower.getEyeHeight(), thrower.getZ());
        this.setRot(thrower.getYRot(), thrower.getXRot());
        double d0 = 0.16F;
        double sx = this.getX() - Mth.cos(this.getYRot() / 180.0F * (float) Math.PI) * d0;
        double sy = this.getY() - 0.1F;
        double sz = this.getZ() - Mth.sin(this.getYRot() / 180.0F * (float) Math.PI) * d0;
        this.setPos(sx, sy, sz);
        float f = 0.4F;
        double mx = -Mth.sin(this.getYRot() / 180.0F * (float) Math.PI) * Mth.cos(this.getXRot() / 180.0F * (float) Math.PI) * f;
        double mz = Mth.cos(this.getYRot() / 180.0F * (float) Math.PI) * Mth.cos(this.getXRot() / 180.0F * (float) Math.PI) * f;
        double my = -Mth.sin((this.getXRot() + this.getGravityOffset()) / 180.0F * (float) Math.PI) * f;
        this.shoot(mx, my, mz, speed, inaccuracy);
    }

    @Override
    protected void defineSynchedData() {
    }

    protected float getGravityOffset() {
        return 0.0F;
    }

    /**
     * 1.7.10 rocket homing code: turn the rocket toward the point and launch it with the given
     * speed (Pancir/C300/KalibrGuided/R27 and the SAM rockets compute exactly these components).
     */
    protected void aimAt(double atX, double atY, double atZ, float speed) {
        double d0 = atX - this.getX();
        double d1 = atY - this.getY();
        double d2 = atZ - this.getZ();
        double d3 = Math.sqrt(d0 * d0 + d2 * d2);
        float f = (float) (Math.atan2(d2, d0) * 180.0 / Math.PI) - 90.0F;
        float f1 = (float) (-(Math.atan2(d1, d3) * 180.0 / Math.PI));
        this.setXRot(f1);
        this.setYRot(f);
        double mx = -Mth.sin(this.getYRot() / 180.0F * (float) Math.PI) * Mth.cos(this.getXRot() / 180.0F * (float) Math.PI);
        double mz = Mth.cos(this.getYRot() / 180.0F * (float) Math.PI) * Mth.cos(this.getXRot() / 180.0F * (float) Math.PI);
        double my = -Mth.sin((this.getXRot() + this.getGravityOffset()) / 180.0F * (float) Math.PI);
        this.shoot(mx, my, mz, speed, 0.0F);
    }

    /** Sets the rotation toward the point without shooting (callers may modify motionY first). */
    protected void setAimRotation(double atX, double atY, double atZ) {
        double d0 = atX - this.getX();
        double d1 = atY - this.getY();
        double d2 = atZ - this.getZ();
        double d3 = Math.sqrt(d0 * d0 + d2 * d2);
        float f = (float) (Math.atan2(d2, d0) * 180.0 / Math.PI) - 90.0F;
        float f1 = (float) (-(Math.atan2(d1, d3) * 180.0 / Math.PI));
        this.setXRot(f1);
        this.setYRot(f);
    }

    protected double aimX() {
        return -Mth.sin(this.getYRot() / 180.0F * (float) Math.PI) * Mth.cos(this.getXRot() / 180.0F * (float) Math.PI);
    }

    protected double aimZ() {
        return Mth.cos(this.getYRot() / 180.0F * (float) Math.PI) * Mth.cos(this.getXRot() / 180.0F * (float) Math.PI);
    }

    protected double aimY() {
        return -Mth.sin((this.getXRot() + this.getGravityOffset()) / 180.0F * (float) Math.PI);
    }

    public void shoot(double vx, double vy, double vz, float velocity, float inaccuracy) {
        float len = (float) Math.sqrt(vx * vx + vy * vy + vz * vz);
        vx /= len;
        vy /= len;
        vz /= len;
        vx += this.random.nextGaussian() * 0.0075F * inaccuracy;
        vy += this.random.nextGaussian() * 0.0075F * inaccuracy;
        vz += this.random.nextGaussian() * 0.0075F * inaccuracy;
        vx *= velocity;
        vy *= velocity;
        vz *= velocity;
        this.setDeltaMovement(vx, vy, vz);
        float f3 = (float) Math.sqrt(vx * vx + vz * vz);
        float yaw = (float) (Math.atan2(vx, vz) * 180.0 / Math.PI);
        float pitch = (float) (Math.atan2(vy, f3) * 180.0 / Math.PI);
        this.yRotO = yaw;
        this.setYRot(yaw);
        this.xRotO = pitch;
        this.setXRot(pitch);
        this.ticksInGround = 0;
    }

    @Override
    public void lerpMotion(double x, double y, double z) {
        this.setDeltaMovement(x, y, z);
        if (this.xRotO == 0.0F && this.yRotO == 0.0F) {
            float f = (float) Math.sqrt(x * x + z * z);
            float yaw = (float) (Math.atan2(x, z) * 180.0 / Math.PI);
            float pitch = (float) (Math.atan2(y, f) * 180.0 / Math.PI);
            this.yRotO = yaw;
            this.setYRot(yaw);
            this.xRotO = pitch;
            this.setXRot(pitch);
        }
    }

    @Override
    public void lerpTo(double x, double y, double z, float yaw, float pitch, int steps, boolean teleport) {
        this.setPos(x, y, z);
        this.setRot(yaw, pitch);
    }

    @Override
    public void tick() {
        this.xo = this.getX();
        this.yo = this.getY();
        this.zo = this.getZ();
        super.tick();
        if (this.xRotO == 0.0F && this.yRotO == 0.0F) {
            Vec3 initial = this.getDeltaMovement();
            float f = (float) Math.sqrt(initial.x * initial.x + initial.z * initial.z);
            float yaw = (float) (Math.atan2(initial.x, initial.z) * 180.0 / Math.PI);
            float pitch = (float) (Math.atan2(initial.y, f) * 180.0 / Math.PI);
            this.yRotO = yaw;
            this.setYRot(yaw);
            this.xRotO = pitch;
            this.setXRot(pitch);
        }
        float prevYaw = this.getYRot();
        float prevPitch = this.getXRot();
        if (this.throwableShake > 0) {
            this.throwableShake--;
        }
        Vec3 motion = this.getDeltaMovement();
        if (this.inGround) {
            if (this.level().getBlockState(this.inGroundPos) == this.inGroundState) {
                this.ticksInGround++;
                if (this.ticksInGround == 1200) {
                    this.discard();
                }
                return;
            }
            this.inGround = false;
            this.setDeltaMovement(motion.x * (this.random.nextFloat() * 0.2F),
                    motion.y * (this.random.nextFloat() * 0.2F),
                    motion.z * (this.random.nextFloat() * 0.2F));
            this.ticksInGround = 0;
            this.ticksInAir = 0;
        } else {
            this.ticksInAir++;
        }
        Vec3 start = this.position();
        Vec3 end = start.add(this.getDeltaMovement());
        BlockHitResult blockHit = this.level().clip(new ClipContext(start, end, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, this));
        if (blockHit.getType() != HitResult.Type.MISS) {
            end = blockHit.getLocation();
        }
        Entity hit = null;
        double d0 = 0.0;
        LivingEntity thrower = this.getThrower();
        AABB area = this.getBoundingBox().expandTowards(this.getDeltaMovement()).inflate(1.0, 1.0, 1.0);
        for (Entity candidate : this.level().getEntities(this, area)) {
            if (candidate.isPickable() && (candidate != thrower || this.ticksInAir >= 5)) {
                AABB box = candidate.getBoundingBox().inflate(0.3);
                Optional<Vec3> clip = box.clip(start, end);
                if (clip.isPresent()) {
                    double d1 = start.distanceTo(clip.get());
                    if (d1 < d0 || d0 == 0.0) {
                        hit = candidate;
                        d0 = d1;
                    }
                }
            }
        }
        BlockHitResult impactBlock = blockHit.getType() == HitResult.Type.BLOCK ? blockHit : null;
        if (hit != null && hit != this.getThrower()
                && (!(hit instanceof HangingEntity) || !PluginUtils.canDamage(this.getThrower(), hit))) {
            impactBlock = null;
        } else {
            hit = null;
        }
        if (impactBlock != null || hit != null) {
            if (!this.level().isClientSide || !(hit instanceof Player target && target.isLocalPlayer())) {
                this.onImpact(hit, impactBlock);
            }
        }
        this.setPos(this.getX() + motion.x, this.getY() + motion.y, this.getZ() + motion.z);
        float f1 = (float) Math.sqrt(motion.x * motion.x + motion.z * motion.z);
        float pitch = (float) (Math.atan2(motion.y, f1) * 180.0 / Math.PI);
        float yaw = (float) (Math.atan2(motion.x, motion.z) * 180.0 / Math.PI);
        while (pitch - prevPitch < -180.0F) {
            prevPitch -= 360.0F;
        }
        while (pitch - prevPitch >= 180.0F) {
            prevPitch += 360.0F;
        }
        while (yaw - prevYaw < -180.0F) {
            prevYaw -= 360.0F;
        }
        while (yaw - prevYaw >= 180.0F) {
            prevYaw += 360.0F;
        }
        pitch = prevPitch + (pitch - prevPitch) * 0.2F;
        yaw = prevYaw + (yaw - prevYaw) * 0.2F;
        this.setXRot(pitch);
        this.setYRot(yaw);
        float f2 = 0.99F;
        float f3 = this.getGravityVelocity();
        if (this.isInWater()) {
            for (int i = 0; i < 4; i++) {
                float f4 = 0.25F;
                this.level().addParticle(ParticleTypes.BUBBLE,
                        this.getX() - motion.x * f4, this.getY() - motion.y * f4, this.getZ() - motion.z * f4,
                        motion.x, motion.y, motion.z);
            }
            f2 = 0.8F;
        }
        double my = motion.y;
        if (this.tickCount >= this.chargingTicks()) {
            my *= f2;
            my -= f3;
            this.isCharging = false;
        }
        this.setDeltaMovement(motion.x, my, motion.z);
    }

    /** 1.7.10 playSound: rocket and rocket2 following the entity every 20 / 60 ticks. */
    public void playSound() {
        if (this.tickCount == 1 || this.tickCount % 20 == 0) {
            SoundUtils.playClientMovingSound(this, "zombieplague2:rocket", 1.2F, 8.0F);
        }
        if (this.tickCount == 1 || this.tickCount % 60 == 0) {
            SoundUtils.playClientMovingSound(this, "zombieplague2:rocket2", 1.2F, 24.0F);
        }
    }

    protected float getGravityVelocity() {
        return 0.03F;
    }

    public abstract int chargingTicks();

    public void onImpact(@Nullable Entity entityHit, @Nullable BlockHitResult blockHit) {
        if (!this.level().isClientSide) {
            this.explode();
        }
    }

    protected abstract void explode();

    public boolean isInGround() {
        return this.inGround;
    }

    @Nullable
    public LivingEntity getThrower() {
        if (this.thrower == null && this.ownerUuid != null && !this.ownerUuid.isEmpty()) {
            try {
                Player player = this.level().getPlayerByUUID(UUID.fromString(this.ownerUuid));
                if (player != null) {
                    this.thrower = player;
                }
            } catch (IllegalArgumentException ignored) {
            }
        }
        return this.thrower;
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        this.inGroundPos = new BlockPos(tag.getShort("xTile"), tag.getShort("yTile"), tag.getShort("zTile"));
        if (tag.contains("inBlock", 10)) {
            this.inGroundState = NbtUtils.readBlockState(this.level().holderLookup(Registries.BLOCK), tag.getCompound("inBlock"));
        }
        this.throwableShake = tag.getByte("shake") & 255;
        this.inGround = tag.getByte("inGround") == 1;
        this.ownerUuid = tag.getString("ownerUuid");
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        tag.putShort("xTile", (short) this.inGroundPos.getX());
        tag.putShort("yTile", (short) this.inGroundPos.getY());
        tag.putShort("zTile", (short) this.inGroundPos.getZ());
        tag.put("inBlock", NbtUtils.writeBlockState(this.inGroundState));
        tag.putByte("shake", (byte) this.throwableShake);
        tag.putByte("inGround", (byte) (this.inGround ? 1 : 0));
        if (this.thrower instanceof Player player) {
            this.ownerUuid = player.getStringUUID();
        }
        tag.putString("ownerUuid", this.ownerUuid == null ? "" : this.ownerUuid);
    }
}
