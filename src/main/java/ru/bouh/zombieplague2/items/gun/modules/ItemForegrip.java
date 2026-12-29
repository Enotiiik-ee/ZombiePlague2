package ru.bouh.zombieplague2.items.gun.modules;

import ru.bouh.zombieplague2.items.gun.modules.base.EnumModule;
import ru.bouh.zombieplague2.items.gun.modules.base.ItemModule;

/**
 * 1.7.10 ItemForegrip: under-barrel module reducing recoil; base of the launcher modules.
 */
public class ItemForegrip extends ItemModule {

    public ItemForegrip(int id, String name) {
        super(name, id, EnumModule.UNDERBARREL);
    }
}
