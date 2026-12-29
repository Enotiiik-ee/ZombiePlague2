package ru.bouh.zombieplague2.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import ru.bouh.zombieplague2.items.gun.Shell;
import ru.bouh.zombieplague2.items.gun.ammo.AAmmo;
import ru.bouh.zombieplague2.items.gun.ammo.ACommonAmmo;
import ru.bouh.zombieplague2.items.gun.ammo.ACustomAmmo;
import ru.bouh.zombieplague2.items.gun.ammo.AGaussAmmo;
import ru.bouh.zombieplague2.items.gun.ammo.fun.ASodaAmmo;
import ru.bouh.zombieplague2.items.gun.base.AGunBase;
import ru.bouh.zombieplague2.player.PlayerMiscData;
import ru.bouh.zombieplague2.registry.ZpParticles;

/** Client-side gun FX helpers (AGunBase and AAmmo delegate here through DistExecutor). */
@OnlyIn(Dist.CLIENT)
public final class ZpClientGunFx {
    private static final RandomSource RAND = RandomSource.create();

    private ZpClientGunFx() {
    }

    /** 1.7.10 gunFX local player branch: GunItemRender.instance.muzzleFlashTimer = 1; muzzleFlashId = rand.nextInt(6). */
    public static void localMuzzleFlash() {
        ZpGunRenderState.muzzleFlashTimer = 1;
        ZpGunRenderState.muzzleFlashId = RAND.nextInt(6);
    }

    /** 1.7.10 AGunBase.sparksFX: sparks from a worn gun (damage ratio >= 0.2). */
    public static void sparksFx(AGunBase gun, Player player, ItemStack stack) {
        ClientLevel level = Minecraft.getInstance().level;
        if (level == null) {
            return;
        }
        double i1 = (double) stack.getDamageValue() / (double) stack.getMaxDamage();
        if (i1 >= 0.2F && RAND.nextFloat() <= i1) {
            int max = RAND.nextInt((int) (i1 * 10.0)) + (int) (i1 * 5.0) + 1;
            Vec3 lookVec = player.getLookAngle();
            float f1 = gun.particleSmokePosMultiplier();
            double x = player.getX();
            double y = player.getY();
            if (!(player instanceof LocalPlayer)) {
                y = player.getY() + (player.getEyeHeight() - 0.22F);
            }
            double z = player.getZ();
            boolean local = player instanceof LocalPlayer;
            if (local) {
                double d1 = (70.0F - Minecraft.getInstance().options.fov().get()) * 0.0175;
                f1 = (float) (f1 + d1);
                y += d1 * 0.15F;
            }
            double posX = x + lookVec.x * f1;
            double posY = y + (lookVec.y - 0.16F) * f1;
            double posZ = z + lookVec.z * f1;
            if (local && !gun.isPlayerInOpticScope(stack)) {
                posX -= Mth.cos((float) (player.getYRot() / 180.0F * (float) Math.PI)) * 0.125F;
                posZ -= Mth.sin((float) (player.getYRot() / 180.0F * (float) Math.PI)) * 0.125F;
            }
            for (int i = 0; i < max; i++) {
                if (!player.isInWater()) {
                    float f = 0.2F + i * 0.2F;
                    level.addParticle(ZpParticles.SPARK.get(), posX, posY, posZ,
                            lookVec.x * 0.1F * f, lookVec.y * 0.1F * f, lookVec.z * 0.1F * f);
                }
            }
        }
    }

