package ru.bouh.zombieplague2.client;

import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.client.particle.TextureSheetParticle;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.client.event.RegisterParticleProvidersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import ru.bouh.zombieplague2.ZombiePlague2Mod;
import ru.bouh.zombieplague2.registry.ZpParticles;
import ru.bouh.zombieplague2.registry.ZpSounds;

/**
 * Ports of the 1.7.10 client particles 1.20.1-style:
 * EntityParticleSpark, EntityParticleGunSmoke, EntityParticleCustomAmmoCloud and EntityParticleShell.
 * World size note: 1.7 particleScale is stored in quadSize directly (visual approximation only).
 * Shell colour/scale come through the pending* fields: the provider runs synchronously inside
 * ClientLevel.addParticle, so the values set right before the call are always consumed by it.
 */
@OnlyIn(Dist.CLIENT)
@Mod.EventBusSubscriber(modid = ZombiePlague2Mod.MODID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD)
public final class ZpClientParticles {
    static float pendingShellRed;
    static float pendingShellGreen;
    static float pendingShellBlue;
    static float pendingShellScale;
    static int pendingHoleX;
    static int pendingHoleY;
    static int pendingHoleZ;
    static int pendingHoleSide;

    private ZpClientParticles() {
    }

    @SubscribeEvent
    public static void registerProviders(RegisterParticleProvidersEvent event) {
        event.registerSpriteSet(ZpParticles.SPARK.get(),
                sprites -> (type, level, x, y, z, xd, yd, zd) -> new SparkParticle(level, x, y, z, xd, yd, zd, sprites));
        event.registerSpriteSet(ZpParticles.GUN_SMOKE.get(),
                sprites -> (type, level, x, y, z, xd, yd, zd) -> new SmokeParticle(level, x, y, z, xd, yd, zd, sprites, 0.0F, 0.0F, 0.0F, false));
        event.registerSpriteSet(ZpParticles.CUSTOM_CLOUD.get(),
                sprites -> (type, level, x, y, z, xd, yd, zd) -> new SmokeParticle(level, x, y, z, xd, yd, zd, sprites, 0.9F, 0.9F, 0.9F, true));
        event.registerSpriteSet(ZpParticles.SODA_CLOUD.get(),
                sprites -> (type, level, x, y, z, xd, yd, zd) -> new SmokeParticle(level, x, y, z, xd, yd, zd, sprites, 0.9F, 0.75F, 0.9F, true));
        event.registerSpriteSet(ZpParticles.SHELL.get(),
                sprites -> (type, level, x, y, z, xd, yd, zd) -> new ShellParticle(level, x, y, z, xd, yd, zd, sprites));
        event.registerSpriteSet(ZpParticles.BLOOD.get(),
                sprites -> (type, level, x, y, z, xd, yd, zd) -> new BloodParticle(level, x, y, z, xd, yd, zd, sprites));
        event.registerSpriteSet(ZpParticles.BLOOD_HEADSHOT.get(),
                sprites -> (type, level, x, y, z, xd, yd, zd) -> new BloodHeadshotParticle(level, x, y, z, xd, yd, zd, sprites));
        event.registerSpriteSet(ZpParticles.BULLET_SMOKE.get(),
                sprites -> (type, level, x, y, z, xd, yd, zd) -> new BulletSmokeParticle(level, x, y, z, xd, yd, zd, sprites));
        event.registerSpriteSet(ZpParticles.HOLE.get(),
                sprites -> (type, level, x, y, z, xd, yd, zd) -> new HoleParticle(level, x, y, z,
                        pendingHoleX, pendingHoleY, pendingHoleZ, pendingHoleSide, sprites));
        event.registerSpriteSet(ZpParticles.COLORED_CLOUD.get(),
                sprites -> (type, level, x, y, z, xd, yd, zd) -> new ColoredCloudParticle(level, x, y, z, xd, yd, zd, sprites));
        event.registerSpriteSet(ZpParticles.ZP_FLAME.get(),
                sprites -> (type, level, x, y, z, xd, yd, zd) -> new FlameParticle(level, x, y, z, xd, yd, zd, sprites));
        event.registerSpriteSet(ZpParticles.FLARE_FLAME.get(),
                sprites -> (type, level, x, y, z, xd, yd, zd) -> new FlareFlameParticle(level, x, y, z, sprites, false));
        event.registerSpriteSet(ZpParticles.FLARE_FLAME2.get(),
                sprites -> (type, level, x, y, z, xd, yd, zd) -> new FlareFlameParticle(level, x, y, z, sprites, true));
        event.registerSpriteSet(ZpParticles.SAND.get(),
                sprites -> (type, level, x, y, z, xd, yd, zd) -> new SandParticle(level, x, y, z, sprites));
    }

