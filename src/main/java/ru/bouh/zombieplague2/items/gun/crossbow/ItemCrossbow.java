package ru.bouh.zombieplague2.items.gun.crossbow;

import java.util.List;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.Arrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import ru.bouh.zombieplague2.items.gun.GunDescriptions;
import ru.bouh.zombieplague2.items.gun.ammo.AAmmo;
import ru.bouh.zombieplague2.items.gun.base.AGunBase;

/**
 * 1.7.10 ru.BouH_.items.gun.crossbow.ItemCrossbow: crossbow (GunType.CROSSBOW, 1 arrow, 40-tick
 * reload, 10-tick shot cd, recoil 0.1/0.1, jam chance 0, no repair recipes, no shoot achievement).
 * Fires a critical arrow with the "stronger" custom tag and the power / punch / flame / infinity
 * enchantment effects; 1.7.10 new EntityArrow(world, player, 2.6F) used velocity * 1.5 and
 * inaccuracy 1.0, so the 1.20.1 arrow is shot with 2.6F * 1.5F and 1.0F.
 */
public class ItemCrossbow extends AGunBase {
    public ItemCrossbow(Properties properties, String name, String shootSound, String reloadSound,
                        int cdReload, int cdShoot, float inaccuracy, float inaccuracyInAim, AAmmo ammoItem) {
        super(properties, name, shootSound, reloadSound, AGunBase.GunType.CROSSBOW, 1, cdReload, -1, cdShoot, -1, -1,
                0.1F, 0.1F, inaccuracy, inaccuracyInAim, 0.0F, 0.0F, 0.0F, false, false, ammoItem);
    }

    @Override
    protected void addRepair() {
    }

    @Override
    protected void triggerAchievement(Player entityPlayer) {
    }

    @Override
    public void makeShot(Player player, float rotationPitch, float rotationYaw, boolean scoping) {
        Arrow arrow = new Arrow(player.level(), player);
        ItemStack stack = player.getMainHandItem();
        arrow.setCritArrow(true);
        arrow.getPersistentData().putBoolean("stronger", true);
        int k = EnchantmentHelper.getItemEnchantmentLevel(Enchantments.POWER_ARROWS, stack);
        if (k > 0) {
            arrow.setBaseDamage(arrow.getBaseDamage() + k * 0.5 + 0.5);
        }
        int l = EnchantmentHelper.getItemEnchantmentLevel(Enchantments.PUNCH_ARROWS, stack);
        if (l > 0) {
            arrow.setKnockback(l);
        }
        if (EnchantmentHelper.getItemEnchantmentLevel(Enchantments.FLAMING_ARROWS, stack) > 0) {
            arrow.setSecondsOnFire(100);
        }
        if (EnchantmentHelper.getItemEnchantmentLevel(Enchantments.INFINITY_ARROWS, stack) > 0) {
            arrow.pickup = AbstractArrow.Pickup.CREATIVE_ONLY;
        }
        arrow.shootFromRotation(player, player.getXRot(), player.getYRot(), 0.0F, 2.6F * 1.5F, 1.0F);
        player.level().addFreshEntity(arrow);
    }

    @Override
    public boolean isBookEnchantable(ItemStack stack, ItemStack book) {
        return true;
    }

    @Override
    public int getEnchantmentValue() {
        return 1;
    }

    @Override
    public boolean makeReload(ItemStack stack, Player player, boolean unReloading) {
        CompoundTag gunTag = getGunTag(stack);
        if (!gunTag.getBoolean("isJammed")) {
            if (unReloading) {
                while (gunTag.getInt("ammo") > 0) {
                    if (!player.getInventory().add(new ItemStack(this.getAmmo())) && !player.level().isClientSide) {
                        player.drop(new ItemStack(this.getAmmo()), false);
                    }
                    gunTag.putInt("ammo", gunTag.getInt("ammo") - 1);
                }
            } else {
                while (gunTag.getInt("ammo") < this.getMaxAmmo()
                        && (EnchantmentHelper.getItemEnchantmentLevel(Enchantments.INFINITY_ARROWS, stack) > 0
                        || player.isCreative()
                        || this.consumeInventoryItem(player, this.getAmmo()))) {
                    gunTag.putInt("ammo", gunTag.getInt("ammo") + 1);
                }
            }
        }
        return true;
    }

    @Override
    public void gunFX(ItemStack stack, Player player, boolean dropShell) {
    }

    @Override
    public List<String> weaponDescriptionText(ItemStack stack) {
        return GunDescriptions.launcher(this, stack);
    }
}
