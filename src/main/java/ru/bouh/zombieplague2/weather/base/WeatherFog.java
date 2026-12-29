package ru.bouh.zombieplague2.weather.base;

import net.minecraft.server.level.ServerPlayer;
import ru.bouh.zombieplague2.config.ZpConfig;
import ru.bouh.zombieplague2.network.WeatherMessages;
import ru.bouh.zombieplague2.weather.managers.IWeatherInfo;
import ru.bouh.zombieplague2.weather.managers.WeatherFogManager;

/**
 * 1.7.10 ru.BouH_.weather.base.WeatherFog.
 */
public class WeatherFog implements IWeather {
    public float currentFogDepth = 0.0F;
    public float fogDepth = 0.0F;

    public void startWeatherFog(float depth) {
        this.fogDepth = depth;
    }

    public void stopWeatherFog() {
        this.fogDepth = 0.0F;
    }

    public void setWeatherFog(float depth) {
        this.currentFogDepth = depth;
        this.fogDepth = depth;
    }

    public void clearWeatherFog() {
        this.currentFogDepth = 0.0F;
        this.fogDepth = 0.0F;
    }

    public void sendFogPacketCheck(ServerPlayer player, WeatherFogManager weatherFogInfo) {
        if (player != null && weatherFogInfo != null) {
            WeatherMessages.sendFogCheckToPlayer(player, weatherFogInfo.isStarted(), true, weatherFogInfo.getDepth());
        }
    }

    @Override
    public void tick(IWeatherInfo iWeatherInfo) {
        if (!iWeatherInfo.isStarted()) {
            if (iWeatherInfo.getTimeUntilStart() > 0) {
                iWeatherInfo.setTimeUntilStart(iWeatherInfo.getTimeUntilStart() - 1);
            } else if (WeatherHandler.RAND.nextFloat() <= 0.2F * ZpConfig.rainAndFogChanceMultiplier) {
                this.startWeatherFogPacket((WeatherFogManager) iWeatherInfo);
            } else {
                iWeatherInfo.resetTimer();
            }
        } else if (iWeatherInfo.getTimeTicks() > 0) {
            iWeatherInfo.setTimeTicks(iWeatherInfo.getTimeTicks() - 1);
        } else {
            this.stopWeatherFogPacket((WeatherFogManager) iWeatherInfo);
        }
    }

    public void startWeatherFogPacket7Night(WeatherFogManager weatherFogInfo) {
        int timeTicks = ZpConfig.longNights ? 31500 : 10500;
        int depth = 16;
        weatherFogInfo.setDepth(depth);
        weatherFogInfo.setStarted(true);
        weatherFogInfo.setTimeTicks(timeTicks);
        WeatherMessages.sendFogCheckToDimension(weatherFogInfo.getDimension(), true, false, depth);
    }

    public void startWeatherFogPacket(WeatherFogManager weatherFogInfo) {
        int timeTicks = 6400 + WeatherHandler.RAND.nextInt(18001);
        int depth = 12 + WeatherHandler.RAND.nextInt(7);
        weatherFogInfo.setDepth(depth);
        weatherFogInfo.setStarted(true);
        weatherFogInfo.setTimeTicks(timeTicks);
        WeatherMessages.sendFogCheckToDimension(weatherFogInfo.getDimension(), true, false, depth);
    }

    public void stopWeatherFogPacket(WeatherFogManager weatherFogInfo) {
        weatherFogInfo.resetTimer();
        weatherFogInfo.setStarted(false);
        WeatherMessages.sendFogCheckToDimension(weatherFogInfo.getDimension(), false, false, 0.0F);
    }
}