    static boolean inWater(ClientLevel level, double x, double y, double z) {
        return level.getFluidState(BlockPos.containing(x, y, z)).is(FluidTags.WATER);
    }

    static boolean insideOpaque(ClientLevel level, double x, double y, double z) {
        BlockPos pos = BlockPos.containing(x, y, z);
        BlockState state = level.getBlockState(pos);
        return !state.getCollisionShape(level, pos).isEmpty();
    }

    /** 1.7.10 EntityFX constructor: motion += (rand*2-1)*0.4, then scaled to (rand+rand+1)*0.15*0.4. */
    static void legacyVelocity(Particle p, RandomSource rand, double vx, double vy, double vz) {
        double mx = vx + (rand.nextFloat() * 2.0F - 1.0F) * 0.4F;
        double my = vy + (rand.nextFloat() * 2.0F - 1.0F) * 0.4F;
        double mz = vz + (rand.nextFloat() * 2.0F - 1.0F) * 0.4F;
        float f = (rand.nextFloat() + rand.nextFloat() + 1.0F) * 0.15F;
        float len = (float) Math.sqrt(mx * mx + my * my + mz * mz);
        if (len > 0.0F) {
            p.setParticleSpeed(mx / len * f * 0.4, my / len * f * 0.4, mz / len * f * 0.4);
        }
    }

    static void playLocalSound(double x, double y, double z, net.minecraft.sounds.SoundEvent sound, float volume, float pitch) {
        net.minecraft.client.Minecraft mc = net.minecraft.client.Minecraft.getInstance();
        if (mc.level != null && sound != null) {
            mc.level.playLocalSound(x, y, z, sound, net.minecraft.sounds.SoundSource.PLAYERS, volume, pitch, false);
        }
    }

    /** 1.7.10 EntityParticleSpark. */
    static final class SparkParticle extends TextureSheetParticle {
        SparkParticle(ClientLevel level, double x, double y, double z, double vx, double vy, double vz, SpriteSet sprites) {
            super(level, x, y, z);
            legacyVelocity(this, this.random, vx, vy, vz);
            this.setSize(0.01F, 0.01F);
            this.pickSprite(sprites);
            this.gravity = 1.0F;
            this.rCol = this.gCol = this.bCol = 1.0F;
            this.quadSize = 0.15F;
            this.lifetime = this.random.nextInt(6) + 12;
        }

        @Override
        public void tick() {
            this.xo = this.x;
            this.yo = this.y;
            this.zo = this.z;
            this.yd -= 0.02;
            if (this.age++ >= this.lifetime || inWater(this.level, this.x, this.y, this.z)) {
                this.remove();
            }
            this.move(this.xd, this.yd, this.zd);
            this.xd *= 0.9875;
            this.zd *= 0.9875;
            if (this.onGround || insideOpaque(this.level, this.x, this.y, this.z)) {
                this.xd *= 0.7;
                this.zd *= 0.7;
            }
            float f1 = (float) this.age / (float) this.lifetime;
            f1 *= f1;
            this.alpha = Math.min(2.0F - f1 * 2.0F, 1.0F);
        }

        @Override
        protected int getLightColor(float partialTicks) {
            return 0xF000F0;
        }

        @Override
        public ParticleRenderType getRenderType() {
            return ParticleRenderType.PARTICLE_SHEET_TRANSLUCENT;
        }
    }

    /**
     * 1.7.10 EntityParticleGunSmoke (cloud == false) and EntityParticleCustomAmmoCloud (cloud == true).
     * The frame animation uses the reversed sprite list: sprite 0 is the 1.7 frame 7.
     */
    static final class SmokeParticle extends TextureSheetParticle {
        private final SpriteSet sprites;

