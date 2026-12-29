package ru.bouh.zombieplague2.weather.utils;

import java.io.Serializable;

/**
 * 1.7.10 ru.BouH_.weather.utils.WeatherRainScript. A single scripted rain/thunder state.
 */
public class WeatherRainScript implements Serializable {
    private static final long serialVersionUID = 1L;
    private final int time;
    private final boolean thundering;
    private final float rainStrength;
    private final float cloudyStrength;

    public WeatherRainScript(int time, boolean thundering, float rainStrength, float cloudyStrength) {
        this.time = time;
        this.thundering = thundering;
        this.rainStrength = rainStrength;
        this.cloudyStrength = cloudyStrength;
    }

    public boolean isThundering() {
        return this.thundering;
    }

    public int getTime() {
        return this.time;
    }

    public float getRainStrength() {
        return this.rainStrength;
    }

    public float getCloudyStrength() {
        return this.cloudyStrength;
    }
}
