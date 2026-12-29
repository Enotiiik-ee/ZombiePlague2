package ru.bouh.zombieplague2.gameplay;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.TieredItem;
import net.minecraft.world.item.Tiers;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.event.furnace.FurnaceFuelBurnTimeEvent;
import net.minecraftforge.event.level.LevelEvent;
import net.minecraftforge.eventbus.api.Event;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import ru.bouh.zombieplague2.ZombiePlague2Mod;
import ru.bouh.zombieplague2.config.ZpConfig;
import ru.bouh.zombieplague2.entity.projectile.EntityRocketZPBase;
import ru.bouh.zombieplague2.entity.projectile.EntityThrowableZPBase;
import ru.bouh.zombieplague2.network.WorldMessages;
import ru.bouh.zombieplague2.registry.ZpItems;

/**
 * 1.7.10 ru.BouH_.gameplay.WorldManager (the parts that depend only on ported systems):
 * projectile clean-up when chunk entities are loaded from disk, the custom furnace fuel values,
 * the WorldSaveDay day counter, longer days/nights, the Dim-2 time sync, the day/sound packets
 * and the nominal zombie cap.
 * Notes: 1.7.10 killed IProjectile entities in WorldManager.onChunkLoad; in 1.20.1 chunk entities
 * are loaded through the persistent entity manager, so the equivalent hook is EntityJoinLevelEvent
 * with loadedFromDisk(). The custom dimension 2 (WorldZp) is not registered in the port yet, so
 * every Dim-2 step is skipped while server.getLevel(DIM2) is null. Hardcore world type checks
 * (SpecialGenerator / WorldTypeHardcoreZp) are not ported yet; the 7-night weather fog starts via
 * WeatherFog.startWeatherFogPacket7Night. The wav ambient sounds (PacketSound ids 0,1,2,4,5) are
 * silent until the audio system arrives.
 */
