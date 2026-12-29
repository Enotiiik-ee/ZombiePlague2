package ru.bouh.zombieplague2.weather.managers;

import java.io.Serializable;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;

/**
 * 1.7.10 ru.BouH_.weather.managers.IWeatherInfo. The dimension is a ResourceKey in 1.20.1
 * (the original used the integer dimension id).
 */
public interface IWeatherInfo extends Serializable {
    boolean isStarted();

    void setStarted(boolean started);

    ResourceKey<Level> getDimension();

    int getTimeTicks();

    void setTimeTicks(int timeTicks);

    int getTimeUntilStart();

    void setTimeUntilStart(int timeUntilStart);

    void resetTimer();
}
