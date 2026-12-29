package ru.bouh.zombieplague2.utils;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

/**
 * 1.7.10 ru.BouH_.utils.PluginUtils: soft integration with the external "gamerforea eventhelper"
 * plugin via reflection. Without that plugin (a 1.7.10 Bukkit-side library) every check returns
 * its default: damage allowed, blocks breakable, nothing is in a private region.
 */
public final class PluginUtils {
    private PluginUtils() {
    }

    public static boolean canDamage(Entity ent, Entity ent2) {
        return true;
    }

    public static boolean canBreak(Player player, int x, int y, int z) {
        return true;
    }

    public static boolean isInPrivate(Entity ent) {
        return false;
    }

    public static boolean isInPrivate2(Level world, int x, int y, int z) {
        return false;
    }
}
