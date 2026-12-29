package ru.bouh.zombieplague2.client;

import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import ru.bouh.zombieplague2.items.gun.base.AGunBase;
import ru.bouh.zombieplague2.items.gun.base.EnumFireModes;

/**
 * Client state of the 1.7.10 GunItemRender singleton that the common gun code reads:
 * isInScope() (scopingProgress >= 25), scopingProgress(), muzzleFlashTimer/Id and the recoil /
 * shake / reload / run / shutter animation state used by the first-person gun renderer.
 */
@OnlyIn(Dist.CLIENT)
public final class ZpGunRenderState {
    private static final RandomSource RAND = RandomSource.create();
    private static float scope, scopePrev;
    private static float reload, reloadPrev;
    private static float run, runPrev;
    private static float recoil, recoilPrev;
    private static float screenShake;
    private static float shutter, shutterPrev;
    private static int shakeStage = 1;
    private static float shakeMultiplier = 3.0F;
    private static boolean isScoping;
    private static boolean isPlayingShutterAnim;
    private static boolean isWatchingGun;
    private static boolean isReloading;
    private static boolean isRunning;
    private static int shootTimer;
    private static int ticksAfterScoping;
    public static int muzzleFlashTimer;
    public static int muzzleFlashId;

    private ZpGunRenderState() {
    }

    public static float scopingProgress() {
        return scope;
    }

    public static float getScope(float partial) {
        return scopePrev + (scope - scopePrev) * partial;
    }

    public static float getReload(float partial) {
        return reloadPrev + (reload - reloadPrev) * partial;
    }

    public static float getRun(float partial) {
        return runPrev + (run - runPrev) * partial;
    }

    public static float getRecoilInterp(float partial) {
        return recoilPrev + (recoil - recoilPrev) * partial;
    }

    public static float getShutter(float partial) {
        return shutterPrev + (shutter - shutterPrev) * partial;
    }

    public static boolean isInScope() {
        return scope >= 25.0F;
    }

    public static boolean isScoping() {
        return isScoping;
    }

    public static void setScope(float value) {
        scope = value;
    }

    public static int getTicksAfterScoping() {
        return ticksAfterScoping;
    }

    public static void setTicksAfterScoping(int value) {
        ticksAfterScoping = value;
    }

    public static void startScopeAnimation() {
        isScoping = true;
    }

    public static void stopScopeAnimation() {
        isScoping = false;
    }

    public static int getShootTimer() {
        return shootTimer;
    }

    public static float getRecoil() {
        return recoil;
    }

    public static float getScreenShake() {
        return screenShake;
    }

    public static void addShutterAnimation() {
        isPlayingShutterAnim = true;
    }

    public static void startShutterAnimation() {
        isPlayingShutterAnim = true;
    }

    public static void stopShutterAnimation() {
        isPlayingShutterAnim = false;
    }

    public static boolean isPlayingShutterAnim() {
        return isPlayingShutterAnim;
    }

    public static void startReloadAnimation() {
        isReloading = true;
    }

    public static void stopReloadAnimation() {
        isReloading = false;
    }

    public static void startWatchAnimation() {
        isWatchingGun = true;
    }

    public static void stopWatchAnimation() {
        isWatchingGun = false;
    }

    public static boolean isWatchingGun() {
        return isWatchingGun;
    }

    public static void startRunAnimation() {
        isRunning = true;
    }

    public static void stopRunAnimation() {
        isRunning = false;
    }

    /** 1.7.10: shootTimer = 40; recoil = strength. */
    public static void addRecoilAnimation(float strength) {
        shootTimer = 40;
        recoil = strength;
    }

    /** 1.7.10 GunItemRender.addShake. */
    public static void addShake(float strength) {
        strength *= shakeMultiplier;
        shakeMultiplier = Math.max(shakeMultiplier * 0.8F, 1.0F);
        screenShake = shakeStage * (Math.min(strength, 8.0F) + 0.5F) * 1.5F
                + (RAND.nextFloat() - RAND.nextFloat()) * 0.2F;
        shakeStage = (int) (shakeStage * -1.0F);
    }

    /** Per-tick animation update modeled on GunItemRender.onTick/renderItem state transitions. */
    public static void tick(LocalPlayer player, ItemStack stack) {
        scopePrev = scope;
        reloadPrev = reload;
        runPrev = run;
        recoilPrev = recoil;
        shutterPrev = shutter;
        if (!isScoping && ticksAfterScoping > 0) {
            ticksAfterScoping--;
        }
        if (muzzleFlashTimer > 0) {
            muzzleFlashTimer--;
        }
        if (shootTimer > 0) {
            shootTimer--;
        }
        recoil -= recoil * 0.25F;
        screenShake -= screenShake * 0.5F;

        if (stack.isEmpty() || !(stack.getItem() instanceof AGunBase gun)) {
            isScoping = false;
            scope = 0.0F;
            scopePrev = 0.0F;
            reload = 0.0F;
            reloadPrev = 0.0F;
            run = 0.0F;
            runPrev = 0.0F;
            shutter = 0.0F;
            shutterPrev = 0.0F;
            isReloading = false;
            isRunning = false;
            return;
        }

        isReloading = gun.isInReloadingAnim(player);
        if (isReloading) {
            reload = Math.min(reloadPrev + 5.0F, 25.0F);
        } else {
            reload = Math.max(reloadPrev - 5.0F, 0.0F);
        }
        if (isScoping) {
            scope = Math.min(scopePrev + 8.0F, 25.0F);
        } else if (ticksAfterScoping == 0) {
            scope = Math.max(scopePrev - 8.0F, 0.0F);
        }

        if (!isWatchingGun) {
            if (!isRunning && !isReloading && gun.getCurrentFireMode(stack) == EnumFireModes.LAUNCHER) {
                shutter = Math.min(shutterPrev + 5.0F, 18.0F);
            } else if (isPlayingShutterAnim) {
                if (shutter < 20.0F) {
                    shutter = shutterPrev + 6.0F;
                } else {
                    stopShutterAnimation();
                }
            } else {
                shutter = Math.max(shutterPrev - 6.0F, 0.0F);
            }
        }

        if (shootTimer == 0) {
            if (!isReloading) {
                if ((player.isSprinting() || gun.isOnLadder(player)
                        || gun.getCurrentFireMode(stack) == EnumFireModes.SAFE)
                        && !isWatchingGun && !isScoping) {
                    isRunning = true;
                } else {
                    isRunning = false;
                }
            } else {
                isRunning = false;
                stopWatchAnimation();
            }
        } else {
            run = 0.0F;
            runPrev = 0.0F;
            isRunning = false;
            stopWatchAnimation();
        }
        if (isRunning) {
            run = Math.min(runPrev + 7.0F, 25.0F);
        } else {
            run = Math.max(runPrev - 12.0F, 0.0F);
        }
    }
}
