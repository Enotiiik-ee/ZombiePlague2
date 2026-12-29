package ru.bouh.zombieplague2.items.gun.modules;

import ru.bouh.zombieplague2.items.gun.modules.base.EnumModule;
import ru.bouh.zombieplague2.items.gun.modules.base.ItemModule;

/**
 * 1.7.10 ItemLaser: under-barrel module, improves accuracy (negative inaccuracy modifier).
 */
public class ItemLaser extends ItemModule {

    public ItemLaser(int id, String name) {
        super(name, id, EnumModule.UNDERBARREL);
    }
}