        SmokeParticle(ClientLevel level, double x, double y, double z, double vx, double vy, double vz,
                      SpriteSet sprites, float baseR, float baseG, float baseB, boolean cloud) {
            super(level, x, y, z);
            this.sprites = sprites;
            if (cloud) {
                this.xd = vx + (Math.random() * 2.0 - 1.0) * 0.05F;
                this.yd = vy + (Math.random() * 2.0 - 1.0) * 0.05F;
                this.zd = vz + (Math.random() * 2.0 - 1.0) * 0.05F;
                float rand = (float) (Math.random() * 0.3F);
                this.rCol = baseR - rand;
                this.gCol = baseG - rand;
                this.bCol = baseB - rand;
                this.quadSize = (float) (Math.random() * 0.5 + 3.0) * 0.4F;
                this.lifetime = this.random.nextInt(41) + 80;
            } else {
                this.xd = vx + (Math.random() * 2.0 - 1.0) * 0.125F;
                this.yd = vy + (Math.random() * 2.0 - 1.0) * 0.125F;
                this.zd = vz + (Math.random() * 2.0 - 1.0) * 0.125F;
                float cl = this.random.nextFloat() * 0.4F + 0.3F;
                this.rCol = cl;
                this.gCol = cl;
                this.bCol = cl;
                this.quadSize = this.random.nextFloat() * 2.0F + 0.5F;
                this.lifetime = 26;
            }
            this.setSpriteFromAge(sprites);
        }

        @Override
        public void tick() {
            this.xo = this.x;
            this.yo = this.y;
            this.zo = this.z;
            if (this.age++ >= this.lifetime) {
                this.remove();
            }
            this.setSpriteFromAge(this.sprites);
            if (this.quadSize > 1.5F) {
                // Custom cloud: slight lift and 0.95 drag, ground friction only.
                this.yd += 0.001;
                this.move(this.xd, this.yd, this.zd);
                this.xd *= 0.95;
                this.yd *= 0.95;
                this.zd *= 0.95;
                if (this.onGround) {
                    this.xd *= 0.7;
                    this.zd *= 0.7;
                }
            } else {
                this.move(this.xd, this.yd, this.zd);
                this.xd *= 0.97;
                this.yd *= 0.97;
                this.zd *= 0.97;
                if (this.onGround || insideOpaque(this.level, this.x, this.y, this.z)) {
                    this.yd *= 0.7;
                    this.xd *= 0.7;
                    this.zd *= 0.7;
                }
                float f1 = (float) this.age / (float) this.lifetime;
                f1 *= f1;
                this.alpha = Math.min(2.0F - f1 * 2.0F, 1.0F);
            }
        }

        @Override
        public ParticleRenderType getRenderType() {
            return ParticleRenderType.PARTICLE_SHEET_TRANSLUCENT;
        }
    }

    /**
     * 1.7.10 EntityParticleShell: 1800-tick ejected casing with gravity 0.6*0.03, ground bounce
     * and surface sounds. 1.7 block materials are replaced by sound type / solidity checks.
     */
    static final class ShellParticle extends TextureSheetParticle {
        private boolean collidedWithSurface;

        ShellParticle(ClientLevel level, double x, double y, double z, double vx, double vy, double vz, SpriteSet sprites) {
            super(level, x, y, z);
            legacyVelocity(this, this.random, vx, vy, vz);
            this.pickSprite(sprites);
            this.gravity = 0.6F;
            this.rCol = pendingShellRed;
            this.gCol = pendingShellGreen;
            this.bCol = pendingShellBlue;
            this.quadSize = pendingShellScale * 0.2F;
            this.lifetime = 1800;
        }

        @Override
        public void tick() {
            this.xo = this.x;
            this.yo = this.y;
            this.zo = this.z;
            if (this.age++ >= this.lifetime) {
                this.remove();
            }
            float fade = (float) this.age / (float) this.lifetime;
            fade *= fade;
            this.alpha = Math.min(2.0F - fade * 2.0F, 1.0F);
            this.yd -= 0.03 * this.gravity;
            this.move(this.xd, this.yd, this.zd);
            this.xd *= 0.98;
            this.zd *= 0.98;
            if (this.onGround || insideOpaque(this.level, this.x, this.y, this.z)) {
                if (!this.collidedWithSurface && this.yd == 0.0) {
                    BlockPos pos0 = BlockPos.containing(this.x, this.y, this.z);
                    BlockPos posBelow = BlockPos.containing(this.x, this.y - 0.5, this.z);
                    BlockState state0 = this.level.getBlockState(pos0);
                    BlockState below = this.level.getBlockState(posBelow);
                    if (state0.getSoundType() == SoundType.GLASS) {
                        playLocalSound(this.x, this.y, this.z, state0.getSoundType().getBreakSound(), 0.5F, 1.5F);
                    } else if (!below.isAir() && below.isSolidRender(this.level, posBelow)) {
                        float f = this.random.nextFloat();
                        this.yd += 0.1F + (1.0F - f) * 0.12F;
                        playLocalSound(this.x, this.y, this.z, ZpSounds.getByName("zombieplague2:shell_drop"), 0.5F, 0.5F + f);
                    } else if (!below.isAir()) {
                        playLocalSound(this.x, this.y, this.z, below.getSoundType().getBreakSound(), 0.5F, 1.25F);
                    }
                    this.collidedWithSurface = true;
                }
                this.xd *= 0.75;
                this.zd *= 0.75;
            }
        }

