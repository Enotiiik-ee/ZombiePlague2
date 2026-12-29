package ru.bouh.zombieplague2.weather.managers;

import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;
import ru.bouh.zombieplague2.weather.base.WeatherHandler;

/**
 * 1.7.10 ru.BouH_.weather.managers.WeatherFogManager. The dimension is a ResourceKey in
 * 1.20.1 (the original used the integer dimension id).
 */
public class WeatherFogManager implements IWeatherInfo {
    private static final long serialVersionUID = 1337L;
    public final String name;
    private final ResourceKey<Level> dimension;
    private boolean isStarted;
    private int timeTicks;
    private int timeUntilStart;
    private int depth;

    public WeatherFogManager(String name, ResourceKey<Level> dimension) {
        this.name = name;
        this.dimension = dimension;
        this.resetTimer();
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
    public int getTimeUntilStart() {
        return this.timeUntilStart;
    }

    @Override
    public void setTimeUntilStart(int timeUntilStart) {
        this.timeUntilStart = timeUntilStart;
    }

    @Override
    public ResourceKey<Level> getDimension() {
        return this.dimension;
    }

    @Override
    public int getTimeTicks() {
        return this.timeTicks;
    }

    @Override
    public void setTimeTicks(int timeTicks) {
        this.timeTicks = timeTicks;
    }

    public int getDepth() {
        return this.depth;
    }

    public void setDepth(int depth) {
        this.depth = depth;
    }
}
