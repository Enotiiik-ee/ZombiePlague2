package ru.bouh.zombieplague2.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import ru.bouh.zombieplague2.blocks.ZpTacticalBlockEntity;
import ru.bouh.zombieplague2.fun.rockets.EntityIglaRocket;
import ru.bouh.zombieplague2.fun.rockets.EntityJavelinRocket;
import ru.bouh.zombieplague2.items.gun.base.AGunBase;
import ru.bouh.zombieplague2.items.gun.base.fun.ALauncherBase;
import ru.bouh.zombieplague2.registry.ZpParticles;
import ru.bouh.zombieplague2.registry.ZpSounds;

/**
 * Client-side packet handlers (kept apart so the common classes never load client-only types).
 */
@OnlyIn(Dist.CLIENT)
public final class ZpClientPacketHandlers {
    private ZpClientPacketHandlers() {
    }

    /** 1.7.10 PacketTacticBlockOwner.client: tile.setOwner(player.getDisplayName()). */
    public static void handleTacticBlockOwner(BlockPos pos) {
        LocalPlayer player = Minecraft.getInstance().player;
        ClientLevel level = Minecraft.getInstance().level;
        if (player == null || level == null) {
            return;
        }
        BlockEntity blockEntity = level.getBlockEntity(pos);
        if (blockEntity instanceof ZpTacticalBlockEntity tactical) {
            tactical.setOwner(player.getScoreboardName());
        }
    }

