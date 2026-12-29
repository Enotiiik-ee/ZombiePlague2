package ru.bouh.zombieplague2.items.gun.modules;

import ru.bouh.zombieplague2.items.gun.modules.base.EnumModule;
import ru.bouh.zombieplague2.items.gun.modules.base.ItemModule;

/**
 * 1.7.10 ItemFlashSuppressor: barrel module, reduces horizontal recoil and hides smoke/muzzle flash.
 */
public class ItemFlashSuppressor extends ItemModule {

    public ItemFlashSuppressor(int id, String name) {
        super(name, id, EnumModule.BARREL);
    }
}
