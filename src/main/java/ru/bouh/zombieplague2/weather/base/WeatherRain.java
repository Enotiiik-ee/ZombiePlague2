package ru.bouh.zombieplague2.weather.base;

import java.util.HashSet;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SnowLayerBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import ru.bouh.zombieplague2.config.ZpConfig;
import ru.bouh.zombieplague2.network.WeatherMessages;
import ru.bouh.zombieplague2.weather.managers.IWeatherInfo;
import ru.bouh.zombieplague2.weather.managers.WeatherRainManager;

/**
 * 1.7.10 ru.BouH_.weather.base.WeatherRain. Rain/thunder scripting and snow accumulation.
 * Note: the 1.7.10 desert branch placed BlocksZp.sand_layer; the sand-layer block is not ported
 * yet, so the desert half of weatherAction() stays inert (documented in docs/00-notes.md).
 */
public class WeatherRain implements IWeather {
    public float currentRainStrength;
    public float rainStrength;
    public float cloudStrength;
    public float currentCloudStrength;
    public float prevCloudStrength;

    public void sendRainPacketCheck(ServerPlayer player, WeatherRainManager weatherRainInfo) {
        if (player != null && weatherRainInfo != null) {
            WeatherMessages.sendRainCheckToPlayer(player, weatherRainInfo.isStarted(), true,
                    weatherRainInfo.getRainStrength(), weatherRainInfo.getCloudyStrength());
        }
    }

    public void startWeatherRain(float strength, float cloudStrength) {
        this.rainStrength = strength;
        this.cloudStrength = cloudStrength;
    }

    public void stopWeatherRain() {
        this.rainStrength = 0.0F;
        this.cloudStrength = 0.0F;
    }

    public void setWeatherRain(float rainStrength, float cloudStrength) {
        WeatherFog weatherFog = WeatherHandler.instance.getWeatherFog();
        float f1 = Math.max(cloudStrength, Math.min(weatherFog.fogDepth, 0.7F));
        this.currentRainStrength = rainStrength;
        this.rainStrength = rainStrength;
        this.cloudStrength = f1;
        this.currentCloudStrength = f1;
        this.prevCloudStrength = cloudStrength;
    }

    public void clearWeatherRain() {
        WeatherFog weatherFog = WeatherHandler.instance.getWeatherFog();
        float f1 = Math.min(weatherFog.fogDepth, 0.7F);
        this.currentRainStrength = 0.0F;
        this.rainStrength = 0.0F;
        this.cloudStrength = f1;
        this.currentCloudStrength = f1;
        this.prevCloudStrength = 0.0F;
    }

    @Override
    public void tick(IWeatherInfo iWeatherInfo) {
        if (!iWeatherInfo.isStarted()) {
            if (iWeatherInfo.getTimeUntilStart() > 0) {
                iWeatherInfo.setTimeUntilStart(iWeatherInfo.getTimeUntilStart() - 1);
            } else if (WeatherHandler.RAND.nextFloat() <= 0.2F * ZpConfig.rainAndFogChanceMultiplier) {
                this.startWeatherRainPacket((WeatherRainManager) iWeatherInfo);
            } else {
                iWeatherInfo.resetTimer();
            }
        } else if (iWeatherInfo.getTimeTicks() > 0) {
            iWeatherInfo.setTimeTicks(iWeatherInfo.getTimeTicks() - 1);
            float strength = ((WeatherRainManager) iWeatherInfo).getRainStrength();
            if (strength >= 0.2F) {
                ServerLevel world = WeatherHandler.instance.getServerWorld(iWeatherInfo.getDimension());
                if (world != null) {
                    this.weatherAction(world, strength);
                }
            }
        } else {
            this.switchWeatherRainPacket((WeatherRainManager) iWeatherInfo);
        }
    }

    /** 1.7.10 weatherAction: for every loaded chunk near players, maybe place snow (or a sand layer, not ported). */
    protected void weatherAction(ServerLevel world, float strength) {
        int radius = Math.max(1, world.getServer().getPlayerList().getSimulationDistance() + 1);
        Set<ChunkPos> chunks = new HashSet<>();
        for (ServerPlayer p : world.players()) {
            ChunkPos pc = p.chunkPosition();
            for (int cx = pc.x - radius; cx <= pc.x + radius; cx++) {
                for (int cz = pc.z - radius; cz <= pc.z + radius; cz++) {
                    if (world.getChunkSource().getChunkNow(cx, cz) != null) {
                        chunks.add(new ChunkPos(cx, cz));
                    }
                }
            }
        }
        for (ChunkPos chunk : chunks) {
            int i = (int) ((2.0F - strength) * 13.5F);
            if (WeatherHandler.RAND.nextInt(Math.max(1, i)) == 0) {
                int x = chunk.getMinBlockX() + WeatherHandler.RAND.nextInt(16) + 8;
                int z = chunk.getMinBlockZ() + WeatherHandler.RAND.nextInt(16) + 8;
                int y = world.getHeight(Heightmap.Types.MOTION_BLOCKING, x, z);
                Holder<Biome> biome = world.getBiome(new BlockPos(x, y, z));
                // 1.7.10 weatherAction: desert / savanna get a sand layer instead of snow
                if (biome.is(net.minecraft.world.level.biome.Biomes.DESERT)
                        || biome.is(net.minecraft.world.level.biome.Biomes.SAVANNA)) {
                    BlockPos here = new BlockPos(x, y, z);
                    if (!world.getBlockState(here.below()).is(Blocks.SAND)
                            && world.getBlockState(here).isAir()
                            && ru.bouh.zombieplague2.blocks.SandLayerBlock.canPlaceAt(world, here)) {
                        world.setBlock(here, ru.bouh.zombieplague2.registry.ZpBlocks.SAND_LAYER.get().defaultBlockState(), 3);
                    }
                } else {
                    this.snowBranch(world, biome, x, y, z);
                }
            }
        }
    }

