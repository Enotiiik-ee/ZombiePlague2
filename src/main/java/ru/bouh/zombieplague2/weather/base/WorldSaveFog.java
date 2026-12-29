package ru.bouh.zombieplague2.weather.base;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.SavedData;
import ru.bouh.zombieplague2.ZombiePlague2Mod;

/**
 * 1.7.10 ru.BouH_.weather.base.WorldSaveFog. Persists every live fog manager of
 * WeatherHandler.instance inside the dimension's data storage.
 * Port note: 1.7.10 used Java serialization of the manager; in 1.20.1 WeatherFogManager holds
 * a ResourceKey&lt;Level&gt; which is not Serializable (NotSerializableException on every save),
 * so the manager fields are written as a plain NBT compound under the manager name instead.
 */
public class WorldSaveFog extends SavedData {
    public WorldSaveFog() {
    }

    public static WorldSaveFog load(CompoundTag tag) {
        WorldSaveFog data = new WorldSaveFog();
        WeatherHandler.instance.fogManagerMap.forEach((key, e) -> {
            if (!tag.contains(e.name, Tag.TAG_COMPOUND)) {
                return;
            }
            CompoundTag mgr = tag.getCompound(e.name);
            e.setTimeTicks(mgr.getInt("timeTicks"));
            e.setStarted(mgr.getBoolean("isStarted"));
            e.setTimeUntilStart(mgr.getInt("timeUntilStart"));
            e.setDepth(mgr.getInt("depth"));
        });
        return data;
    }

    @Override
    public CompoundTag save(CompoundTag tag) {
        WeatherHandler.instance.fogManagerMap.forEach((key, e) -> {
            CompoundTag mgr = new CompoundTag();
            mgr.putInt("timeTicks", e.getTimeTicks());
            mgr.putBoolean("isStarted", e.isStarted());
            mgr.putInt("timeUntilStart", e.getTimeUntilStart());
            mgr.putInt("depth", e.getDepth());
            tag.put(e.name, mgr);
        });
        return tag;
    }

    public static WorldSaveFog getStorage(ServerLevel level) {
        if (level == null || level.getDataStorage() == null) {
            return null;
        }
        String id = ZombiePlague2Mod.MODID + "_weather_fog_" + level.dimension().location();
        return level.getDataStorage().computeIfAbsent(WorldSaveFog::load, WorldSaveFog::new, id);
    }
}
