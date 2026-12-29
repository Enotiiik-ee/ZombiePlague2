package ru.bouh.zombieplague2.client;

import it.unimi.dsi.fastutil.ints.Int2IntOpenHashMap;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import ru.bouh.zombieplague2.ZombiePlague2Mod;

/** Ports the duration and spawn direction of the legacy effect using a vanilla particle. */
@Mod.EventBusSubscriber(modid = ZombiePlague2Mod.MODID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class ZpNauseaParticles {
    private static final Int2IntOpenHashMap REMAINING = new Int2IntOpenHashMap();
    private static ClientLevel activeLevel;

    private ZpNauseaParticles() {
    }

    public static void start(int entityId) {
        ClientLevel level = currentLevel();
        if (level != null && level.getEntity(entityId) instanceof Player) {
            REMAINING.put(entityId, REMAINING.get(entityId) + 100);
        }
    }

    private static ClientLevel currentLevel() {
        ClientLevel level = Minecraft.getInstance().level;
        if (level != activeLevel) {
            REMAINING.clear();
            activeLevel = level;
        }
        return level;
    }

    @SubscribeEvent
    public static void tick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        ClientLevel level = currentLevel();
        if (level == null || Minecraft.getInstance().isPaused()) return;
        var iterator = REMAINING.int2IntEntrySet().fastIterator();
        while (iterator.hasNext()) {
            var entry = iterator.next();
            if (!(level.getEntity(entry.getIntKey()) instanceof Player player) || !player.isAlive()) {
                iterator.remove();
                continue;
            }
            Vec3 look = player.getLookAngle();
            level.addParticle(ParticleTypes.SNEEZE, player.getX() + look.x * 0.35,
                    player.getBoundingBox().maxY - 0.3 + look.y * 0.3, player.getZ() + look.z * 0.35,
                    look.x * 0.1, look.y * 0.3, look.z * 0.1);
            int ticks = entry.getIntValue() - 1;
            if (ticks <= 0) iterator.remove();
            else entry.setValue(ticks);
        }
    }
}
