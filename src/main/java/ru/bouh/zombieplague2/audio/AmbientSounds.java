package ru.bouh.zombieplague2.audio;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.block.AbstractChestBlock;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.EnchantmentTableBlock;
import net.minecraft.world.level.block.GlassBlock;
import net.minecraft.world.level.block.IronBarsBlock;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.lwjgl.openal.ALC10;
import ru.bouh.zombieplague2.ZombiePlague2Mod;
import ru.bouh.zombieplague2.gameplay.ZpWorldManager;
import ru.bouh.zombieplague2.options.ZpSettings;
import ru.bouh.zombieplague2.weather.base.WeatherHandler;

/**
 * 1.7.10 ru.BouH_.audio.AmbientSounds ported to 1.20.1: background wav loops (menu music, biome
 * ambience, cave, water, rain, oppression at night, the 7th-night curse) driven by OpenAL sources.
 * Initialised lazily on the first client tick after the OpenAL context exists; the reference
 * registered its tick on both phases, here it runs once per tick (Phase.END), so the 0.01 gain
 * fades take twice as many ticks as in 1.7.10.
 *
 * Adaptations: SpecialGenerator world types and the dimension-2 check are not ported yet
 * (isZpWorldType/isClientDayTime use the overworld behaviour), and the 1.7.10 biome climate
 * switch is mapped onto 1.20.1 biomes/categories (SWAMP, JUNGLE, OCEAN, DESERT, cold).
 */