@Mod.EventBusSubscriber(modid = ZombiePlague2Mod.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public class ZpWorldManager {
    public static final ZpWorldManager instance = new ZpWorldManager();
    /** Resource key the custom dimension 2 will use once it is ported. */
    public static final ResourceKey<Level> DIM2 = ResourceKey.create(
            net.minecraft.core.registries.Registries.DIMENSION,
            new net.minecraft.resources.ResourceLocation(ZombiePlague2Mod.MODID, "dim2"));
    public static int maxMonsterType;
    public static long serverWorldTickTime;
    public static long currentTime;

    public static boolean isSp(MinecraftServer server) {
        return server != null && server.overworld() != null;
    }

    /** 1.7.10 onChunkLoad: projectiles saved inside a chunk are removed when the chunk loads. */
    @SubscribeEvent
    public static void onEntityJoin(EntityJoinLevelEvent event) {
        if (event.getLevel().isClientSide() || !event.loadedFromDisk()) {
            return;
        }
        Entity entity = event.getEntity();
        if (entity instanceof Projectile || entity instanceof EntityThrowableZPBase || entity instanceof EntityRocketZPBase) {
            entity.discard();
        }
    }

    /** 1.7.10 onWorldLoad: create the day counter storage for sky dimensions. */
    @SubscribeEvent
    public static void onWorldLoad(LevelEvent.Load event) {
        if (event.getLevel() instanceof ServerLevel level && level.dimensionType().hasSkyLight()) {
            WorldSaveDay.getStorage(level);
        }
    }

    @SubscribeEvent
    public static void onWorldSave(LevelEvent.Save event) {
        if (event.getLevel() instanceof ServerLevel level && level.dimensionType().hasSkyLight()) {
            WorldSaveDay storage = WorldSaveDay.getStorage(level);
            if (storage != null) {
                storage.setDirty();
            }
        }
    }

    /**
     * 1.7.10 fuelEvent (FuelBurnTimeEvent). 1.20.1 equivalent is FurnaceFuelBurnTimeEvent;
     * Forge returns event.getBurnTime(), so mapped fuels are set explicitly. 1.7.10 Materials are
     * translated with 1.20.1 block tags (wood -> wooden tags + the common wood blocks, cloth -> WOOL,
     * carpet -> WOOL_CARPETS, web -> COBWEB) and 1.7 tool/sword/hoe "WOOD" -> TieredItem Tiers.WOOD.
     */
    @SubscribeEvent
    public static void fuelEvent(FurnaceFuelBurnTimeEvent event) {
        ItemStack stack = event.getItemStack();
        Item item = stack.getItem();
        int burnTime = -1;
        if (item instanceof BlockItem blockItem && blockItem.getBlock() != Blocks.AIR) {
            BlockState state = blockItem.getBlock().defaultBlockState();
            if (state.is(BlockTags.WOODEN_SLABS)) {
                burnTime = 100;
            }
            if (isWoodMaterial(state)) {
                burnTime = 200;
            }
            if (blockItem.getBlock() == Blocks.COBWEB) {
                burnTime = 40;
            }
            if (state.is(BlockTags.WOOL_CARPETS)) {
                burnTime = 40;
            }
            if (state.is(BlockTags.WOOL)) {
                burnTime = 80;
            }
            if (blockItem.getBlock() == Blocks.COAL_BLOCK) {
                burnTime = 14400;
            }
            if (state.is(BlockTags.SAPLINGS)) {
                burnTime = 60;
            }
        }
        if (item instanceof TieredItem tiered && tiered.getTier() == Tiers.WOOD) {
            burnTime = 80;
        } else if (item == Items.STICK) {
            burnTime = 50;
        } else if (item == Items.COAL) {
            burnTime = 1600;
        } else if (item == Items.LAVA_BUCKET) {
            burnTime = 12000;
        } else if (item == Items.BLAZE_ROD) {
            burnTime = Integer.MAX_VALUE;
        } else if (item == ZpItems.URAN_MATERIAL.get()) {
            burnTime = 12000;
        } else if (item == Items.BLAZE_POWDER) {
            burnTime = 600;
        }
        if (burnTime > 0) {
            event.setBurnTime(burnTime);
            event.setResult(Event.Result.DENY);
        }
    }

    private static boolean isWoodMaterial(BlockState state) {
        return state.is(BlockTags.PLANKS) || state.is(BlockTags.LOGS) || state.is(BlockTags.WOODEN_STAIRS)
                || state.is(BlockTags.WOODEN_SLABS) || state.is(BlockTags.WOODEN_FENCES)
                || state.is(BlockTags.FENCE_GATES) || state.is(BlockTags.WOODEN_DOORS)
                || state.is(BlockTags.WOODEN_TRAPDOORS) || state.is(BlockTags.WOODEN_BUTTONS)
                || state.is(BlockTags.WOODEN_PRESSURE_PLATES) || state.is(Blocks.CRAFTING_TABLE)
                || state.is(Blocks.CHEST) || state.is(Blocks.TRAPPED_CHEST) || state.is(Blocks.BOOKSHELF)
                || state.is(Blocks.LADDER) || state.is(Blocks.JUKEBOX) || state.is(Blocks.NOTE_BLOCK)
                || state.is(Blocks.COMPOSTER);
    }

    @SubscribeEvent
    public static void onServerTick(TickEvent.ServerTickEvent event) {
        MinecraftServer server = event.getServer();
        if (server == null) {
            return;
        }
        ServerLevel world1 = server.overworld();
        ServerLevel world2 = server.getLevel(DIM2);
        if (world1 == null) {
            return;
        }
        Difficulty difficulty = server.getWorldData().getDifficulty();
        int nominalZombies;
        switch (difficulty) {
            case EASY -> nominalZombies = 120;
            case NORMAL -> nominalZombies = 150;
            case HARD -> nominalZombies = 180;
            default -> nominalZombies = 120;
        }
        if (is7Night(world1)) {
            nominalZombies += 38;
        }
        maxMonsterType = (int) (nominalZombies * ZpConfig.zombieSpawnScale);

        if (event.phase == TickEvent.Phase.START) {
            if (ZpConfig.Dim2Dim0Sync && world2 != null && world1.getDayTime() % 400L == 0L) {
                world2.setDayTime(world1.getDayTime());
            }
            if (currentTime != 0L) {
                if (world1.getGameRules().getBoolean(ZpGameRules.DISABLE_NIGHT_SKIPPING)) {
                    world1.setDayTime(currentTime);
                }
                currentTime = 0L;
            }
            if (areAllPlayersAsleep(world1, difficulty)) {
                currentTime = world1.getDayTime();
                serverWorldTickTime = 0L;
            } else if (world1.getGameRules().getBoolean(GameRules.RULE_DAYLIGHT)) {
                if (serverWorldTickTime++ < 2L && shouldSlowDownTime(world1)) {
                    slowDownTime(world1);
                    if (world2 != null) {
                        slowDownTime(world2);
                    }
                } else {
                    if (world1.getDayTime() % 24000L == 23500L) {
                        WorldMessages.sendSoundToDimension(world1, 4);
                        WorldSaveDay saveDay = WorldSaveDay.getStorage(world1);
                        if (saveDay != null) {
                            saveDay.day++;
                            saveDay.setDirty();
                            WorldMessages.sendDayToDimension(world1, is7NightEnabled(), saveDay.day);
                        }
                    }
                    if (world2 != null && world2.getDayTime() % 24000L == (isSp(server) ? 13500L : 23500L)) {
                        WorldMessages.sendSoundToDimension(world2, 4);
                        WorldSaveDay saveDay = WorldSaveDay.getStorage(world2);
                        if (saveDay != null) {
                            saveDay.day++;
                            saveDay.setDirty();
                            WorldMessages.sendDayToDimension(world2, is7NightEnabled(), saveDay.day);
                        }
                    }
                    if (world1.getDayTime() % 24000L == 13500L) {
                        if (is7Night(world1)) {
                            ru.bouh.zombieplague2.weather.managers.WeatherFogManager fogManager =
                                    ru.bouh.zombieplague2.weather.base.WeatherHandler.instance.getFogManager(world1.dimension());
                            if (fogManager != null) {
                                ru.bouh.zombieplague2.weather.base.WeatherHandler.instance.getWeatherFog()
                                        .startWeatherFogPacket7Night(fogManager);
                            }
                            WorldMessages.sendSoundToDimension(world1, 5);
                        } else {
                            WorldMessages.sendSoundToDimension(world1, 1);
                        }
                    }
                    if (world2 != null && world2.getDayTime() % 24000L == (isSp(server) ? 23500L : 13500L)) {
                        if (is7Night(world2)) {
                            ru.bouh.zombieplague2.weather.managers.WeatherFogManager fogManager =
                                    ru.bouh.zombieplague2.weather.base.WeatherHandler.instance.getFogManager(world2.dimension());
                            if (fogManager != null) {
                                ru.bouh.zombieplague2.weather.base.WeatherHandler.instance.getWeatherFog()
                                        .startWeatherFogPacket7Night(fogManager);
                            }
                            WorldMessages.sendSoundToDimension(world2, 5);
                        } else {
                            WorldMessages.sendSoundToDimension(world2, 1);
                        }
                    }
                    serverWorldTickTime = 0L;
                }
            }
        }

        if (!world1.getGameRules().getBoolean(ZpGameRules.DISABLE_NIGHT_SKIPPING)
                && event.phase == TickEvent.Phase.END && areAllPlayersAsleep(world1, difficulty)) {
            world1.setDayTime(0L);
            WorldSaveDay saveDay = WorldSaveDay.getStorage(world1);
            if (saveDay != null) {
                saveDay.day++;
                saveDay.setDirty();
                WorldMessages.sendDayToDimension(world1, is7NightEnabled(), saveDay.day);
            }
            if (world2 != null) {
                saveDay = WorldSaveDay.getStorage(world2);
                if (saveDay != null) {
                    saveDay.day++;
                    saveDay.setDirty();
                    WorldMessages.sendDayToDimension(world2, is7NightEnabled(), saveDay.day);
                }
            }
        }
    }

    /** 1.7.10 WorldServer.areAllPlayersAsleep: everyone sleeps and the difficulty is not peaceful. */
    private static boolean areAllPlayersAsleep(ServerLevel level, Difficulty difficulty) {
        if (difficulty == Difficulty.PEACEFUL) {
            return false;
        }
        java.util.List<ServerPlayer> players = level.players();
        if (players.isEmpty()) {
            return false;
        }
        for (ServerPlayer player : players) {
            if (!player.isSleeping()) {
                return false;
            }
        }
        return true;
    }

    public static boolean is7NightEnabled() {
        return ZpConfig.night7;
    }

    /**
     * 1.7.10 is7Night. Client side reads the values sent by PacketDay (ZpClientWorldState);
     * server side requires a sky dimension (overworld or the custom dim 2) and the saved day.
     */
    public static boolean is7Night(Level level) {
        if (level.isClientSide) {
            return ru.bouh.zombieplague2.client.ZpClientWorldState.is7nightEnabled
                    && ru.bouh.zombieplague2.client.ZpClientWorldState.day > 0
                    && ru.bouh.zombieplague2.client.ZpClientWorldState.day % 7 == 0;
        }
        if (level.dimension() != Level.OVERWORLD && level.dimension() != DIM2) {
            return false;
        }
        if (!(level instanceof ServerLevel serverLevel)) {
            return false;
        }
        WorldSaveDay saveDay = WorldSaveDay.getStorage(serverLevel);
        if (saveDay == null) {
            return false;
        }
        int dayZ = saveDay.day;
        return is7NightEnabled() && dayZ > 0 && dayZ % 7 == 0 && !level.isDay();
    }

    public static int getMidNightTime(Level level) {
        return 18000;
    }

    private static boolean shouldSlowDownTime(Level level) {
        return (ZpConfig.longDays && level.isDay()) || (ZpConfig.longNights && !level.isDay());
    }

    private static void slowDownTime(ServerLevel level) {
        if (shouldSlowDownTime(level)) {
            level.setDayTime(level.getDayTime() - 1L);
        }
    }

    /** 1.7.10 WorldManager.WorldSaveDay: per-dimension day counter saved as "dayZ". */
    public static class WorldSaveDay extends SavedData {
        public int day;

        public WorldSaveDay() {
        }

        public static WorldSaveDay load(CompoundTag tag) {
            WorldSaveDay data = new WorldSaveDay();
            data.day = tag.getInt("dayZ");
            return data;
        }

        @Override
        public CompoundTag save(CompoundTag tag) {
            tag.putInt("dayZ", this.day);
            return tag;
        }

        public static WorldSaveDay getStorage(ServerLevel level) {
            if (level == null || level.getDataStorage() == null) {
                return null;
            }
            String id = ZombiePlague2Mod.MODID + "_world_day_" + level.dimension().location();
            return level.getDataStorage().computeIfAbsent(WorldSaveDay::load, WorldSaveDay::new, id);
        }
    }
}