    /** 1.7.10 AGunBase.gunShellFX: ejects a casing particle in front of the weapon. */
    public static void gunShellFx(AGunBase gun, Player player, ItemStack stack) {
        ClientLevel level = Minecraft.getInstance().level;
        if (level == null) {
            return;
        }
        Shell shell = gun.getAAmmo().getShell();
        if (shell == null) {
            return;
        }
        Vec3 lookVec = player.getLookAngle();
        Vec3 vec31 = new Vec3(-0.35D, -0.2D, -0.1D);
        double yConst = -Mth.sin(0.5F * (player.getXRot() + 360.0F) / 360.0F * (float) Math.PI);
        vec31 = vec31.xRot(-player.getXRot() * (float) Math.PI / 180.0F);
        vec31 = vec31.yRot(-player.getYRot() * (float) Math.PI / 180.0F);
        vec31 = vec31.add(player.getX(), player.getBoundingBox().maxY - 0.1F + yConst * 0.15F, player.getZ());
        Vec3 vec3 = player.getLookAngle().add(512.0, -256.0, 0.0);
        vec3 = vec3.yRot((float) -Math.PI);
        vec3 = vec3.yRot(-player.getYRot() * (float) Math.PI / 180.0F);
        double f1;
        if (player instanceof LocalPlayer) {
            f1 = gun.particleShellPosMultiplier() + ZpGunRenderState.scopingProgress() * 0.005;
            f1 += (70.0F - Minecraft.getInstance().options.fov().get()) * 0.007;
        } else {
            f1 = gun.particleShellPosMultiplier();
        }
        double posX = vec31.x + lookVec.x * f1;
        double posY = vec31.y + lookVec.y * f1;
        double posZ = vec31.z + lookVec.z * f1;
        ZpClientParticles.pendingShellRed = shell.getRed();
        ZpClientParticles.pendingShellGreen = shell.getGreen();
        ZpClientParticles.pendingShellBlue = shell.getBlue();
        ZpClientParticles.pendingShellScale = shell.getScale();
        level.addParticle(ZpParticles.SHELL.get(), posX, posY, posZ,
                vec3.x + (RAND.nextFloat() - RAND.nextFloat()) * 200.0F,
                -vec3.y + (RAND.nextFloat() - RAND.nextFloat()) * 200.0F,
                vec3.z + (RAND.nextFloat() - RAND.nextFloat()) * 200.0F);
    }

    /**
     * 1.7.10 TraceUtils.getMouseOver(classToFind, look, distance, expand): picks the entity of the
     * given class under the crosshair (block occlusion considered, 0.1 * expand box inflation).
     */
    public static net.minecraft.world.entity.Entity pickMouseOver(Class<? extends net.minecraft.world.entity.Entity> classToFind,
                                                               float look, double distance, float expand) {
        net.minecraft.world.entity.Entity pointedEntity = null;
        if (Minecraft.getInstance().cameraEntity != null && Minecraft.getInstance().level != null) {
            net.minecraft.world.entity.Entity camera = Minecraft.getInstance().cameraEntity;
            net.minecraft.world.phys.HitResult rayTrace = camera.pick(distance, look, false);
            if (rayTrace.getType() == net.minecraft.world.phys.HitResult.Type.MISS) {
                rayTrace = null;
            }
            Vec3 positionVec = camera.getEyePosition(look);
            double distanceToVec3 = distance;
            if (rayTrace != null) {
                distanceToVec3 = rayTrace.getLocation().distanceTo(positionVec);
            }
            Vec3 lookVec = camera.getViewVector(look);
            Vec3 posDistVec = positionVec.add(lookVec.x * distance, lookVec.y * distance, lookVec.z * distance);
            double vecInsideDist = distanceToVec3;
            for (net.minecraft.world.entity.Entity entity : Minecraft.getInstance().level.entitiesForRendering()) {
                if (entity != Minecraft.getInstance().player && classToFind.isAssignableFrom(entity.getClass())) {
                    double borderSize = 0.1F * expand;
                    AABB expEntityBox = entity.getBoundingBox().inflate(borderSize);
                    java.util.Optional<Vec3> intercept = expEntityBox.clip(positionVec, posDistVec);
                    if (expEntityBox.contains(positionVec)) {
                        if (0.0 < vecInsideDist || vecInsideDist == 0.0) {
                            pointedEntity = entity;
                            vecInsideDist = 0.0;
                        }
                    } else if (intercept.isPresent()) {
                        double calcInterceptPosDist = positionVec.distanceTo(intercept.get());
                        if (calcInterceptPosDist < vecInsideDist || vecInsideDist == 0.0) {
                            if (entity != camera.getVehicle() || entity.canRiderInteract()) {
                                pointedEntity = entity;
                                vecInsideDist = calcInterceptPosDist;
                            } else if (vecInsideDist == 0.0) {
                                pointedEntity = entity;
                            }
                        }
                    }
                }
            }
            if (pointedEntity != null && (vecInsideDist < distanceToVec3 || rayTrace == null)) {
                return pointedEntity;
            }
        }
        return null;
    }

    /** 1.7.10 RegisterHit.calcRanFl. */
    public static float calcRanFl(float mul) {
        return (RAND.nextFloat() - RAND.nextFloat()) * mul;
    }