        @Override
        public ParticleRenderType getRenderType() {
            return ParticleRenderType.PARTICLE_SHEET_TRANSLUCENT;
        }
    }

    /** 1.7.10 EntityParticleBlood: dark drip with gravity 0.9*0.03. */
    static final class BloodParticle extends TextureSheetParticle {
        BloodParticle(ClientLevel level, double x, double y, double z, double vx, double vy, double vz, SpriteSet sprites) {
            super(level, x, y, z);
            legacyVelocity(this, this.random, vx, vy, vz);
            this.pickSprite(sprites);
            this.gravity = 0.9F;
            this.rCol = 0.85F;
            this.gCol = 0.75F;
            this.bCol = 0.75F;
            this.quadSize = (this.random.nextFloat() * 0.3F + 0.3F) * 0.2F;
            this.lifetime = this.random.nextInt(11) + 20;
        }

        @Override
        public void tick() {
            this.xo = this.x;
            this.yo = this.y;
            this.zo = this.z;
            if (this.age++ >= this.lifetime) {
                this.remove();
            }
            float fade = Mth.clamp((float) (this.lifetime - this.age) / 8.0F, 0.0F, 1.0F);
            this.alpha = fade;
            this.yd -= 0.03 * this.gravity;
            this.move(this.xd, this.yd, this.zd);
            this.xd *= 0.98;
            this.zd *= 0.98;
            if (this.onGround || insideOpaque(this.level, this.x, this.y, this.z)) {
                this.xd *= 0.7;
                this.zd *= 0.7;
            }
        }

        @Override
        public ParticleRenderType getRenderType() {
            return ParticleRenderType.PARTICLE_SHEET_TRANSLUCENT;
        }
    }

    /** 1.7.10 EntityParticleBloodHeadshot: red mist, raw velocities (no EntityFX scaling), 12 ticks. */
    static final class BloodHeadshotParticle extends TextureSheetParticle {
        private final SpriteSet sprites;

        BloodHeadshotParticle(ClientLevel level, double x, double y, double z, double vx, double vy, double vz, SpriteSet sprites) {
            super(level, x, y, z);
            this.sprites = sprites;
            this.setParticleSpeed(vx, vy, vz);
            this.rCol = 0.95F;
            this.gCol = 0.8F;
            this.bCol = 0.8F;
            this.quadSize = (this.random.nextFloat() * 4.0F + 1.0F) * 0.2F;
            this.lifetime = 12;
            this.setSpriteFromAge(sprites);
        }

        @Override
        public void tick() {
            this.xo = this.x;
            this.yo = this.y;
            this.zo = this.z;
            if (this.age++ >= this.lifetime) {
                this.remove();
            }
            this.setSpriteFromAge(this.sprites);
            this.move(this.xd, this.yd - 0.03, this.zd);
            this.xd *= 0.9;
            this.yd *= 0.95;
            this.zd *= 0.9;
            if (this.onGround || insideOpaque(this.level, this.x, this.y, this.z)) {
                this.yd *= 0.7;
                this.xd *= 0.7;
                this.zd *= 0.7;
            }
            float f1 = (float) this.age / (float) this.lifetime;
            f1 *= f1;
            this.alpha = Math.min(2.0F - f1 * 2.0F, 1.0F);
        }

        @Override
        public ParticleRenderType getRenderType() {
            return ParticleRenderType.PARTICLE_SHEET_TRANSLUCENT;
        }
    }

    /** 1.7.10 EntityParticleBulletSmoke: lingering impact smoke, lifetime rand(51)+120. */
    static final class BulletSmokeParticle extends TextureSheetParticle {
        private final SpriteSet sprites;

