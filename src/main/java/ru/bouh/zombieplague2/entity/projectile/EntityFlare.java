package ru.bouh.zombieplague2.entity.projectile;

import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import ru.bouh.zombieplague2.registry.ZpEntities;
import ru.bouh.zombieplague2.registry.ZpParticles;
import ru.bouh.zombieplague2.registry.ZpSounds;
import ru.bouh.zombieplague2.utils.PluginUtils;
import ru.bouh.zombieplague2.utils.SoundUtils;

/**
 * 1.7.10 ru.BouH_.entity.projectile.EntityFlare: flare gun projectile: bounces off blocks and
 * entities (ricochet), burns entities for 10 damage + 10 s of fire, leaves a flame trail, fizzes
 * in water and after 600 ticks requests a supply airdrop when it climbed > 32 blocks into the sky
 * (airdrop flag for overworld/end dimensions, no fog — weather fog currentFogDepth <= 0.0F;
 * the airdrop toggle is ConfigZp.isAirdropEnabled from ZpConfig). The airdrop achievement is stage H.
 * Client flames/clouds are approximated with vanilla FLAME and the grey CUSTOM_CLOUD particle.
 */
public class EntityFlare extends EntityThrowableZPBase {
    public boolean canStartAirdrop;
    private double startY;

    public EntityFlare(EntityType<? extends EntityFlare> type, Level level) {
        super(type, level);
    }

    public EntityFlare(Level level, LivingEntity thrower, float speed, float inaccuracy) {
        super(ZpEntities.FLARE.get(), level);
        this.initFromThrower(thrower, speed, inaccuracy);
        this.startY = this.getY();
    }

    public void spawnParticles() {
        ru.bouh.zombieplague2.misc.ZpParticlePending.flareFlameScale = 7.0F;
        for (int i = 0; i < 2; i++) {
            this.level().addParticle(ZpParticles.FLARE_FLAME.get(),
                    this.getX(), this.getY(), this.getZ(), 0.0, 0.0, 0.0);
        }
    }

    public void spawnParticles2() {
        ru.bouh.zombieplague2.misc.ZpParticlePending.cloudRed = 0.9F;
        ru.bouh.zombieplague2.misc.ZpParticlePending.cloudGreen = 0.9F;
        ru.bouh.zombieplague2.misc.ZpParticlePending.cloudBlue = 0.9F;
        for (int i = 0; i < 4; i++) {
            ru.bouh.zombieplague2.misc.ZpParticlePending.cloudScale = 1.2F - this.random.nextFloat() * 0.4F;
            this.level().addParticle(ZpParticles.COLORED_CLOUD.get(), this.getX(), this.getY(), this.getZ(),
                    this.random.nextGaussian() * 0.03, this.random.nextGaussian() * 0.03, this.random.nextGaussian() * 0.03);
        }
    }

    public void playSound() {
        if (this.tickCount == 1 || this.tickCount % 25 == 0) {
            SoundUtils.playClientMovingSound(this, "zombieplague2:flare", 5.5F, 4.0F);
        }
    }