    /**
     * 1.7.10 RegisterHit.spawnBulletHitParticles: impact sparks (count by surface material),
     * 3 bullet smoke particles and 12 digging particles of the hit block (vanilla block particles).
     * The 1.7.10 EntityParticleHole decal needs a custom oriented quad renderer — renderer subbatch.
     */
    public static void spawnBulletHitParticles(Player player, int blockX, int blockY, int blockZ,
                                               double x, double y, double z, int side) {
        ClientLevel level = Minecraft.getInstance().level;
        if (level == null) {
            return;
        }
        BlockPos pos = new BlockPos(blockX, blockY, blockZ);
        BlockState state = level.getBlockState(pos);
        if (side >= 0 && state.getFluidState().isEmpty() && !state.isAir()) {
            Vec3 look = player.getLookAngle();
            SoundType type = state.getSoundType();
            int flashCount = type == SoundType.GRASS ? 3 + RAND.nextInt(4)
                    : (type == SoundType.STONE || type == SoundType.SAND ? 16 + RAND.nextInt(4) : 0);
            for (int i = 0; i < flashCount; i++) {
                level.addParticle(ZpParticles.SPARK.get(), x, y, z,
                        -look.x * 0.25, -look.y * 0.25, -look.z * 0.25);
            }
            for (int i = 0; i < 3; i++) {
                level.addParticle(ZpParticles.BULLET_SMOKE.get(), x, y, z,
                        -look.x * 0.02F, -look.y * 0.02F, -look.z * 0.02F);
            }
            for (int i = 0; i < 12; i++) {
                level.addParticle(new BlockParticleOption(ParticleTypes.BLOCK, state), x, y, z,
                        -look.x * 0.05F, -look.y * 0.1F, -look.z * 0.05F);
            }
            // 1.7.10: EntityParticleHole decal when the block is not in Tracer.ToBrake and is opaque (full cube).
            if (!ru.bouh.zombieplague2.items.gun.tracer.Tracer.isToBrake(state) && state.isSolidRender(level, pos)) {
                ZpClientParticles.pendingHoleX = blockX;
                ZpClientParticles.pendingHoleY = blockY;
                ZpClientParticles.pendingHoleZ = blockZ;
                ZpClientParticles.pendingHoleSide = side;
                level.addParticle(ZpParticles.HOLE.get(), x, y, z, 0.0, 0.0, 0.0);
            }
        }
    }

    /** 1.7.10 RegisterHit.spawnBulletBlood: headshot red mist + sound, or paired blood streams along the shot. */
    public static void spawnBulletBlood(Player player, Entity ent, boolean headShot, double x, double y, double z) {
        ClientLevel level = Minecraft.getInstance().level;
        if (level == null || ent == null) {
            return;
        }
        AABB box = ent.getBoundingBox();
        double getX = Mth.clamp(x, box.minX, box.maxX);
        double getZ = Mth.clamp(z, box.minZ, box.maxZ);
        if (headShot) {
            double hy = ent.getY() + ent.getEyeHeight() + 0.225F;
            ZpClientParticles.playLocalSound(getX, hy, getZ,
                    ru.bouh.zombieplague2.registry.ZpSounds.getByName(
                            "zombieplague2:" + (RAND.nextBoolean() ? "headshot2" : "headshot3")), 2.0F, 1.0F);
            for (int i = 0; i < 6; i++) {
                level.addParticle(ZpParticles.BLOOD.get(), getX, hy, getZ, 0.0, 1.3F, 0.0);
            }
            for (int i = 0; i < 5; i++) {
                level.addParticle(ZpParticles.BLOOD_HEADSHOT.get(), getX + calcRanFl(0.05F),
                        ent.getY() + ent.getEyeHeight() + 0.25, getZ + calcRanFl(0.05F),
                        calcRanFl(0.15F), calcRanFl(0.15F), calcRanFl(0.15F));
            }
        } else {
            Vec3 look = player.getLookAngle();
            for (int i = 0; i < 10; i++) {
                level.addParticle(ZpParticles.BLOOD.get(), getX, y, getZ, -look.x, -look.y, -look.z);
                level.addParticle(ZpParticles.BLOOD.get(), getX + look.x * 0.5, y + look.y * 0.5, getZ + look.z * 0.5,
                        look.x, look.y, look.z);
            }
        }
    }

