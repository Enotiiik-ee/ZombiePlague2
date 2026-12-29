package ru.bouh.zombieplague2.items.gun.modules;

import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import ru.bouh.zombieplague2.entity.projectile.EntityGrenade40;
import ru.bouh.zombieplague2.items.gun.ammo.AAmmo;
import ru.bouh.zombieplague2.items.gun.base.AGunBase;
import ru.bouh.zombieplague2.items.gun.modules.base.ALauncherModuleBase;

/**
 * 1.7.10 ItemM203: M203 underbarrel grenade launcher (fires EntityGrenade40, 1 round in metaAmmo).
 */
public class ItemM203 extends ALauncherModuleBase {
    public ItemM203(int id, String name, String shootSound, String reloadSound,
                    int shootCd, int reloadCd, AAmmo aAmmo, int maxAmmo) {
        super(id, name, shootSound, reloadSound, shootCd, reloadCd, aAmmo, maxAmmo);
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        super.appendHoverText(stack, level, tooltip, flag);
        tooltip.add(Component.literal(ChatFormatting.GREEN
                + Component.translatable("modifiers.description.grenade_launcher").getString()
                + " " + new ItemStack(this.getAmmo()).getHoverName().getString()));
    }

    @Override
    public void shoot(AGunBase gun, ItemStack stack, Player player, float rotationPitch, float rotationYaw, boolean scoping) {
        player.getPersistentData().putInt("cdShoot", this.getShootCd());
        this.playShootSound(player);
        if (!player.level().isClientSide) {
            float inaccuracy = scoping ? 1.0F : 2.0F;
            EntityGrenade40 grenade = new EntityGrenade40(player.level(), player, 2.0F, inaccuracy);
            player.level().addFreshEntity(grenade);
        } else {
            if (player.isLocalPlayer()) {
                gun.addRecoil(3.0F, 3.0F);
            }
            this.getAAmmo().generateSmoke(player, stack, gun, 18);
        }
    }

    @Override
    public boolean reload(AGunBase gun, ItemStack stack, Player player, boolean unReloading) {
        CompoundTag gunTag = AGunBase.getGunTag(stack);
        if (unReloading) {
            while (gunTag.getInt("metaAmmo") > 0) {
                if (!player.getInventory().add(new ItemStack(this.getAmmo()))) {
                    player.drop(new ItemStack(this.getAmmo()), false, false);
                }
                gunTag.putInt("metaAmmo", gunTag.getInt("metaAmmo") - 1);
            }
        } else if (!gunTag.getBoolean("isJammed")) {
            while (gunTag.getInt("metaAmmo") < this.getMaxAmmo()
                    && (player.isCreative() || player.getInventory().items.stream().anyMatch(s -> s.is(this.getAmmo())))) {
                gunTag.putInt("metaAmmo", gunTag.getInt("metaAmmo") + 1);
            }
        }
        return true;
    }
}