    @Override
    public void tick() {
        super.tick();
        if (!this.level().isClientSide && !this.canStartAirdrop
                && (this.level().dimension() == Level.OVERWORLD || this.level().dimension() == Level.END)
                && this.thrower != null
                && this.level().canSeeSky(BlockPos.containing(this.getX(), this.getY(), this.getZ()))
                && this.getY() - this.startY > 32.0) {
            this.canStartAirdrop = true;
        }
        if (this.tickCount >= 600) {
            if (!this.level().isClientSide && ru.bouh.zombieplague2.config.ZpConfig.isAirdropEnabled
                    && ru.bouh.zombieplague2.weather.base.WeatherHandler.instance.getWeatherFog().currentFogDepth <= 0.0F
                    && this.canStartAirdrop) {
                int x = (int) (this.getX() - 64.0 + this.random.nextInt(129));
                int z = (int) (this.getZ() - 64.0 + this.random.nextInt(129));
                int y = this.level().getHeight(Heightmap.Types.MOTION_BLOCKING, x, z);
                SoundEvent airdrop = ZpSounds.getByName("zombieplague2:airdrop");
                if (airdrop != null) {
                    this.level().playSound(null, x, y + 32, z, airdrop, SoundSource.PLAYERS, 16.0F, 1.0F);
                }
                if (this.getThrower() instanceof Player player) {
                    ru.bouh.zombieplague2.achievements.AchievementManager.instance.triggerAchievement(
                            ru.bouh.zombieplague2.achievements.AchievementManager.instance.airdrop, player);
                }
                if (!PluginUtils.isInPrivate2(this.level(), x, y, z)) {
                    EntityFlare2 flare2 = new EntityFlare2(this.level(), x + 0.5F, 256.0, z + 0.5F);
                    this.level().addFreshEntity(flare2);
                }
            }
            this.discard();
        }
        if (this.level().isClientSide) {
            BlockPos pos = BlockPos.containing(this.getX(), this.getY() + 0.5, this.getZ());
            if (this.level().getFluidState(pos).is(FluidTags.WATER)) {
                if (this.tickCount == 1 || this.tickCount % 4 == 0) {
                    SoundUtils.playClientMovingSoundVanilla(this, SoundEvents.GENERIC_EXTINGUISH_FIRE, 0.6F, 1.0F);
                }
                this.spawnParticles2();
            }
            this.spawnParticles();
            this.playSound();
        }
    }

    @Override
    protected float getGravityVelocity() {
        return 0.01F;
    }

    @Override
    protected void onImpact(@Nullable Entity entityHit, @Nullable BlockHitResult blockHit) {
        Vec3 motion = this.getDeltaMovement();
        if (entityHit != null) {
            if (entityHit instanceof LivingEntity entity) {
                if (!this.level().isClientSide) {
                    entity.hurt(this.damageSources().thrown(this, this.getThrower()), 10.0F);
                    entity.setSecondsOnFire(10);
                }
            }
            if (this.tickCount >= 5) {
                if (this.level().isClientSide) {
                    SoundUtils.playClientSoundAt(this.getX(), this.getY(), this.getZ(), "zombieplague2:grenade_rico",
                            0.5F, 0.8F / (this.random.nextFloat() * 0.2F + 0.4F));
                }
                this.setDeltaMovement(-motion.x * 0.1F, motion.y * 0.1F, -motion.z * 0.1F);
            }
        } else if (blockHit != null) {
            Vec3 posVec = this.position();
            Vec3 hitVec = blockHit.getLocation();
            double preX = hitVec.x - posVec.x;
            double preY = hitVec.y - posVec.y;
            double preZ = hitVec.z - posVec.z;
            double postX = motion.x - preX;
            double postY = motion.y - preY;
            double postZ = motion.z - preZ;
            Direction dir = blockHit.getDirection();
            if (dir == Direction.DOWN || dir == Direction.UP) {
                postY = -postY;
            } else if (dir == Direction.NORTH || dir == Direction.SOUTH) {
                postZ = -postZ;
            } else {
                postX = -postX;
            }
            double motLen = motion.length();
            double postLen = Math.sqrt(postX * postX + postY * postY + postZ * postZ);
            double lambda = motion.lengthSqr() < 1.0E-9 || motLen == 0.0 ? 1.0 : postLen / motLen;
            double scale = motion.lengthSqr() > 0.1 ? 0.225 : 0.0;
            postX *= scale;
            postY *= scale;
            postZ *= scale;
            if (motion.lengthSqr() > 0.01) {
                // 1.7.10 Entity.playSound (client-side).
                SoundUtils.playClientSoundAt(this.getX(), this.getY(), this.getZ(), "zombieplague2:grenade_rico",
                        0.5F, 0.8F / (this.random.nextFloat() * 0.2F + 0.4F));
            }
            this.setDeltaMovement(postX / lambda, postY / lambda, postZ / lambda);
        }
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        this.startY = tag.getDouble("startY");
        this.canStartAirdrop = tag.getBoolean("canStartAirdrop");
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putDouble("startY", this.startY);
        tag.putBoolean("canStartAirdrop", this.canStartAirdrop);
    }
}
