package ru.bouh.zombieplague2.items.gun;

import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.loading.FMLEnvironment;
import ru.bouh.zombieplague2.items.gun.ammo.AAmmo;
import ru.bouh.zombieplague2.registry.ZpSounds;

/**
 * 1.7.10 ru.BouH_.items.gun.ItemGauss: rifle that hurts its shooter for 5 (generic) with the electro
 * sound when shooting while in water or under the open sky. Client muzzle flash is disabled.
 */
public class ItemGauss extends ItemRifle {
    public ItemGauss(
            Properties properties,
            String name,
            String shootSound,
            String reloadSound,
            int ammo,
            int cdReload,
            int damage,
            int cdShoot,
            int maxDistance,
            int effectiveDistance,
            float recoilVertical,
            float recoilHorizontal,
            float inaccuracy,
            float inaccuracyInAim,
            float addInaccuracyStep,
            float maxAddInaccuracy,
            float jamChance,
            boolean shouldDropShell,
            boolean isAutomatic,
            AAmmo ammoItem
    ) {
        super(properties, name, shootSound, reloadSound, ammo, cdReload, damage, cdShoot, maxDistance,
                effectiveDistance, recoilVertical, recoilHorizontal, inaccuracy, inaccuracyInAim,
                addInaccuracyStep, maxAddInaccuracy, jamChance, shouldDropShell, isAutomatic, ammoItem);
        if (FMLEnvironment.dist == Dist.CLIENT) {
            this.disableMuzzleFlash();
        }
    }

    @Override
    public void makeShot(Player player, float rotationPitch, float rotationYaw, boolean scoping) {
        if (player.isEyeInFluid(net.minecraft.tags.FluidTags.WATER)
                || player.level().canSeeSky(new BlockPos(Mth.floor(player.getX()),
                Mth.floor(player.getY() + player.getBbHeight()), Mth.floor(player.getZ())))) {
            player.hurt(player.damageSources().generic(), 5.0F);
            player.level().playSound(null, player.getX(), player.getY(), player.getZ(), ZpSounds.ELECTRO.get(),
                    SoundSource.PLAYERS, 1.0F, 0.9F + player.getRandom().nextFloat() * 0.1F);
        }
        GunShot.single(this, player, rotationPitch, rotationYaw, scoping);
    }

    @Override
    public boolean isSilenced(ItemStack stack) {
        return super.isSilenced(stack);
    }
}
