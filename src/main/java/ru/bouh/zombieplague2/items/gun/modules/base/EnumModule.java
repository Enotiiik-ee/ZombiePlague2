package ru.bouh.zombieplague2.items.gun.modules.base;

import java.util.HashMap;
import java.util.Map;
import net.minecraft.network.chat.Component;

/**
 * 1.7.10 EnumModule: module slot types of a weapon (SCOPE/BARREL/UNDERBARREL).
 * The NBT key inside the "zombieplague2" compound matches the original enum name.
 */
public enum EnumModule {
    SCOPE("scope"),
    BARREL("barrel"),
    UNDERBARREL("underbarrel");

    private static final Map<String, EnumModule> EMMap = new HashMap<>();
    private final String NBTName;

    EnumModule(String NBTName) {
        this.NBTName = NBTName;
    }

    public static EnumModule getEnumMod(String name) {
        return EMMap.get(name);
    }

    @Override
    public String toString() {
        return NBTName;
    }

    public Component getTranslation() {
        return Component.translatable("weapon.mod." + NBTName);
    }

    static {
        for (EnumModule module : values()) {
            EMMap.put(module.toString(), module);
        }
    }
}