    /** 1.7.10 PacketShootingC.client: another player fired; the shot is replayed locally for FX. */
    public static void gunShootingC(int id, ItemStack stack) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || mc.player == null) {
            return;
        }
        Entity entity = mc.level.getEntity(id);
        if (entity instanceof Player pl && pl != mc.player && stack != null && !stack.isEmpty()
                && stack.hasTag() && stack.getItem() instanceof AGunBase gun) {
            gun.shoot(pl, stack, 0.0F, 0.0F, false);
        }
    }

    /** 1.7.10 PacketReloadingC.client. */
    public static void gunReloadingC(boolean unReloading, int id, ItemStack stack) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || mc.player == null) {
            return;
        }
        Entity entity = mc.level.getEntity(id);
        if (entity instanceof Player pl && pl != mc.player && stack != null && !stack.isEmpty()
                && stack.hasTag() && stack.getItem() instanceof AGunBase gun) {
            gun.reloadStart(stack, pl, unReloading);
        }
    }

    /** 1.7.10 PacketReloadFinishC.client. */
    public static void gunReloadFinishC(int id, ItemStack stack) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || mc.player == null) {
            return;
        }
        Entity entity = mc.level.getEntity(id);
        if (entity instanceof Player pl && pl != mc.player && stack != null && !stack.isEmpty()
                && stack.getItem() instanceof AGunBase gun) {
            gun.reloadFinish(stack, pl, true);
        }
    }

    /** 1.7.10 PacketResetGun.client. */
    public static void gunReset(int plId) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || mc.player == null) {
            return;
        }
        Entity entity = mc.level.getEntity(plId);
        if (entity instanceof Player pl && pl != mc.player) {
            AGunBase.resetPartiallyGun(pl);
        }
    }

    /** 1.7.10 PacketHitscanBlockC.client: bullet hit particles (particle subbatch) + tracer rendering. */
    public static void gunHitscanBlock(int plId, int blockX, int blockY, int blockZ, int side,
                                       double x, double y, double z, boolean flag) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) {
            return;
        }
        Entity entity = mc.level.getEntity(plId);
        if (entity instanceof Player shooter) {
            ZpClientGunFx.spawnBulletHitParticles(shooter, blockX, blockY, blockZ, x, y, z, side);
            ZpRenderTracer.register(new ZpRenderTracer(shooter, shooter.isLocalPlayer() || flag, x, y, z));
        }
    }

    /** 1.7.10 PacketHitscanEntC.client: blood particles (particle subbatch) + tracer rendering. */
    public static void gunHitscanEnt(int plId, int entId, boolean isHead, double x, double y, double z, boolean flag) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) {
            return;
        }
        Entity entity = mc.level.getEntity(plId);
        if (entity instanceof Player shooter) {
            Entity hit = mc.level.getEntity(entId);
            if (hit != null) {
                ZpClientGunFx.spawnBulletBlood(shooter, hit, isHead, x, y, z);
            }
            ZpRenderTracer.register(new ZpRenderTracer(shooter, shooter.isLocalPlayer() || flag, x, y, z));
        }
    }

    /** 1.7.10 PacketShootingLauncherC.client: another player fired a launcher (shot replay). */
    public static void gunShootingLauncherC(int id) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || mc.player == null) {
            return;
        }
        Entity entity = mc.level.getEntity(id);
        if (entity instanceof Player pl && pl != mc.player) {
            ItemStack stack = pl.getMainHandItem();
            if (!stack.isEmpty() && stack.hasTag() && stack.getItem() instanceof ALauncherBase gun) {
                gun.shoot2(pl, stack, null);
            }
        }
    }

    /** 1.7.10 PacketJavelinInfoC.client: sets the target entity on the javelin rocket. */
    public static void gunJavelinInfoC(int id, int entId) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) {
            return;
        }
        Entity entity = mc.level.getEntity(id);
        if (entity instanceof EntityJavelinRocket rocket) {
            rocket.setInfo(mc.level.getEntity(entId));
        }
    }

    /** 1.7.10 PacketTriggerAchievement.client: plays the achievement notification. */
    public static void achievementTrigger(int id) {
        LocalPlayer player = Minecraft.getInstance().player;
        if (player != null) {
            ru.bouh.zombieplague2.achievements.AchievementManager.instance.triggerAchievementClient(
                    ru.bouh.zombieplague2.achievements.AchievementManager.instance.findAchievementById(id), player);
        }
    }

    /** 1.7.10 PacketAddSkillPoints.client: addSkillPoints on the local player (chat + HUD notices). */
    public static void skillAddPoints(int skillId, int points) {
        LocalPlayer player = Minecraft.getInstance().player;
        if (player != null) {
            ru.bouh.zombieplague2.player.skills.SkillManager.instance.addSkillPoints(
                    ru.bouh.zombieplague2.player.skills.SkillManager.instance.findSkillById(skillId), player, points);
        }
    }

    /** 1.7.10 PacketSkillProgressData.client: sets the progress bar of the player entity. */
    public static void skillProgressData(int entityId, int skillId, float progress) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) {
            return;
        }
        Entity entity = mc.level.getEntity(entityId);
        if (entity instanceof Player pl) {
            ru.bouh.zombieplague2.player.PlayerMiscData.getPlayerData(pl).getSkillProgressProfiler().setProgress(
                    ru.bouh.zombieplague2.player.skills.SkillManager.instance.findSkillById(skillId), pl, progress);
        }
    }

    /** 1.7.10 PacketAchSkillData.client: flags + copies achievement and skill values to the entity. */
    public static void achSkillData(int entityId, net.minecraft.nbt.CompoundTag data,
                                    boolean skillsCrafts, boolean skillsProgression, boolean achievements) {
        ZpClientSkillState.skillsCrafts = skillsCrafts;
        ZpClientSkillState.skillsProgression = skillsProgression;
        ZpClientSkillState.achievementsEnabled = achievements;
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) {
            return;
        }
        Entity entity = mc.level.getEntity(entityId);
        if (entity instanceof Player pl) {
            for (ru.bouh.zombieplague2.achievements.AchievementZp achievementZp
                    : ru.bouh.zombieplague2.achievements.AchievementManager.instance.getAchievementZpList()) {
                if (data.contains(achievementZp.getNBT())) {
                    pl.getPersistentData().putByte(achievementZp.getNBT(), data.getByte(achievementZp.getNBT()));
                }
            }
            for (ru.bouh.zombieplague2.player.skills.Skill skill
                    : ru.bouh.zombieplague2.player.skills.SkillManager.instance.getSkillZpList()) {
                if (data.contains(skill.nbtKey())) {
                    pl.getPersistentData().putInt(skill.nbtKey(), data.getInt(skill.nbtKey()));
                }
            }
        }
    }

    /** 1.7.10 PacketDay.client: day counter and night7 switch for the client-side is7Night. */
    public static void worldDay(boolean server7NightEnabled, int day) {
        ZpClientWorldState.is7nightEnabled = server7NightEnabled;
        ZpClientWorldState.day = day;
    }

    /**
     * 1.7.10 PacketSound.client: 0 helicrash, 1 random horror 1..4, 2 random wizz 0..3,
     * 3 mono airdrop, 4 suspence, 5 seren. Ids 0/1/2/4/5 play through the wav ambient system
     * (audio/ALSoundZp + audio/AmbientSounds), which must have been initialised by its client tick.
     */
    public static void worldSound(int id) {
        if (id == 3) {
            ru.bouh.zombieplague2.utils.SoundUtils.playMonoSound("zombieplague2:airdrop");
            return;
        }
        ru.bouh.zombieplague2.audio.AmbientSounds sounds = ru.bouh.zombieplague2.audio.AmbientSounds.instance;
        if (!sounds.init) {
            return;
        }
        java.util.Random rand = java.util.concurrent.ThreadLocalRandom.current();
        switch (id) {
            case 0 -> sounds.helicrash.playSound();
            case 1 -> {
                switch (rand.nextInt(4)) {
                    case 0 -> sounds.the_horror1.playSound();
                    case 1 -> sounds.the_horror2.playSound();
                    case 2 -> sounds.the_horror3.playSound();
                    default -> sounds.the_horror4.playSound();
                }
            }
            case 2 -> sounds.wizz[rand.nextInt(4)].playSound();
            case 4 -> sounds.suspence.playSound();
            case 5 -> sounds.seren.playSound();
            default -> {
            }
        }
    }

    /** 1.7.10 PacketFogCheck.client: fog start/stop/set/clear on the live WeatherFog state. */
    public static void weatherFogCheck(boolean isStartedFog, boolean forceStart, float depth) {
        ru.bouh.zombieplague2.weather.base.WeatherFog weatherFog =
                ru.bouh.zombieplague2.weather.base.WeatherHandler.instance.getWeatherFog();
        if (isStartedFog) {
            if (forceStart) {
                weatherFog.setWeatherFog(depth);
            } else {
                weatherFog.startWeatherFog(depth);
            }
        } else if (forceStart) {
            weatherFog.clearWeatherFog();
        } else {
            weatherFog.stopWeatherFog();
        }
    }

    /** 1.7.10 PacketRainCheck.client: rain start/stop/set/clear on the live WeatherRain state. */
    public static void weatherRainCheck(boolean isStarted, boolean forceStart, float rainStrength, float cloudStrength) {
        ru.bouh.zombieplague2.weather.base.WeatherRain weatherRain =
                ru.bouh.zombieplague2.weather.base.WeatherHandler.instance.getWeatherRain();
        if (isStarted) {
            if (forceStart) {
                weatherRain.setWeatherRain(rainStrength, cloudStrength);
            } else {
                weatherRain.startWeatherRain(rainStrength, cloudStrength);
            }
        } else if (forceStart) {
            weatherRain.clearWeatherRain();
        } else {
            weatherRain.stopWeatherRain();
        }
    }

    /** 1.7.10 PacketIglaInfoC.client: sets the target entity on the igla rocket. */
    public static void gunIglaInfoC(int id, int entId) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) {
            return;
        }
        Entity entity = mc.level.getEntity(id);
        if (entity instanceof EntityIglaRocket rocket) {
            rocket.setInfo(mc.level.getEntity(entId));
        }
    }

    /**
     * 1.7.10 ParticleExplosion / ParticleExplosionThermobaric client: explosion and far sounds,
     * 10 * size colored cloud puffs and (fancy graphics, centre not in liquid) flame particles.
     */
    public static void particleExplosion(double x, double y, double z, double size, boolean thermobaric) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) {
            return;
        }
        float volume = (float) Math.min(size * (thermobaric ? 3.0 : 2.5), thermobaric ? 14.0 : 16.0);
        float far = Math.min(volume * 2.0F, thermobaric ? 24.0F : 32.0F);
        ZpClientSounds.playClientSoundAt(x, y, z, ZpSounds.EXPLOSION.get(), volume, 0.85F);
        ZpClientSounds.playClientSoundAt(x, y, z, ZpSounds.EXPLOSION_FAR.get(), far, 0.85F);
        net.minecraft.util.RandomSource rand = mc.level.random;
        ru.bouh.zombieplague2.misc.ZpParticlePending.cloudRed = 0.9F;
        ru.bouh.zombieplague2.misc.ZpParticlePending.cloudGreen = 0.85F;
        ru.bouh.zombieplague2.misc.ZpParticlePending.cloudBlue = 0.85F;
        for (int i = 0; i < 10.0 * size; i++) {
            ru.bouh.zombieplague2.misc.ZpParticlePending.cloudScale = Math.max((float) size * (0.25F + i * 0.002F), 2.0F);
            mc.level.addParticle(ZpParticles.COLORED_CLOUD.get(),
                    x + i * 0.1F * (gauss(rand) - gauss(rand)),
                    y + i * 0.1F * (gauss(rand) - gauss(rand)) + 0.5,
                    z + i * 0.1F * (gauss(rand) - gauss(rand)),
                    0.0, 0.0, 0.0);
        }
        boolean centreLiquid = mc.level.getBlockState(BlockPos.containing((int) x, (int) y, (int) z)).liquid();
        if (mc.options.graphicsMode().get() != net.minecraft.client.GraphicsStatus.FAST && !centreLiquid) {
            int count = (int) ((thermobaric ? 18.0 : 15.0) * size);
            float spread = thermobaric ? 0.2F : 0.15F;
            float base = thermobaric ? 1.6F : 1.0F;
            float minScale = thermobaric ? 10.0F : 8.0F;
            for (int i = 0; i < count; i++) {
                ru.bouh.zombieplague2.misc.ZpParticlePending.flameScale = Math.max((float) size * (base + i * 0.005F), minScale);
                mc.level.addParticle(ZpParticles.ZP_FLAME.get(),
                        x + i * spread * (gauss(rand) - gauss(rand)) * 0.1F,
                        y + i * spread * (gauss(rand) - gauss(rand)) * 0.1F + 0.5,
                        z + i * spread * (gauss(rand) - gauss(rand)) * 0.1F,
                        (gauss(rand) - gauss(rand)) * 0.1F,
                        (gauss(rand) - gauss(rand)) * 0.1F,
                        (gauss(rand) - gauss(rand)) * 0.1F);
            }
        }
    }

    /** 1.7.10 ParticleCloud client: count tinted cloud puffs at the block position with velocity/colour/scale. */
    public static void particleCloud(double x, double y, double z, double ox, double oy, double oz,
                                     float r, float g, float b, float scale, int count) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) {
            return;
        }
        ru.bouh.zombieplague2.misc.ZpParticlePending.cloudRed = r;
        ru.bouh.zombieplague2.misc.ZpParticlePending.cloudGreen = g;
        ru.bouh.zombieplague2.misc.ZpParticlePending.cloudBlue = b;
        ru.bouh.zombieplague2.misc.ZpParticlePending.cloudScale = scale;
        for (int i = 0; i < count; i++) {
            mc.level.addParticle(ZpParticles.COLORED_CLOUD.get(), x, y, z, ox, oy, oz);
        }
    }

    private static double gauss(net.minecraft.util.RandomSource rand) {
        return rand.nextGaussian();
    }

    /**
     * 1.7.10 ParticleSpark client: 16 sparks in front of the entity using its head pitch/yaw
     * (Mjolnir hit). Rotation vectors match Vec3.rotateAroundX / rotateAroundY.
     */
    public static void particleSpark(int entityId) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) {
            return;
        }
        Entity entity = mc.level.getEntity(entityId);
        if (entity == null) {
            return;
        }
        net.minecraft.util.RandomSource rand = mc.level.random;
        float pitch = -entity.getXRot() * (float) Math.PI / 180.0F;
        float yaw = -entity.getYHeadRot() * (float) Math.PI / 180.0F;
        for (int is = 0; is < 16; is++) {
            net.minecraft.world.phys.Vec3 vec3 = new net.minecraft.world.phys.Vec3(
                    (rand.nextFloat() - 0.5) * 0.1, Math.random() * 0.1 + 0.1, 0.0)
                    .xRot(pitch).yRot(yaw);
            net.minecraft.world.phys.Vec3 vec31 = new net.minecraft.world.phys.Vec3(
                    (rand.nextFloat() - 0.5) * 0.3, -rand.nextFloat() * 0.6 - 0.3, 0.6)
                    .xRot(pitch).yRot(yaw)
                    .add(entity.getX(), entity.getY() + entity.getEyeHeight(), entity.getZ());
            mc.level.addParticle(ZpParticles.SPARK.get(), vec31.x, vec31.y, vec31.z,
                    vec3.x, vec3.y + 0.1, vec3.z);
        }
    }

    /** 1.7.10 ParticleBlood2 client: 12 + rand(4) blood drops from the hurt living entity's eyes. */
    public static void particleBlood2(int entityId) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) {
            return;
        }
        Entity entity = mc.level.getEntity(entityId);
        if (entity == null) {
            return;
        }
        net.minecraft.util.RandomSource rand = mc.level.random;
        float pitch = -entity.getXRot() * (float) Math.PI / 180.0F;
        float yaw = -entity.getYHeadRot() * (float) Math.PI / 180.0F;
        for (int is = 0; is < 12 + rand.nextInt(4); is++) {
            net.minecraft.world.phys.Vec3 vec3 = new net.minecraft.world.phys.Vec3(
                    (rand.nextFloat() - 0.5) * 0.1, Math.random() * 0.1 + 0.1, 0.0)
                    .xRot(pitch).yRot(yaw);
            net.minecraft.world.phys.Vec3 vec31 = new net.minecraft.world.phys.Vec3(
                    (rand.nextFloat() - 0.5) * 0.3, -rand.nextFloat() * 0.6 - 0.3, 0.6)
                    .xRot(pitch).yRot(yaw)
                    .add(entity.getX(), entity.getY() + entity.getEyeHeight(), entity.getZ());
            mc.level.addParticle(ZpParticles.BLOOD.get(), vec31.x, vec31.y, vec31.z,
                    vec3.x, vec3.y + 0.05, vec3.z);
        }
    }

    /** 1.7.10 ParticleItemCrack client: renderBrokenItemStack(item) — item shreds around the entity. */
    public static void particleItemCrack(int entityId, ItemStack stack) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || stack.isEmpty()) {
            return;
        }
        Entity entity = mc.level.getEntity(entityId);
        if (entity == null) {
            return;
        }
        net.minecraft.util.RandomSource rand = mc.level.random;
        float pitch = -entity.getXRot() * (float) Math.PI / 180.0F;
        float yaw = -entity.getYHeadRot() * (float) Math.PI / 180.0F;
        net.minecraft.core.particles.ItemParticleOption option =
                new net.minecraft.core.particles.ItemParticleOption(net.minecraft.core.particles.ParticleTypes.ITEM, stack);
        for (int i = 0; i < 5; i++) {
            net.minecraft.world.phys.Vec3 vec3 = new net.minecraft.world.phys.Vec3(
                    (rand.nextFloat() - 0.5) * 0.1, Math.random() * 0.1 + 0.1, 0.0)
                    .xRot(pitch).yRot(yaw);
            net.minecraft.world.phys.Vec3 vec31 = new net.minecraft.world.phys.Vec3(
                    (rand.nextFloat() - 0.5) * 0.3, -rand.nextFloat() * 0.6 - 0.3, 0.6)
                    .xRot(pitch).yRot(yaw)
                    .add(entity.getX(), entity.getY() + entity.getEyeHeight(), entity.getZ());
            mc.level.addParticle(option, vec31.x, vec31.y, vec31.z, vec3.x, vec3.y, vec3.z);
        }
    }

    /**
     * 1.7.10 ParticleZombieBlockCrack client: 5 + rand(4) block crack puffs on exposed block faces
     * (top/bottom/north/south/east/west), using the vanilla block particle for the block state.
     */
    public static void particleZombieBlockCrack(int x, int y, int z) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) {
            return;
        }
        net.minecraft.util.RandomSource rand = mc.level.random;
        double newX = x + rand.nextFloat();
        double newY = y + rand.nextFloat();
        double newZ = z + rand.nextFloat();
        BlockPos pos = new BlockPos(x, y, z);
        for (int i = 0; i < 5 + rand.nextInt(4); i++) {
            net.minecraft.world.level.block.state.BlockState state = mc.level.getBlockState(pos);
            if (state.isAir()) {
                continue;
            }
            net.minecraft.core.particles.BlockParticleOption option =
                    new net.minecraft.core.particles.BlockParticleOption(net.minecraft.core.particles.ParticleTypes.BLOCK, state);
            for (net.minecraft.core.Direction dir : net.minecraft.core.Direction.values()) {
                BlockPos face = pos.relative(dir);
                if (!mc.level.getBlockState(face).isSolidRender(mc.level, face)) {
                    double px = dir == net.minecraft.core.Direction.EAST ? x + 1.1F
                            : (dir == net.minecraft.core.Direction.WEST ? x - 0.1F : newX);
                    double py = dir == net.minecraft.core.Direction.UP ? y + 1.1F
                            : (dir == net.minecraft.core.Direction.DOWN ? y - 0.1F : newY);
                    double pz = dir == net.minecraft.core.Direction.SOUTH ? z + 1.1F
                            : (dir == net.minecraft.core.Direction.NORTH ? z - 0.1F : newZ);
                    mc.level.addParticle(option, px, py, pz, 0.0, 0.0, 0.0);
                }
            }
        }
    }

    /** 1.7.10 ParticleBookExplode client: 10 explosion puffs around the bookshelf block. */
    public static void particleBookExplode(double x, double y, double z) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) {
            return;
        }
        net.minecraft.util.RandomSource rand = mc.level.random;
        for (int i = 0; i < 10; i++) {
            mc.level.addParticle(net.minecraft.core.particles.ParticleTypes.EXPLOSION,
                    x + rand.nextFloat(), y + rand.nextFloat(), z + rand.nextFloat(),
                    (rand.nextFloat() - rand.nextFloat()) * 0.2F, 0.2,
                    (rand.nextFloat() - rand.nextFloat()) * 0.2F);
        }
    }

    /** 1.7.10 PacketGuidedTarget client: the Kalibr guided missile receives its target. */
    public static void guidedTarget(int entityId, int x, int y, int z) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) {
            return;
        }
        Entity entity = mc.level.getEntity(entityId);
        if (entity instanceof ru.bouh.zombieplague2.fun.rockets.EntityKalibrGuidedRocket guided) {
            guided.applyTarget(x, y, z);
        }
    }

    /** 1.7.10 PacketHoly / PacketAcid client: add amount to a counter in the entity's persistent data. */
    public static void entityCounter(int entityId, String key, int amount) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) {
            return;
        }
        Entity entity = mc.level.getEntity(entityId);
        if (entity instanceof net.minecraft.world.entity.LivingEntity) {
            net.minecraft.nbt.CompoundTag data = entity.getPersistentData();
            data.putInt(key, data.getInt(key) + amount);
        }
    }

    /** 1.7.10 PacketLyingC.client: another player went lying / stood up (own state is set locally). */
    public static void lyingC(int entityId, boolean lying) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || mc.player == null) {
            return;
        }
        Entity entity = mc.level.getEntity(entityId);
        if (entity instanceof Player pl && pl != mc.player) {
            ru.bouh.zombieplague2.player.PlayerMiscData.getPlayerData(pl).setLying(lying);
            pl.refreshDimensions();
        }
    }

    /** 1.7.10 ParticleCowReloading client: 10 happy-villager particles at the cow (reload finished). */
    public static void particleCowReloading(double x, double y, double z) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) {
            return;
        }
        net.minecraft.util.RandomSource rand = mc.level.random;
        for (int i = 0; i < 10; i++) {
            double db0 = rand.nextGaussian() * 0.03;
            double db1 = rand.nextGaussian() * 0.03;
            double db2 = rand.nextGaussian() * 0.03;
            mc.level.addParticle(net.minecraft.core.particles.ParticleTypes.HAPPY_VILLAGER,
                    x + rand.nextFloat(), y + rand.nextFloat(), z + rand.nextFloat(), db0, db1, db2);
        }
    }
}
