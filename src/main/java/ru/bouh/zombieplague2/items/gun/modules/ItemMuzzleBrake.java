package ru.bouh.zombieplague2.items.gun.modules;

import ru.bouh.zombieplague2.items.gun.modules.base.EnumModule;
import ru.bouh.zombieplague2.items.gun.modules.base.ItemModule;

/**
 * 1.7.10 ItemMuzzleBrake: barrel module reducing recoil in both axes (and slightly distance).
 */
public class ItemMuzzleBrake extends ItemModule {

    public ItemMuzzleBrake(int id, String name) {
        super(name, id, EnumModule.BARREL);
    }
}