        BulletSmokeParticle(ClientLevel level, double x, double y, double z, double vx, double vy, double vz, SpriteSet sprites) {
            super(level, x, y, z);
            this.sprites = sprites;
            this.xd = vx + (Math.random() * 2.0 - 1.0) * 0.05F;
            this.yd = vy + (Math.random() * 2.0 - 1.0) * 0.05F;
            this.zd = vz + (Math.random() * 2.0 - 1.0) * 0.05F;
            float cl = this.random.nextFloat() * 0.3F + 0.2F;
            this.rCol = cl;
            this.gCol = cl;
            this.bCol = cl;
            this.quadSize = this.random.nextFloat() * 2.0F;
            this.lifetime = this.random.nextInt(51) + 120;
            this.setSpriteFromAge(sprites);
        }

        @Override
        public void tick() {
            this.xo = this.x;
            this.yo = this.y;
            this.zo = this.z;
            if (this.age++ >= this.lifetime) {
                this.remove();
            }
            this.setSpriteFromAge(this.sprites);
            this.yd += 0.003F;
            this.move(this.xd, this.yd, this.zd);
            this.xd *= 0.96;
            this.yd *= 0.96;
            this.zd *= 0.96;
            if (this.onGround) {
                this.xd *= 0.7;
                this.zd *= 0.7;
            }
            float f1 = (float) this.age / (float) this.lifetime;
            f1 *= f1;
            this.alpha = Math.min(2.0F - f1 * 2.0F, 1.0F);
        }

        @Override
        public ParticleRenderType getRenderType() {
            return ParticleRenderType.PARTICLE_SHEET_TRANSLUCENT;
        }
    }

    /**
     * 1.7.10 EntityParticleHole: oriented 0.15 decal stuck to the hit block face for 1800 ticks,
     * removed when the block disappears, fading out near the end. Full-cube block bounds are
     * assumed (1.7 used block.getBlockBoundsMinX/MaxZ/MaxY; non-full blocks may be off slightly).
     * The block position/side come from the pendingHole* fields set right before addParticle.
     */
    static final class HoleParticle extends TextureSheetParticle {
        private static final java.util.concurrent.atomic.AtomicInteger NEXT_ID = new java.util.concurrent.atomic.AtomicInteger();
        private final BlockPos blockPos;
        private final int side;
        private final int decalId;
        private final SpriteSet sprites;

        HoleParticle(ClientLevel level, double x, double y, double z, int blockX, int blockY, int blockZ,
                     int side, SpriteSet sprites) {
            super(level, x, y, z);
            this.blockPos = new BlockPos(blockX, blockY, blockZ);
            this.side = side;
            this.sprites = sprites;
            this.decalId = NEXT_ID.getAndIncrement();
            this.pickSprite(sprites);
            this.xd = 0.0;
            this.yd = 0.0;
            this.zd = 0.0;
            this.lifetime = 1800;
            this.hasPhysics = false;
        }

        @Override
        public void tick() {
            if (this.age++ >= this.lifetime || this.level.getBlockState(this.blockPos).isAir()) {
                this.remove();
            }
            this.setSpriteFromAge(this.sprites);
        }

        @Override
        protected int getLightColor(float partialTicks) {
            int i = Mth.floor(this.x);
            int o = Mth.floor(this.y);
            int j = Mth.floor(this.z);
            switch (this.side) {
                case 0:
                    o--;
                    break;
                case 2:
                    j--;
                    break;
                case 4:
                    i--;
                    break;
                default:
                    break;
            }
            return net.minecraft.client.renderer.LevelRenderer.getLightColor(this.level, new BlockPos(i, o, j));
        }

        private static float snapEdge(float rel, float coord) {
            if (rel < -0.93F) {
                coord -= (0.03F - (1.0F + rel));
            } else if (rel > -0.03F) {
                coord += (0.03F + rel);
            }
            return coord;
        }