    /** 1.7.10 AAmmo.generateSmoke implementations (common / custom / soda / gauss). */
    public static void ammoSmoke(AAmmo ammo, Player player, ItemStack stack, AGunBase gun, int count) {
        ClientLevel level = Minecraft.getInstance().level;
        if (level == null) {
            return;
        }
        Vec3 lookVec = player.getLookAngle();
        float f1 = gun.particleSmokePosMultiplier();
        double x = player.getX();
        double y = player.getY();
        if (!(player instanceof LocalPlayer)) {
            y = player.getY() + (player.getEyeHeight() - 0.22F);
        }
        double z = player.getZ();
        boolean local = player instanceof LocalPlayer;
        if (local) {
            double d1 = (70.0F - Minecraft.getInstance().options.fov().get()) * 0.0175;
            f1 = (float) (f1 + d1);
            y += d1 * 0.15F;
        }
        double posX = x + lookVec.x * f1;
        double posY = y + (lookVec.y - 0.16F) * f1;
        double posZ = z + lookVec.z * f1;
        if (local && !gun.isPlayerInOpticScope(stack)) {
            posX -= Mth.cos((float) (player.getYRot() / 180.0F * (float) Math.PI)) * 0.125F;
            posZ -= Mth.sin((float) (player.getYRot() / 180.0F * (float) Math.PI)) * 0.125F;
        }
        boolean water = player.isInWater();
        if (ammo instanceof AGaussAmmo) {
            for (int i = 0; i < 24; i++) {
                if (!water) {
                    float f = 0.2F + i * 0.2F;
                    level.addParticle(ZpParticles.SPARK.get(), posX, posY, posZ,
                            lookVec.x * 0.1F * f, lookVec.y * 0.1F * f, lookVec.z * 0.1F * f);
                }
            }
            return;
        }
        boolean custom = ammo instanceof ACustomAmmo || ammo instanceof ASodaAmmo;
        int total = custom ? count + 4 : count;
        for (int i = 0; i < total; i++) {
            if (water) {
                level.addParticle(ParticleTypes.BUBBLE, posX, posY, posZ,
                        lookVec.x * 0.75, lookVec.y * 0.75, lookVec.z * 0.75);
                if (ammo instanceof ACommonAmmo) {
                    level.addParticle(ParticleTypes.BUBBLE, posX, posY, posZ,
                            lookVec.x * 0.75, lookVec.y * 0.75, lookVec.z * 0.75);
                }
            } else if (custom) {
                float f = 0.3F + i * 0.5F;
                level.addParticle(ammo instanceof ASodaAmmo ? ZpParticles.SODA_CLOUD.get() : ZpParticles.CUSTOM_CLOUD.get(),
                        posX, posY, posZ, lookVec.x * 0.1F * f, lookVec.y * 0.1F * f, lookVec.z * 0.1F * f);
            } else {
                level.addParticle(ZpParticles.GUN_SMOKE.get(), posX, posY, posZ,
                        lookVec.x * 0.5, lookVec.y * 0.5, lookVec.z * 0.5);
            }
        }
    }

    /**
     * 1.7.10 AGunBase.addRecoil: kicks the camera by the recoil modifiers (mix from gun inaccuracy),
     * tilts the body (field_70726_aT), and feeds GunItemRender's recoil/shake animation state.
     */
    public static void addRecoil(AGunBase gun, float strengthHorizontal, float strengthVertical) {
        LocalPlayer player = Minecraft.getInstance().player;
        if (player == null) {
            return;
        }
        float mix = Math.max(1.0F - PlayerMiscData.getPlayerData(player).getGunInaccuracy() * 0.2F, 0.25F);
        strengthHorizontal *= gun.recoilHorizontalModifier(player, player.getMainHandItem());
        strengthVertical *= gun.recoilVerticalModifier(player, player.getMainHandItem());
        player.setYRot(player.getYRot() + strengthHorizontal * mix * (RAND.nextFloat() * 2.0F - 1.0F));
        player.setXRot(player.getXRot() - strengthVertical * mix);
        // 1.7.10 also tilts the body: player.field_70726_aT += strengthVertical * mix * 0.25F.
        // In 1.20.1 the matching field (LivingEntity.hurtDir) is protected, so the tilt is left
        // to the renderer subbatch (access transformer or renderer-side offset).
        float strength = Math.max(strengthHorizontal, strengthVertical) * 0.8F;
        ZpGunRenderState.addRecoilAnimation(Math.min(strength, 4.0F));
        ZpGunRenderState.addShake(strength);
    }
}
