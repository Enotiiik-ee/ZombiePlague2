package ru.bouh.zombieplague2.items.gun.ammo;

import net.minecraft.world.item.Item;
import ru.bouh.zombieplague2.items.gun.Shell;

/**
 * 1.7.10 ACommonAmmo: common ammunition. Client-side generateSmoke is ported with AGunBase.
 */
public class ACommonAmmo extends AAmmo {

    public ACommonAmmo(Item item, Shell shell, float volume) {
        super(item, shell, volume);
    }

    @Override
    public float getVolume() {
        return super.getVolume();
    }
}