        @Override
        public void render(VertexConsumer vc, net.minecraft.client.Camera camera, float partialTicks) {
            net.minecraft.world.phys.Vec3 cam = camera.getPosition();
            float f9 = (float) (this.x - cam.x);
            float f10 = (float) (this.y - cam.y);
            float f11 = (float) (this.z - cam.z);
            float u0 = this.getU0();
            float u1 = this.getU1();
            float v0 = this.getV0();
            float v1 = this.getV1();
            float f8 = 0.15F;
            float mix = (float) ((this.decalId % 1000) * 1.0E-5 + 5.0E-5);
            float ft = (this.age + partialTicks) / (float) this.lifetime;
            ft *= ft;
            float a = Math.min(2.0F - ft * 2.0F, 1.0F);
            int light = this.getLightColor(partialTicks);
            double bx = this.blockPos.getX();
            double by = this.blockPos.getY();
            double bz = this.blockPos.getZ();
            switch (this.side) {
                case 0: {
                    f9 = snapEdge((float) Math.min(bx - this.x, 1.0), f9);
                    f11 = snapEdge((float) Math.min(bz + 1.0 - this.z, 1.0), f11);
                    quad(vc, f9 - f8, f10 - mix, f11 - f8, u0, v1, a, light);
                    quad(vc, f9 + f8, f10 - mix, f11 - f8, u0, v0, a, light);
                    quad(vc, f9 + f8, f10 - mix, f11 + f8, u1, v0, a, light);
                    quad(vc, f9 - f8, f10 - mix, f11 + f8, u1, v1, a, light);
                    break;
                }
                case 1: {
                    f9 = snapEdge((float) Math.min(bx - this.x, 1.0), f9);
                    f11 = snapEdge((float) Math.min(bz + 1.0 - this.z, 1.0), f11);
                    quad(vc, f9 - f8, f10 + mix, f11 + f8, u0, v1, a, light);
                    quad(vc, f9 + f8, f10 + mix, f11 + f8, u0, v0, a, light);
                    quad(vc, f9 + f8, f10 + mix, f11 - f8, u1, v0, a, light);
                    quad(vc, f9 - f8, f10 + mix, f11 - f8, u1, v1, a, light);
                    break;
                }
                case 2: {
                    f9 = snapEdge((float) Math.min(bx - this.x, 1.0), f9);
                    f10 = snapEdge((float) Math.min(by + 1.0 - this.y, 1.0), f10);
                    quad(vc, f9 - f8, f10 + f8, f11 - mix, u0, v1, a, light);
                    quad(vc, f9 + f8, f10 + f8, f11 - mix, u0, v0, a, light);
                    quad(vc, f9 + f8, f10 - f8, f11 - mix, u1, v0, a, light);
                    quad(vc, f9 - f8, f10 - f8, f11 - mix, u1, v1, a, light);
                    break;
                }
                case 3: {
                    f9 = snapEdge((float) Math.min(bx - this.x, 1.0), f9);
                    f10 = snapEdge((float) Math.min(by + 1.0 - this.y, 1.0), f10);
                    quad(vc, f9 - f8, f10 - f8, f11 + mix, u0, v1, a, light);
                    quad(vc, f9 + f8, f10 - f8, f11 + mix, u0, v0, a, light);
                    quad(vc, f9 + f8, f10 + f8, f11 + mix, u1, v0, a, light);
                    quad(vc, f9 - f8, f10 + f8, f11 + mix, u1, v1, a, light);
                    break;
                }
                case 4: {
                    f11 = snapEdge((float) Math.min(bz + 1.0 - this.z, 1.0), f11);
                    f10 = snapEdge((float) Math.min(by + 1.0 - this.y, 1.0), f10);
                    quad(vc, f9 - mix, f10 + f8, f11 + f8, u0, v1, a, light);
                    quad(vc, f9 - mix, f10 + f8, f11 - f8, u0, v0, a, light);
                    quad(vc, f9 - mix, f10 - f8, f11 - f8, u1, v0, a, light);
                    quad(vc, f9 - mix, f10 - f8, f11 + f8, u1, v1, a, light);
                    break;
                }
                case 5:
                default: {
                    f11 = snapEdge((float) Math.min(bz + 1.0 - this.z, 1.0), f11);
                    f10 = snapEdge((float) Math.min(by + 1.0 - this.y, 1.0), f10);
                    quad(vc, f9 + mix, f10 - f8, f11 + f8, u0, v1, a, light);
                    quad(vc, f9 + mix, f10 - f8, f11 - f8, u0, v0, a, light);
                    quad(vc, f9 + mix, f10 + f8, f11 - f8, u1, v0, a, light);
                    quad(vc, f9 + mix, f10 + f8, f11 + f8, u1, v1, a, light);
                    break;
                }
            }
        }

        private static void quad(VertexConsumer vc, float x, float y, float z, float u, float v, float a, int light) {
            vc.vertex(x, y, z).uv(u, v).color(1.0F, 1.0F, 1.0F, a).uv2(light).endVertex();
        }

