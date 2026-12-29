package ru.bouh.zombieplague2.items.gun.modules.base;

import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import ru.bouh.zombieplague2.items.gun.ammo.AAmmo;
import ru.bouh.zombieplague2.items.gun.base.AGunBase;
import ru.bouh.zombieplague2.items.gun.modules.ItemForegrip;
import ru.bouh.zombieplague2.utils.SoundUtils;

/**
 * 1.7.10 ru.BouH_.items.gun.modules.base.ALauncherModuleBase: underbarrel grenade launcher base
 * (m203 / gp25). Extends ItemForegrip, so it occupies the UNDERBARREL slot, adds recoil modifiers
 * 0.05 / 0.05 / -0.05 and, while installed, enables the LAUNCHER fire mode on the gun.
 */
public abstract class ALauncherModuleBase extends ItemForegrip {
    private static final RandomSource RAND = RandomSource.create();
    private final String shootSound;
    private final String reloadSound;
    private final int maxAmmo;
    private final int shootCd;
    private final int reloadCd;
    private final AAmmo aAmmo;

    protected ALauncherModuleBase(int id, String name, String shootSound, String reloadSound,
                                  int shootCd, int reloadCd, AAmmo aAmmo, int maxAmmo) {
        this(id, name, shootSound, reloadSound, 0.05F, 0.05F, -0.05F, shootCd, reloadCd, aAmmo, maxAmmo);
    }

    protected ALauncherModuleBase(int id, String name, String shootSound, String reloadSound,
                                  float recoilHorizontalModifier, float recoilVerticalModifier, float stabilityModifier,
                                  int shootCd, int reloadCd, AAmmo aAmmo, int maxAmmo) {
        super(id, name);
        this.setRecoilHorizontalModifier(recoilHorizontalModifier);
        this.setRecoilVerticalModifier(recoilVerticalModifier);
        this.setStabilityModifier(stabilityModifier);
        this.shootSound = shootSound;
        this.reloadSound = reloadSound;
        this.maxAmmo = maxAmmo;
        this.shootCd = shootCd;
        this.reloadCd = reloadCd;
        this.aAmmo = aAmmo;
    }

    public abstract void shoot(AGunBase gun, ItemStack stack, Player player, float rotationPitch, float rotationYaw, boolean scoping);

    public abstract boolean reload(AGunBase gun, ItemStack stack, Player player, boolean unReloading);

    /** 1.7.10 playShootSound: local/server sound plus the far_s broadcast for other players. */
    public void playShootSound(Player player) {
        SoundUtils.playSound(player, "zombieplague2:" + this.getShootSound(), this.aAmmo.getVolume(), this.getScaledPitch(player));
        if (!player.level().isClientSide) {
            // 1.7.10: world.playSoundEffect(player, "zombieplague2:far_s", volume * 3.0F, pitch).
            SoundUtils.playSound(player, "zombieplague2:far_s", this.aAmmo.getVolume() * 3.0F, this.getScaledPitch(player));
        }
    }

    public void playReloadSound(Player player) {
        SoundUtils.playSound(player, "zombieplague2:" + this.getReloadSound(), 2.5F, this.getScaledPitch(player));
    }

    /** 1.7.10 getScaledPitch: 0 pitch in water or lava, otherwise 1.0..1.2. */
    public float getScaledPitch(Player player) {
        return !player.isInWater() && !player.isInLava() ? RAND.nextFloat() * 0.2F + 1.0F : 0.0F;
    }

    public String getShootSound() {
        return this.shootSound;
    }

    public String getReloadSound() {
        return this.reloadSound;
    }

    public int getMaxAmmo() {
        return this.maxAmmo;
    }

    public int getShootCd() {
        return this.shootCd;
    }

    public int getReloadCd() {
        return this.reloadCd;
    }

    public AAmmo getAAmmo() {
        return this.aAmmo;
    }

    public Item getAmmo() {
        return this.aAmmo.getItem();
    }
}
