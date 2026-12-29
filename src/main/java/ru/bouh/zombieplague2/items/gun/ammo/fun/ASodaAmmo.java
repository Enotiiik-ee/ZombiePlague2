package ru.bouh.zombieplague2.items.gun.ammo.fun;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import ru.bouh.zombieplague2.items.gun.ammo.AAmmo;
import ru.bouh.zombieplague2.items.gun.base.AGunBase;
import ru.bouh.zombieplague2.items.gun.Shell;

/**
 * 1.7.10 ASodaAmmo: soda-gun ammunition (pinkish cloud on shot).
 * Client-side generateSmoke is ported with AGunBase.
 */
public class ASodaAmmo extends AAmmo {

    public ASodaAmmo(net.minecraft.world.item.Item item, Shell shell, float volume) {
        super(item, shell, volume);
    }

    @Override
    public float getVolume() {
        return super.getVolume();
    }
}