        @Override
        public ParticleRenderType getRenderType() {
            return ParticleRenderType.PARTICLE_SHEET_TRANSLUCENT;
        }
    }

    /**
     * 1.7.10 EntityParticleColoredCloud (explosion smoke and ParticleCloud fluid clouds).
     * 1.7 render uses half-size 0.1 * particleScale; 1.20.1 SingleQuadParticle corners sit at
     * +/-quadSize, so quadSize = 0.1 * the 1.7 scale keeps the 1.7 world size.
     * Colour/scale come from the ZpParticlePending fields set right before addParticle.
     */
    static final class ColoredCloudParticle extends TextureSheetParticle {
        private final SpriteSet sprites;

        ColoredCloudParticle(ClientLevel level, double x, double y, double z, double vx, double vy, double vz, SpriteSet sprites) {
            super(level, x, y, z);
            this.sprites = sprites;
            this.xd = vx + (Math.random() * 2.0 - 1.0) * 0.1F;
            this.yd = vy + (Math.random() * 2.0 - 1.0) * 0.1F;
            this.zd = vz + (Math.random() * 2.0 - 1.0) * 0.1F;
            float rand = (float) (Math.random() * 0.3F);
            this.rCol = ru.bouh.zombieplague2.misc.ZpParticlePending.cloudRed - rand;
            this.gCol = ru.bouh.zombieplague2.misc.ZpParticlePending.cloudGreen - rand;
            this.bCol = ru.bouh.zombieplague2.misc.ZpParticlePending.cloudBlue - rand;
            this.quadSize = 0.1F * (float) (Math.random() * 0.5 + 3.0) * ru.bouh.zombieplague2.misc.ZpParticlePending.cloudScale;
            this.lifetime = this.random.nextInt(51) + 100;
            this.setSpriteFromAge(sprites);
        }

        @Override
        public void tick() {
            this.xo = this.x;
            this.yo = this.y;
            this.zo = this.z;
            if (this.age++ >= this.lifetime) {
                this.remove();
            }
            this.setSpriteFromAge(this.sprites);
            this.move(this.xd, this.yd, this.zd);
            this.xd *= 0.98;
            this.yd *= 0.98;
            this.zd *= 0.98;
            if (this.onGround) {
                this.xd *= 0.7;
                this.zd *= 0.7;
            }
        }

        @Override
        public ParticleRenderType getRenderType() {
            return ParticleRenderType.PARTICLE_SHEET_TRANSLUCENT;
        }
    }

    /**
     * 1.7.10 EntityParticleFlame (explosion flame): full-bright, 1.7 half-size 0.1 * scale.
     * Colour animates green = 1 - ((age + partial) / lifetime)^2, blue = 1 - age * 0.08.
     */
    static final class FlameParticle extends TextureSheetParticle {
        private final SpriteSet sprites;

        FlameParticle(ClientLevel level, double x, double y, double z, double vx, double vy, double vz, SpriteSet sprites) {
            super(level, x, y, z);
            this.sprites = sprites;
            this.xd = vx + (Math.random() * 2.0 - 1.0) * 0.15F;
            this.yd = vy + (Math.random() * 2.0 - 1.0) * 0.15F;
            this.zd = vz + (Math.random() * 2.0 - 1.0) * 0.15F;
            this.rCol = 1.0F;
            this.gCol = 1.0F;
            this.bCol = 1.0F;
            this.quadSize = 0.1F * ru.bouh.zombieplague2.misc.ZpParticlePending.flameScale;
            this.lifetime = 20 + this.random.nextInt(6);
            this.setSpriteFromAge(sprites);
        }

        @Override
        public void tick() {
            this.xo = this.x;
            this.yo = this.y;
            this.zo = this.z;
            if (this.age++ >= this.lifetime) {
                this.remove();
            }
            this.setSpriteFromAge(this.sprites);
            float f1 = (float) this.age / (float) this.lifetime;
            f1 *= f1;
            this.gCol = Math.max(0.0F, 1.0F - f1);
            this.bCol = Math.max(0.0F, 1.0F - this.age * 0.08F);
            this.move(this.xd, this.yd, this.zd);
            this.xd *= 0.96;
            this.yd *= 0.96;
            this.zd *= 0.96;
            if (this.onGround) {
                this.xd *= 0.7;
                this.zd *= 0.7;
            }
        }

        @Override
        protected int getLightColor(float partialTicks) {
            return 0xF000F0;
        }

