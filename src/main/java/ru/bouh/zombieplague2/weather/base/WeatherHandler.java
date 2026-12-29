package ru.bouh.zombieplague2.weather.base;

import java.util.HashMap;
import java.util.Map;
import java.util.Random;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.level.LevelEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import ru.bouh.zombieplague2.ZombiePlague2Mod;
import ru.bouh.zombieplague2.weather.managers.WeatherFogManager;
import ru.bouh.zombieplague2.weather.managers.WeatherRainManager;

/**
 * 1.7.10 ru.BouH_.weather.base.WeatherHandler. Per-dimension weather managers for every sky
 * dimension loaded on the server (the original registered dims 0 and 2 explicitly; here every
 * ServerLevel with hasSkyLight() gets a fog and a rain manager on load). DimensionManager.getWorld
 * of the original is replaced by a live MinecraftServer reference captured on server tick.
 */
@Mod.EventBusSubscriber(modid = ZombiePlague2Mod.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public class WeatherHandler {
    /** 1.7.10 Main.rand used by all weather classes. */
    public static final Random RAND = new Random();
    public static WeatherHandler instance = new WeatherHandler();
    /** 1.7.10 DimensionManager.getWorld(dim) equivalent: the live server, set on server tick. */
    public MinecraftServer server;
    public Map<ResourceKey<Level>, WeatherFogManager> fogManagerMap = new HashMap<>();
    public Map<ResourceKey<Level>, WeatherRainManager> rainManagerMap = new HashMap<>();
    protected WeatherRain weatherRain = new WeatherRain();
    protected WeatherFog weatherFog = new WeatherFog();
    private long lastServerTick;

    @SubscribeEvent
    public static void onServerTick(TickEvent.ServerTickEvent ev) {
        WeatherHandler self = instance;
        MinecraftServer server = ev.getServer();
        if (server == null) {
            return;
        }
        self.server = server;
        if (ev.phase != TickEvent.Phase.START) {
            return;
        }
        if (self.lastServerTick == server.getTickCount()) {
            return;
        }
        self.lastServerTick = server.getTickCount();
        ServerLevel overworld = server.overworld();
        if (overworld == null || !overworld.getGameRules().getBoolean(GameRules.RULE_WEATHER_CYCLE)) {
            return;
        }
        self.fogManagerMap.forEach((key, e) -> self.weatherFog.tick(e));
        self.rainManagerMap.forEach((key, e) -> self.weatherRain.tick(e));
    }

    @SubscribeEvent
    public static void onWorldLoad(LevelEvent.Load ev) {
        if (ev.getLevel() instanceof ServerLevel level && level.dimensionType().hasSkyLight()) {
            ensureManagers(level);
            WorldSaveRain.getStorage(level);
            WorldSaveFog.getStorage(level);
        }
    }

    @SubscribeEvent
    public static void onWorldSave(LevelEvent.Save ev) {
        if (ev.getLevel() instanceof ServerLevel level && level.dimensionType().hasSkyLight()) {
            WorldSaveRain storage = WorldSaveRain.getStorage(level);
            if (storage != null) {
                storage.setDirty();
            }
            WorldSaveFog fogStorage = WorldSaveFog.getStorage(level);
            if (fogStorage != null) {
                fogStorage.setDirty();
            }
        }
    }

    /** 1.7.10 Main() construction: one fog and one rain manager per enabled dimension. */
    public static void ensureManagers(ServerLevel level) {
        ResourceKey<Level> key = level.dimension();
        instance.fogManagerMap.computeIfAbsent(key,
                k -> new WeatherFogManager(key.location().toString() + "_fog", key));
        instance.rainManagerMap.computeIfAbsent(key,
                k -> new WeatherRainManager(key.location().toString() + "_rain", key));
    }

    /**
     * 1.7.10 EntityManager login block: for sky dimensions a joining player gets the current fog
     * and rain state (sendFogPacketCheck / sendRainPacketCheck).
     */
    @SubscribeEvent
    public static void onPlayerLogin(PlayerEvent.PlayerLoggedInEvent ev) {
        if (ev.getEntity() instanceof ServerPlayer player && player.level() instanceof ServerLevel level
                && level.dimensionType().hasSkyLight()) {
            instance.getWeatherFog().sendFogPacketCheck(player, instance.getFogManager(level.dimension()));
            instance.getWeatherRain().sendRainPacketCheck(player, instance.getRainManager(level.dimension()));
        }
    }

    /** 1.7.10 DimensionManager.getWorld(dim). Null if the server/dimension is not available. */
    public ServerLevel getServerWorld(ResourceKey<Level> dimension) {
        return server != null ? server.getLevel(dimension) : null;
    }

    /** 1.7.10 getWorldRainInfo(int dimension): the live rain manager of a dimension (may be null). */
    public WeatherRainManager getRainManager(ResourceKey<Level> dimension) {
        return this.rainManagerMap.get(dimension);
    }

    /** 1.7.10 getWorldFogInfo(int dimension): the live fog manager of a dimension (may be null). */
    public WeatherFogManager getFogManager(ResourceKey<Level> dimension) {
        return this.fogManagerMap.get(dimension);
    }

    public WeatherRain getWeatherRain() {
        return this.weatherRain;
    }

    public WeatherFog getWeatherFog() {
        return this.weatherFog;
    }
}
