package ru.bouh.zombieplague2.weather.utils;

import java.util.LinkedList;
import ru.bouh.zombieplague2.weather.base.WeatherHandler;

/**
 * 1.7.10 ru.BouH_.weather.utils.WeatherRainMixer. Builds a scripted sequence of weather states.
 */
public class WeatherRainMixer {
    public static LinkedList<WeatherRainScript> buildRainScript() {
        LinkedList<WeatherRainScript> rainScript = new LinkedList<>();
        if (WeatherHandler.RAND.nextFloat() <= 0.05F) {
            for (int i = 0; i < 2 + WeatherHandler.RAND.nextInt(2); i++) {
                rainScript.add(new WeatherRainScript(5400 + WeatherHandler.RAND.nextInt(5401), false,
                        WeatherHandler.RAND.nextFloat() <= 0.8F ? 0.2F : 0.0F, 0.3F));
            }
        } else {
            rainScript.add(new WeatherRainScript(1200, false,
                    WeatherHandler.RAND.nextFloat() <= 0.1F ? 0.2F : 0.0F, 0.5F));
            if (WeatherHandler.RAND.nextFloat() <= 0.8F) {
                rainScript.add(new WeatherRainScript(3600 + WeatherHandler.RAND.nextInt(5401), false, 0.0F, 0.7F));
            }

            boolean b1 = WeatherHandler.RAND.nextFloat() <= 0.1F;
            rainScript.add(new WeatherRainScript(12000 + WeatherHandler.RAND.nextInt(2401), b1,
                    WeatherHandler.RAND.nextBoolean() ? 0.3F : 0.0F, 1.0F));
            if (WeatherHandler.RAND.nextFloat() <= 0.2F) {
                rainScript.add(new WeatherRainScript(18000 + WeatherHandler.RAND.nextInt(7201), b1,
                        WeatherHandler.RAND.nextFloat() <= 0.7F ? 0.3F : 0.0F, 1.0F));
            } else {
                boolean thunder = WeatherHandler.RAND.nextFloat() <= 0.3F;

                for (int i = 0; i < 2 + WeatherHandler.RAND.nextInt(4); i++) {
                    float strength = WeatherHandler.RAND.nextFloat() <= 0.3F
                            ? 0.5F
                            : (WeatherHandler.RAND.nextFloat() <= 0.8F ? 1.0F : 0.3F);
                    if (WeatherHandler.RAND.nextFloat() <= 0.1F) {
                        rainScript.add(new WeatherRainScript(5400 + WeatherHandler.RAND.nextInt(6401), false,
                                WeatherHandler.RAND.nextFloat() <= 0.7F ? 0.2F : 0.0F,
                                WeatherHandler.RAND.nextFloat() <= 0.3F ? 0.5F : 0.7F));
                    }

                    if (strength == 1.0F) {
                        rainScript.add(new WeatherRainScript(2400, thunder,
                                WeatherHandler.RAND.nextBoolean() ? 1.0F : 0.5F, 0.7F));
                    }

                    rainScript.add(new WeatherRainScript(7200 + WeatherHandler.RAND.nextInt(7201), thunder,
                            WeatherHandler.RAND.nextFloat() <= 0.7F ? (thunder ? 1.0F : strength) : 0.0F, 1.0F));
                }
            }

            rainScript.add(new WeatherRainScript(7200 + WeatherHandler.RAND.nextInt(2401),
                    WeatherHandler.RAND.nextFloat() <= 0.05F,
                    WeatherHandler.RAND.nextBoolean() ? 0.3F : 0.0F, 1.0F));
            if (WeatherHandler.RAND.nextFloat() <= 0.8F) {
                rainScript.add(new WeatherRainScript(3600 + WeatherHandler.RAND.nextInt(5401), false, 0.0F, 0.7F));
            }

            rainScript.add(new WeatherRainScript(1200, false,
                    WeatherHandler.RAND.nextFloat() <= 0.1F ? 0.2F : 0.0F, 0.5F));
        }

        return rainScript;
    }
}