        @Override
        public ParticleRenderType getRenderType() {
            return ParticleRenderType.PARTICLE_SHEET_TRANSLUCENT;
        }
    }

    /**
     * 1.7.10 EntityParticleFlareFlame (flare projectile, red, scale 7.0 passed via pending field) and
     * EntityParticleFlareFlame2 (airdrop marker, blue, fixed scale 4.0). Both rise with yd 0.6,
     * drag 0.99, full-bright, 0.1 * scale half-size in 1.7.
     */
    static final class FlareFlameParticle extends TextureSheetParticle {
        private final SpriteSet sprites;

        FlareFlameParticle(ClientLevel level, double x, double y, double z, SpriteSet sprites, boolean blue) {
            super(level, x, y, z);
            this.sprites = sprites;
            if (blue) {
                this.xd = (Math.random() * 2.0 - 1.0) * 0.1F;
                this.yd = 0.6F + (Math.random() * 2.0 - 1.0) * 0.1F;
                this.zd = (Math.random() * 2.0 - 1.0) * 0.1F;
                this.rCol = 0.0F;
                this.gCol = 0.0F;
                this.bCol = 0.7F + this.random.nextFloat() * 0.3F;
                this.quadSize = 0.4F;
                this.lifetime = 80 + this.random.nextInt(12);
            } else {
                this.xd = (Math.random() * 2.0 - 1.0) * 0.15F;
                this.yd = 0.6F + (Math.random() * 2.0 - 1.0) * 0.15F;
                this.zd = (Math.random() * 2.0 - 1.0) * 0.15F;
                float r = 0.6F + this.random.nextFloat() * 0.4F;
                this.rCol = r;
                this.gCol = 0.0F;
                this.bCol = 0.0F;
                this.quadSize = 0.1F * ru.bouh.zombieplague2.misc.ZpParticlePending.flareFlameScale;
                this.lifetime = 60 + this.random.nextInt(12);
            }
            this.setSpriteFromAge(sprites);
        }

        @Override
        public void tick() {
            this.xo = this.x;
            this.yo = this.y;
            this.zo = this.z;
            if (this.age++ >= this.lifetime) {
                this.remove();
            }
            this.setSpriteFromAge(this.sprites);
            this.move(this.xd, this.yd, this.zd);
            this.xd *= 0.99;
            this.yd *= 0.99;
            this.zd *= 0.99;
            if (this.onGround) {
                this.xd *= 0.7;
                this.zd *= 0.7;
            }
        }

        @Override
        protected int getLightColor(float partialTicks) {
            return 0xF000F0;
        }

        @Override
        public ParticleRenderType getRenderType() {
            return ParticleRenderType.PARTICLE_SHEET_TRANSLUCENT;
        }
    }

    /**
     * 1.7.10 EntityParticleSand: sand storm speck, rgb (0.8, 0.8, 0.6), 15 ticks, gravity 0.001,
     * drag 0.96, speed (rand*2-1)*0.01. 1.7 half-size 0.1 * (rand + 0.3).
     */
    static final class SandParticle extends TextureSheetParticle {
        SandParticle(ClientLevel level, double x, double y, double z, SpriteSet sprites) {
            super(level, x, y, z);
            this.xd = (Math.random() * 2.0 - 1.0) * 0.01F;
            this.yd = (Math.random() * 2.0 - 1.0) * 0.01F;
            this.zd = (Math.random() * 2.0 - 1.0) * 0.01F;
            this.rCol = 0.8F;
            this.gCol = 0.8F;
            this.bCol = 0.6F;
            this.quadSize = 0.1F * (this.random.nextFloat() + 0.3F);
            this.lifetime = 15;
            this.pickSprite(sprites);
        }

        @Override
        public void tick() {
            this.xo = this.x;
            this.yo = this.y;
            this.zo = this.z;
            if (this.age++ >= this.lifetime) {
                this.remove();
            }
            this.yd += 0.001F;
            this.move(this.xd, this.yd, this.zd);
            this.xd *= 0.96F;
            this.yd *= 0.96F;
            this.zd *= 0.96F;
            if (this.onGround || inWater(this.level, this.x, this.y, this.z)) {
                this.yd *= 0.7F;
                this.xd *= 0.7F;
                this.zd *= 0.7F;
            }
        }

        @Override
        public ParticleRenderType getRenderType() {
            return ParticleRenderType.PARTICLE_SHEET_TRANSLUCENT;
        }
    }
}
