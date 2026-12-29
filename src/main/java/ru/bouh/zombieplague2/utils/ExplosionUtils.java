package ru.bouh.zombieplague2.utils;

import javax.annotation.Nullable;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import ru.bouh.zombieplague2.misc.ExplosionThermobaricZp;
import ru.bouh.zombieplague2.misc.ExplosionZp;

/** 1.7.10 ExplosionUtils: creates and fires the mod's explosions. */
public final class ExplosionUtils {
    private ExplosionUtils() {
    }

    public static void makeExplosion(Level world, @Nullable Player player, Entity entity,
                                     double posX, double posY, double posZ, float scale,
                                     boolean isFlaming, boolean isSmoking, boolean doExplosionB) {
        ExplosionZp explosion = new ExplosionZp(world, player, entity, posX, posY + entity.getBbHeight() / 16.0F, posZ, scale);
        explosion.isFlaming = isFlaming;
        explosion.isSmoking = isSmoking;
        explosion.explode();
    }

    public static void makeExplosionThermobaric(Level world, @Nullable Player player, Entity entity,
                                                double posX, double posY, double posZ, float scale,
                                                boolean doExplosionB) {
        ExplosionThermobaricZp explosion = new ExplosionThermobaricZp(world, player, entity, posX, posY + entity.getBbHeight() / 16.0F, posZ, scale);
        explosion.isFlaming = true;
        explosion.isSmoking = true;
        explosion.explode();
    }
}