@Mod.EventBusSubscriber(modid = ZombiePlague2Mod.MODID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class AmbientSounds {
    public static final AmbientSounds instance = new AmbientSounds();

    public boolean init;
    public ALSoundZp menuMusic;
    public ALSoundZp jungle;
    public ALSoundZp swamp;
    public ALSoundZp ocean;
    public ALSoundZp valley_day;
    public ALSoundZp valley_night;
    public ALSoundZp wind;
    public ALSoundZp desert_wind;
    public ALSoundZp desert_wind2;
    public ALSoundZp cave;
    public ALSoundZp misc_ambient;
    public ALSoundZp oppression;
    public ALSoundZp oppression7n;
    public ALSoundZp nether;
    public ALSoundZp curse;
    public ALSoundZp water;
    public ALSoundZp rain;
    public ALSoundZp rain_outside;
    public ALSoundZp the_horror1;
    public ALSoundZp the_horror2;
    public ALSoundZp the_horror3;
    public ALSoundZp the_horror4;
    public ALSoundZp suspence;
    public ALSoundZp[] wizz = new ALSoundZp[4];
    public ALSoundZp[] spirit = new ALSoundZp[4];
    public ALSoundZp helicrash;
    public ALSoundZp seren;
    public boolean canPlayerHearWater = true;
    public boolean canPlayerHearAmbient = true;
    public boolean canPlayerHearAmbientBypassGlass = true;
    public boolean isInCave = false;
    public boolean canHearRain = false;
    public boolean smoothPlay;
    private ALSoundZp currentAmbient = null;

    private AmbientSounds() {
    }

    public void loadSounds() {
        this.seren = new ALSoundZp("seren", SoundType.BACKGROUND_EVENT);
        this.menuMusic = new ALSoundZp("dark_ambience", SoundType.BACKGROUND_MUSIC);
        this.jungle = new ALSoundZp("jungle", SoundType.AMBIENT);
        this.swamp = new ALSoundZp("swamp", SoundType.AMBIENT);
        this.ocean = new ALSoundZp("ocean", SoundType.AMBIENT);
        this.valley_day = new ALSoundZp("valley_day", SoundType.AMBIENT);
        this.valley_night = new ALSoundZp("valley_night", SoundType.AMBIENT);
        this.wind = new ALSoundZp("wind", SoundType.AMBIENT);
        this.desert_wind = new ALSoundZp("desert_wind", SoundType.AMBIENT);
        this.desert_wind2 = new ALSoundZp("desert_wind2", SoundType.AMBIENT);
        this.cave = new ALSoundZp("cave", SoundType.AMBIENT);
        this.misc_ambient = new ALSoundZp("misc_ambient", SoundType.AMBIENT);
        this.oppression = new ALSoundZp("oppression", SoundType.AMBIENT);
        this.oppression7n = new ALSoundZp("oppression7n", SoundType.AMBIENT);
        this.nether = new ALSoundZp("nether", SoundType.AMBIENT);
        this.curse = new ALSoundZp("curse", SoundType.RELATIVE_LOOP);
        this.the_horror1 = new ALSoundZp("the_horror1", SoundType.EVENT);
        this.the_horror2 = new ALSoundZp("the_horror2", SoundType.EVENT);
        this.the_horror3 = new ALSoundZp("the_horror3", SoundType.EVENT);
        this.the_horror4 = new ALSoundZp("the_horror4", SoundType.EVENT);
        this.suspence = new ALSoundZp("suspence", SoundType.EVENT);
        this.wizz[0] = new ALSoundZp("wizz0", SoundType.EVENT);
        this.wizz[1] = new ALSoundZp("wizz1", SoundType.EVENT);
        this.wizz[2] = new ALSoundZp("wizz2", SoundType.EVENT);
        this.wizz[3] = new ALSoundZp("wizz3", SoundType.EVENT);
        this.spirit[0] = new ALSoundZp("spirit0", SoundType.EVENT);
        this.spirit[1] = new ALSoundZp("spirit1", SoundType.EVENT);
        this.spirit[2] = new ALSoundZp("spirit2", SoundType.EVENT);
        this.spirit[3] = new ALSoundZp("spirit3", SoundType.EVENT);
        this.helicrash = new ALSoundZp("helicrash", SoundType.EVENT);
        this.water = new ALSoundZp("water", SoundType.AMBIENT);
        this.rain = new ALSoundZp("rain", SoundType.AMBIENT);
        this.rain_outside = new ALSoundZp("rain_outside", SoundType.AMBIENT);
        this.currentAmbient = null;
        this.smoothPlay = true;
        this.init = true;
    }

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }
        if (!instance.init) {
            if (ALC10.alcGetCurrentContext() == 0L) {
                return;
            }
            instance.loadSounds();
        }
        instance.updateSounds();
    }

    /** 1.7.10: provider.dimensionId == 2 != world.isDaytime(); dim 2 is not ported, so overworld time. */
    public static boolean isClientDayTime(Level level) {
        return level.isDay();
    }

    public void updateSounds() {
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer player = mc.player;
        for (ALSoundZp sound : ALSoundZp.soundSetZp) {
            sound.updateSource();
        }
        if (player == null) {
            for (ALSoundZp e : ALSoundZp.soundSetZp) {
                if (e.getSoundType() != SoundType.BACKGROUND_MUSIC) {
                    e.smoothStopSound();
                }
            }
            if (ZpSettings.musicVolume) {
                if (!this.menuMusic.isPlaying()) {
                    this.menuMusic.smoothStartSound();
                }
            } else {
                this.menuMusic.smoothStopSound();
            }
            if (this.currentAmbient != null) {
                this.currentAmbient = null;
            }
            return;
        }

        Level level = player.level();
        this.menuMusic.smoothStopSound();
        if (mc.isPaused()) {
            if (this.currentAmbient != null) {
                this.smoothPlay = false;
            }
            for (ALSoundZp alSoundZp : ALSoundZp.soundSetZp) {
                if (alSoundZp.getSoundType() != SoundType.BACKGROUND_MUSIC
                        && alSoundZp.getSoundType() != SoundType.BACKGROUND_EVENT) {
                    alSoundZp.pauseSound();
                }
            }
            return;
        }

        // 1.7.10 world-type check (SpecialGenerator.getTerType(world) instanceof WorldTypeZp):
        // world types are not ported yet, so the 7th-night curse loop stays off.
        if (isZpWorldType(level) && !this.curse.isPlaying()) {
            this.curse.getSoundSourceData().setPos(0.0F, 5.0F, 0.0F);
            this.curse.playSound();
        }

        if (player.tickCount % 20 == 0) {
            this.isInCave = this.checkPlayerIsInCave(player);
            if (!this.isInCave) {
                this.canPlayerHearAmbient = this.checkPlayerPosition(player, false);
                this.canPlayerHearAmbientBypassGlass = this.checkPlayerPosition(player, true);
            } else {
                this.canPlayerHearAmbient = false;
                this.canPlayerHearAmbientBypassGlass = false;
            }
            this.canHearRain = this.checkCanHearRain(player);
        }

        BlockPos playerPos = BlockPos.containing(player.getX(), player.getY(), player.getZ());
        Holder<Biome> biome = level.getBiome(playerPos);
        if (level.dimension() != Level.OVERWORLD) {
            this.oppression.smoothStopSound();
            this.oppression7n.smoothStopSound();
            this.curse.stopSound();
            boolean vanillaDim = level.dimension() == Level.NETHER || level.dimension() == Level.END;
            this.setNewAmbient(vanillaDim ? this.nether : this.misc_ambient);
        } else if (ZpSettings.ambientVolume) {
            if (player.isInWater()) {
                this.smoothPlay = false;
                this.setNewAmbient(this.water);
            } else {
                boolean isDay = isClientDayTime(level);
                boolean isOppression = !isDay;
                if (this.canHearRain) {
                    float f1 = Math.max(WeatherHandler.instance.getWeatherRain().currentRainStrength + 0.3F, 0.75F);
                    this.rain.setPitch(f1);
                    this.rain_outside.setPitch(f1);
                    if (this.canPlayerHearAmbient) {
                        this.rain.smoothStartSound();
                        this.rain_outside.smoothStopSound();
                    } else {
                        this.rain.smoothStopSound();
                        this.rain_outside.smoothStartSound();
                    }
                } else {
                    this.rain.smoothStopSound();
                    this.rain_outside.smoothStopSound();
                }

                ALSoundZp nightAmbient = ZpWorldManager.is7Night(level) ? this.oppression7n : this.oppression;
                if (!isOppression || this.isInCave) {
                    this.oppression7n.smoothStopSound();
                    this.oppression.smoothStopSound();
                } else if (!nightAmbient.isPlaying()) {
                    if (this.smoothPlay) {
                        nightAmbient.smoothStartSound();
                    } else {
                        nightAmbient.playSound();
                    }
                }

                if (this.isInCave || this.isBiome(biome, "zombieplague2:biome_industry")) {
                    this.setNewAmbient(this.cave);
                } else if (!this.canPlayerHearAmbient) {
                    this.setNewAmbient(this.misc_ambient);
                } else if (!this.isBiome(biome, "zombieplague2:biome_military") && player.getY() < 101.0) {
                    this.setNewAmbient(this.pickClimateAmbient(level, biome, isDay));
                } else {
                    this.setNewAmbient(this.wind);
                }
            }
        } else {
            this.oppression.smoothStopSound();
            this.oppression7n.smoothStopSound();
            if (this.currentAmbient != null) {
                this.currentAmbient.smoothStopSound();
            }
        }
    }

    /**
     * 1.7.10 BiomeGenBase.TempCategory switch: COLD -> wind; WARM with a non-desert biome ->
     * desert_wind (desert_wind2 when thundering), desert -> valley; MEDIUM: swamp -> swamp,
     * ocean/beach extremes -> ocean, jungle -> valley, otherwise valley (day/night).
     */
    private ALSoundZp pickClimateAmbient(Level level, Holder<Biome> biome, boolean isDay) {
        if (biome.is(Biomes.SWAMP)) {
            return this.swamp;
        }
        if (biome.is(Biomes.OCEAN) || biome.is(Biomes.DEEP_OCEAN) || biome.is(Biomes.BEACH)
                || biome.is(Biomes.STONY_SHORE) || biome.is(Biomes.RIVER)) {
            return this.ocean;
        }
        float temp = biome.value().getBaseTemperature();
        if (temp < 0.2F) {
            return this.wind;
        }
        if (temp >= 1.0F) {
            if (biome.is(Biomes.DESERT)) {
                return isDay ? this.valley_day : this.valley_night;
            }
            return level.isThundering() ? this.desert_wind2 : this.desert_wind;
        }
        if (biome.is(Biomes.JUNGLE) || biome.is(Biomes.SPARSE_JUNGLE) || biome.is(Biomes.BAMBOO_JUNGLE)) {
            return isDay ? this.valley_day : this.valley_night;
        }
        return isDay ? this.valley_day : this.valley_night;
    }

    private boolean isBiome(Holder<Biome> biome, String id) {
        return biome.unwrapKey().map(k -> k.location().toString()).map(id::equals).orElse(false);
    }

    /** World types / SpecialGenerator are not ported yet; the curse loop stays disabled. */
    private static boolean isZpWorldType(Level level) {
        return false;
    }

    private boolean checkBlock(Level level, int x, int y, int z, boolean bypassGlass) {
        BlockPos pos = new BlockPos(x, y, z);
        BlockState state = level.getBlockState(pos);
        if (state.getBlock() instanceof LeavesBlock || state.isAir() || state.canBeReplaced()) {
            return false;
        }
        if (bypassGlass || !(state.getBlock() instanceof IronBarsBlock || state.getBlock() instanceof GlassBlock)) {
            if (state.getBlock() instanceof EnchantmentTableBlock || state.getBlock() instanceof AbstractChestBlock
                    || state.getBlock() instanceof SlabBlock || state.getBlock() instanceof StairBlock) {
                return true;
            }
            return state.isSolidRender(level, pos);
        }
        return true;
    }

    /** 1.7.10 door metadata rotation check: simplified to "doors block the ray". */
    private boolean checkDoor(Level level, int rotation, int blockX, int blockY, int blockZ) {
        return true;
    }

    private boolean checkY(Level level, int x, int y, int z, boolean bypassGlass) {
        int top = level.getHeight(Heightmap.Types.WORLD_SURFACE, x, z);
        if (y + 16 < top) {
            return false;
        }
        for (int i = y; i <= top; i++) {
            if (this.checkBlock(level, x, i, z, bypassGlass)) {
                return false;
            }
        }
        return true;
    }

    private boolean checkYStone(Level level, int x, int y, int z) {
        for (int j = y + 1; j < y + 64; j++) {
            BlockState state = level.getBlockState(new BlockPos(x, j, z));
            if (state.is(BlockTags.STONE_ORE_REPLACEABLES)) {
                return true;
            }
        }
        return false;
    }

    private boolean checkCanHearRain(LocalPlayer player) {
        if (WeatherHandler.instance.getWeatherRain().currentRainStrength < 0.2F) {
            return false;
        }
        Level level = player.level();
        int x = Mth.floor(player.getX());
        int z = Mth.floor(player.getZ());
        int y = (int) (player.getY() + player.getEyeHeight());
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        for (int j = y - 12; j < y + 12; j++) {
            for (int k = x - 8; k < x + 8; k++) {
                for (int o = z - 8; o < z + 8; o++) {
                    pos.set(k, j, o);
                    Holder<Biome> biome = level.getBiome(pos);
                    float f = biome.value().getBaseTemperature();
                    if (f > 0.15F && !biome.is(Biomes.DESERT)
                            && biome.value().getPrecipitationAt(pos.above()) != Biome.Precipitation.NONE) {
                        if (!level.getBlockState(pos).canBeReplaced() && level.canSeeSky(pos.above())) {
                            return true;
                        }
                    }
                }
            }
        }
        return false;
    }

    private boolean checkPlayerIsInCave(LocalPlayer player) {
        Level level = player.level();
        int x = Mth.floor(player.getX());
        int z = Mth.floor(player.getZ());
        int y = (int) (player.getY() + player.getEyeHeight());
        if (y > level.getHeight(Heightmap.Types.WORLD_SURFACE, x, z) - 24) {
            return false;
        }
        int num = 0;
        for (int i = x - 6; i < x + 6; i++) {
            for (int j = z - 6; j < z + 6; j++) {
                if (this.checkYStone(level, i, y, j)) {
                    num++;
                }
            }
        }
        return num >= 86;
    }

    private boolean checkPlayerPosition(LocalPlayer player, boolean bypassGlass) {
        Level level = player.level();
        int x = Mth.floor(player.getX());
        int z = Mth.floor(player.getZ());
        int y = (int) player.getY() + 1;
        return this.checkDistance(level, x, y, z, bypassGlass)
                || this.checkDistance(level, x - 1, y, z, bypassGlass)
                || this.checkDistance(level, x, y, z - 1, bypassGlass)
                || this.checkDistance(level, x + 1, y, z, bypassGlass)
                || this.checkDistance(level, x, y, z + 1, bypassGlass);
    }

    private boolean checkDistance(Level level, int x, int y, int z, boolean bypassGlass) {
        int k = y - 1;
        while (k < y + 2 && !this.checkBlock(level, x, k, z, bypassGlass)) {
            for (int i = x; i < x + 8; i++) {
                if (level.getBlockState(new BlockPos(i, k, z)).getBlock() instanceof DoorBlock) {
                    if (this.checkDoor(level, 0, i, k, z)) {
                        break;
                    }
                } else {
                    if (this.checkBlock(level, i, k, z, bypassGlass)) {
                        break;
                    }
                    if (this.checkY(level, i, k, z, bypassGlass)) {
                        return true;
                    }
                }
            }
            for (int ix = x - 1; ix > x - 8; ix--) {
                if (level.getBlockState(new BlockPos(ix, k, z)).getBlock() instanceof DoorBlock) {
                    if (this.checkDoor(level, 0, ix, k, z)) {
                        break;
                    }
                } else {
                    if (this.checkBlock(level, ix, k, z, bypassGlass)) {
                        break;
                    }
                    if (this.checkY(level, ix, k, z, bypassGlass)) {
                        return true;
                    }
                }
            }
            for (int o = z + 1; o < z + 8; o++) {
                if (level.getBlockState(new BlockPos(x, k, o)).getBlock() instanceof DoorBlock) {
                    if (this.checkDoor(level, 1, x, k, o)) {
                        break;
                    }
                } else {
                    if (this.checkBlock(level, x, k, o, bypassGlass)) {
                        break;
                    }
                    if (this.checkY(level, x, k, o, bypassGlass)) {
                        return true;
                    }
                }
            }
            int ox = z - 1;
            while (true) {
                boolean advance;
                if (ox > z - 8) {
                    if (level.getBlockState(new BlockPos(x, k, ox)).getBlock() instanceof DoorBlock) {
                        if (this.checkDoor(level, 1, x, k, ox)) {
                            advance = true;
                        } else {
                            advance = false;
                        }
                    } else if (!this.checkBlock(level, x, k, ox, bypassGlass)) {
                        if (this.checkY(level, x, k, ox, bypassGlass)) {
                            return true;
                        }
                        advance = true;
                    } else {
                        advance = false;
                    }
                } else {
                    advance = true;
                }
                if (advance) {
                    k++;
                    break;
                }
                ox--;
            }
        }
        return false;
    }

    private void setNewAmbient(ALSoundZp alSoundZp) {
        if (!alSoundZp.isPlaying()) {
            if (this.currentAmbient != null) {
                if (!this.smoothPlay) {
                    this.currentAmbient.pauseSound();
                } else {
                    this.currentAmbient.smoothStopSound();
                }
            }
            this.currentAmbient = alSoundZp;
            if (!this.smoothPlay) {
                this.currentAmbient.playSound();
            } else {
                this.currentAmbient.smoothStartSound();
            }
            this.smoothPlay = true;
        }
    }
}
