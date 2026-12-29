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
import net.minecraft.world.entity.decoration.HangingEntity;
import net.minecraft.world.entity.LivingEntity;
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

/**
 * 1.7.10 ru.BouH_.entity.projectile.EntityThrowableZPBase: thrown grenades and their base
 * (0.2 x 0.2, drag 0.99, gravity, 1200 in-ground ticks, impact on blocks at collision shape and
 * on pickable entities with a 0.3 box, owner delayed 5 air ticks). 1.20.1 rewrite on Entity:
 * level.clip instead of rayTraceBlocks, AABB.clip instead of AABB.calculateIntercept,
 * NbtUtils block state instead of numeric block ids, player UUID instead of player name.
 */
public abstract class EntityThrowableZPBase extends Entity {
    public int throwableShake;
    protected boolean inGround;
    protected BlockPos inGroundPos = BlockPos.ZERO;
    protected BlockState inGroundState = Blocks.AIR.defaultBlockState();
    @Nullable
    protected LivingEntity thrower;
    @Nullable
    protected String ownerUuid;
    protected int ticksInGround;
    protected int ticksInAir;

    protected EntityThrowableZPBase(EntityType<? extends EntityThrowableZPBase> type, Level level) {
        super(type, level);
        this.setPos(this.getX(), this.getY(), this.getZ());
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

    /** 1.7.10 func_70088_a. */
    @Override
    protected void defineSynchedData() {
    }

    /** 1.7.10 func_70183_g. */
    protected float getGravityOffset() {
        return 0.0F;
    }

    /** 1.7.10 func_70186_c: normalise, add gaussian spread, scale by velocity, set rotation. */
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

    /** 1.7.10 func_70016_h: initial velocity packet from the server also sets the rotation. */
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

    /** 1.7.10 func_70056_a: position/rotation sync. */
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
        float prevYaw = this.getYRot();
        float prevPitch = this.getXRot();
        this.yRotO = prevYaw;
        this.xRotO = prevPitch;
        super.tick();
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
                // 1.7.10: onImpact may bounce the projectile (EntityFlare); the rest of the tick uses the new velocity.
                motion = this.getDeltaMovement();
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
        this.setDeltaMovement(motion.x * f2, motion.y * f2 - f3, motion.z * f2);
    }

    protected float getGravityVelocity() {
        return 0.03F;
    }

    protected abstract void onImpact(@Nullable Entity entityHit, @Nullable BlockHitResult blockHit);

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