    /** Snow half of 1.7.10 weatherAction (the desert sand_layer half needs the unported block). */
    private void snowBranch(ServerLevel world, Holder<Biome> biomeHolder, int x, int y, int z) {
        if (!canSnowAt(world, biomeHolder, x, y, z)) {
            return;
        }
        BlockState stateHere = world.getBlockState(new BlockPos(x, y, z));
        if (stateHere.is(Blocks.SNOW)) {
            int n1 = stateHere.getValue(SnowLayerBlock.LAYERS);
            int checkBlocks = this.checkBlockSummary(world, x, y, z);
            if (checkBlocks >= 7 && n1 < (checkBlocks >= 10 ? 2 : 1)) {
                world.setBlock(new BlockPos(x, y, z), stateHere.setValue(SnowLayerBlock.LAYERS, n1 + 1), 2);
            }
        } else {
            world.setBlock(new BlockPos(x, y, z), Blocks.SNOW.defaultBlockState(), 2);
        }
    }

    private int checkBlockSummary(ServerLevel world, int x, int y, int z) {
        int block1 = solidity(world, x - 1, y, z);
        int block2 = solidity(world, x, y, z - 1);
        int block3 = solidity(world, x + 1, y, z);
        int block4 = solidity(world, x, y, z + 1);
        return block1 + block2 + block3 + block4;
    }

    private int solidity(ServerLevel world, int x, int y, int z) {
        BlockState state = world.getBlockState(new BlockPos(x, y, z));
        if (state.isSolid()) {
            return 4;
        }
        if (state.is(Blocks.SNOW)) {
            return Math.min(state.getValue(SnowLayerBlock.LAYERS) + 1, 3);
        }
        return 0;
    }

    public boolean canSnowAt(ServerLevel world, Holder<Biome> biomeHolder, int x, int y, int z) {
        float f = biomeHolder.value().getBaseTemperature();
        BlockPos pos = new BlockPos(x, y, z);
        if (f <= 0.15F && y >= 0 && y < world.getMaxBuildHeight()
                && world.getLightEngine().getLayerListener(LightLayer.BLOCK).getLightValue(pos) < 10) {
            BlockState state = world.getBlockState(pos);
            return state.isAir() && Blocks.SNOW.defaultBlockState().canSurvive(world, pos)
                    || state.is(Blocks.SNOW)
                    || state.is(net.minecraft.tags.BlockTags.REPLACEABLE_BY_TREES);
        } else {
            return false;
        }
    }

    public void startWeatherRainPacket(WeatherRainManager weatherRainManager) {
        ServerLevel world = WeatherHandler.instance.getServerWorld(weatherRainManager.getDimension());
        if (world == null) {
            return;
        }
        weatherRainManager.start(world);
        WeatherMessages.sendRainCheckToDimension(weatherRainManager.getDimension(), true, false,
                weatherRainManager.getRainStrength(), weatherRainManager.getCloudyStrength());
    }

    public void stopWeatherRainPacket(WeatherRainManager weatherRainManager) {
        ServerLevel world = WeatherHandler.instance.getServerWorld(weatherRainManager.getDimension());
        if (world == null) {
            return;
        }
        weatherRainManager.stop(world);
        weatherRainManager.resetTimer();
        WeatherMessages.sendRainCheckToDimension(weatherRainManager.getDimension(), false, false, 0.0F,
                weatherRainManager.getCloudyStrength());
    }

    public void switchWeatherRainPacket(WeatherRainManager weatherRainManager) {
        ServerLevel world = WeatherHandler.instance.getServerWorld(weatherRainManager.getDimension());
        if (world == null) {
            return;
        }
        weatherRainManager.switchScript(world);
        weatherRainManager.resetTimer();
        WeatherMessages.sendRainCheckToDimension(weatherRainManager.getDimension(), weatherRainManager.isStarted(),
                false, weatherRainManager.getRainStrength(), weatherRainManager.getCloudyStrength());
    }
}
