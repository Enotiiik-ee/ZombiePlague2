package ru.bouh.zombieplague2.weather.managers;

import java.util.LinkedList;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ServerLevelData;
import ru.bouh.zombieplague2.weather.base.WeatherHandler;
import ru.bouh.zombieplague2.weather.utils.WeatherRainMixer;
import ru.bouh.zombieplague2.weather.utils.WeatherRainScript;

/**
 * 1.7.10 ru.BouH_.weather.managers.WeatherRainManager. The dimension is a ResourceKey in
 * 1.20.1 (the original used the integer dimension id).
 */
public class WeatherRainManager implements IWeatherInfo {
    private static final long serialVersionUID = 2281337L;
    public final String name;
    private final ResourceKey<Level> dimension;
    private boolean isStarted;
    private int timeTicks;
    private int timeUntilStart;
    private float rainStrength;
    private float cloudyStrength;
    private WeatherRainScript currentWeatherRain;
    private LinkedList<WeatherRainScript> weatherRainMixer;

    public WeatherRainManager(String name, ResourceKey<Level> dimension) {
        this.name = name;
        this.dimension = dimension;
        this.resetTimer();
    }

    public void start(ServerLevel world) {
        this.weatherRainMixer = WeatherRainMixer.buildRainScript();
        this.switchScript(world);
        this.isStarted = true;
    }

    public void switchScript(ServerLevel world) {
        WeatherRainScript weatherRainScript = this.weatherRainMixer.pollFirst();
        if (weatherRainScript == null) {
            this.stop(world);
        } else {
            this.currentWeatherRain = weatherRainScript;
            this.changeWeather(world);
            this.setTimeTicks(this.currentWeatherRain.getTime());
        }
    }

    @Override
    public ResourceKey<Level> getDimension() {
        return this.dimension;
    }

    public LinkedList<WeatherRainScript> getWeatherRainMixer() {
        return this.weatherRainMixer;
    }

    public void setWeatherRainMixer(LinkedList<WeatherRainScript> weatherRainMixer) {
        this.weatherRainMixer = weatherRainMixer;
    }

    public WeatherRainScript getCurrentWeatherRain() {
        return this.currentWeatherRain;
    }

    public void setCurrentWeatherRain(WeatherRainScript currentWeatherRain) {
        this.currentWeatherRain = currentWeatherRain;
    }

    public float getRainStrength() {
        return this.rainStrength;
    }

    public void setRainStrength(float rainStrength) {
        this.rainStrength = rainStrength;
    }

    public float getCloudyStrength() {
        return this.cloudyStrength;
    }

    public void setCloudyStrength(float cloudyStrength) {
        this.cloudyStrength = cloudyStrength;
    }

    public void changeWeather(ServerLevel world) {
        ServerLevelData data = (ServerLevelData) world.getLevelData();
        data.setThundering(this.currentWeatherRain.isThundering());
        this.setRainStrength(this.currentWeatherRain.getRainStrength());
        this.setCloudyStrength(this.currentWeatherRain.getCloudyStrength());
    }

    public void stop(ServerLevel world) {
        this.isStarted = false;
        this.currentWeatherRain = null;
        this.weatherRainMixer = null;
        ServerLevelData data = (ServerLevelData) world.getLevelData();
        data.setThunderTime(0);
        data.setThundering(false);
    }

    @Override
    public boolean isStarted() {
        return this.isStarted;
    }

    @Override
    public void setStarted(boolean started) {
        this.isStarted = started;
    }

    @Override
    public void resetTimer() {
        this.timeUntilStart = 20000 + WeatherHandler.RAND.nextInt(40001);
    }

    @Override
    public final int getTimeUntilStart() {
        return this.timeUntilStart;
    }

    @Override
    public void setTimeUntilStart(int timeUntilStart) {
        this.timeUntilStart = timeUntilStart;
    }

    @Override
    public int getTimeTicks() {
        return this.timeTicks;
    }

    @Override
    public void setTimeTicks(int timeTicks) {
        this.timeTicks = timeTicks;
    }

    /** 1.7.10 DimensionManager.getWorld(int); null-safe lookup of the mapped server world. */
    public static ServerLevel getServerWorld(MinecraftServer server, ResourceKey<Level> dimension) {
        return server != null ? server.getLevel(dimension) : null;
    }
}
