package ru.bouh.zombieplague2.weather.base;

import java.util.LinkedList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.SavedData;
import ru.bouh.zombieplague2.ZombiePlague2Mod;
import ru.bouh.zombieplague2.weather.managers.WeatherRainManager;
import ru.bouh.zombieplague2.weather.utils.WeatherRainScript;

/**
 * 1.7.10 ru.BouH_.weather.base.WorldSaveRain. Persists every live rain manager of
 * WeatherHandler.instance inside the dimension's data storage.
 * Port note: 1.7.10 used Java serialization of the manager; in 1.20.1 WeatherRainManager holds
 * a ResourceKey&lt;Level&gt; which is not Serializable (NotSerializableException on every save),
 * so the manager fields, its current rain script and the script mixer are written as plain NBT
 * compounds under the manager name instead.
 */
public class WorldSaveRain extends SavedData {
    public WorldSaveRain() {
    }

    public static WorldSaveRain load(CompoundTag tag) {
        WorldSaveRain data = new WorldSaveRain();
        WeatherHandler.instance.rainManagerMap.forEach((key, e) -> {
            if (!tag.contains(e.name, Tag.TAG_COMPOUND)) {
                return;
            }
            CompoundTag mgr = tag.getCompound(e.name);
            e.setTimeTicks(mgr.getInt("timeTicks"));
            e.setStarted(mgr.getBoolean("isStarted"));
            e.setTimeUntilStart(mgr.getInt("timeUntilStart"));
            e.setRainStrength(mgr.getFloat("rainStrength"));
            e.setCloudyStrength(mgr.getFloat("cloudyStrength"));
            e.setCurrentWeatherRain(mgr.contains("currentWeatherRain", Tag.TAG_COMPOUND)
                    ? readScript(mgr.getCompound("currentWeatherRain")) : null);
            if (mgr.contains("weatherRainMixer", Tag.TAG_LIST)) {
                ListTag list = mgr.getList("weatherRainMixer", Tag.TAG_COMPOUND);
                LinkedList<WeatherRainScript> mixer = new LinkedList<>();
                for (int i = 0; i < list.size(); i++) {
                    mixer.add(readScript(list.getCompound(i)));
                }
                e.setWeatherRainMixer(mixer);
            } else {
                e.setWeatherRainMixer(null);
            }
        });
        return data;
    }

    @Override
    public CompoundTag save(CompoundTag tag) {
        WeatherHandler.instance.rainManagerMap.forEach((key, e) -> {
            CompoundTag mgr = new CompoundTag();
            mgr.putInt("timeTicks", e.getTimeTicks());
            mgr.putBoolean("isStarted", e.isStarted());
            mgr.putInt("timeUntilStart", e.getTimeUntilStart());
            mgr.putFloat("rainStrength", e.getRainStrength());
            mgr.putFloat("cloudyStrength", e.getCloudyStrength());
            WeatherRainScript current = e.getCurrentWeatherRain();
            if (current != null) {
                mgr.put("currentWeatherRain", writeScript(current));
            }
            LinkedList<WeatherRainScript> mixer = e.getWeatherRainMixer();
            if (mixer != null) {
                ListTag list = new ListTag();
                for (WeatherRainScript script : mixer) {
                    list.add(writeScript(script));
                }
                mgr.put("weatherRainMixer", list);
            }
            tag.put(e.name, mgr);
        });
        return tag;
    }

    private static CompoundTag writeScript(WeatherRainScript script) {
        CompoundTag c = new CompoundTag();
        c.putInt("time", script.getTime());
        c.putBoolean("thundering", script.isThundering());
        c.putFloat("rainStrength", script.getRainStrength());
        c.putFloat("cloudyStrength", script.getCloudyStrength());
        return c;
    }

    private static WeatherRainScript readScript(CompoundTag c) {
        return new WeatherRainScript(c.getInt("time"), c.getBoolean("thundering"),
                c.getFloat("rainStrength"), c.getFloat("cloudyStrength"));
    }

    public static WorldSaveRain getStorage(ServerLevel level) {
        if (level == null || level.getDataStorage() == null) {
            return null;
        }
        String id = ZombiePlague2Mod.MODID + "_weather_rain_" + level.dimension().location();
        return level.getDataStorage().computeIfAbsent(WorldSaveRain::load, WorldSaveRain::new, id);
    }
}
