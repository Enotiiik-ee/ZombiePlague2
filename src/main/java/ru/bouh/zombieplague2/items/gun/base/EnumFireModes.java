package ru.bouh.zombieplague2.items.gun.base;

import java.util.HashMap;
import java.util.Map;
import net.minecraft.network.chat.Component;

/**
 * 1.7.10 EnumFireModes: firing modes of a weapon (SAFE/SEMI/AUTO/LAUNCHER).
 * The translation key matches the original "weapon.fireMode.<name>".
 */
public enum EnumFireModes {
    SAFE("safe", 0),
    SEMI("semi", 1),
    AUTO("auto", 2),
    LAUNCHER("launcher", 3);

    private static final Map<Integer, EnumFireModes> EFMMap = new HashMap<>();
    private final String name;
    private final int id;

    EnumFireModes(String name, int id) {
        this.name = name;
        this.id = id;
    }

    public static EnumFireModes getEnumFireMode(int id) {
        return EFMMap.get(id);
    }

    @Override
    public String toString() {
        return name;
    }

    public int getId() {
        return id;
    }

    public Component getTranslation() {
        return Component.translatable("weapon.fireMode." + name);
    }

    static {
        for (EnumFireModes mode : values()) {
            EFMMap.put(mode.getId(), mode);
        }
    }
}
