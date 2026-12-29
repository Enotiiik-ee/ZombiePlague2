package ru.bouh.zombieplague2.world.ore;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import ru.bouh.zombieplague2.registry.ZpBlocks;

/**
 * 1.7.10 world.ore.UranGen: 16 attempts per chunk at y = 1 + rand(32) only inside the radiation
 * biomes (biome_rad1 / biome_rad2); a stone block with an air neighbour becomes uranium ore.
 * The ZP biomes are not registered yet, so the feature only fires once those biomes exist.
 */
public class UranOreFeature extends Feature<NoneFeatureConfiguration> {
    public UranOreFeature() {
        super(NoneFeatureConfiguration.CODEC);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        var rand = context.random();
        ChunkPos chunk = new ChunkPos(context.origin());
        int baseX = chunk.getMinBlockX();
        int baseZ = chunk.getMinBlockZ();
        boolean placed = false;
        BlockState ore = ZpBlocks.URANIUM.get().defaultBlockState();
        for (int i = 0; i < 16; i++) {
            int x = baseX + rand.nextInt(16);
            int y = 1 + rand.nextInt(32);
            int z = baseZ + rand.nextInt(16);
            BlockPos pos = new BlockPos(x, y, z);
            Holder<Biome> biome = level.getBiome(pos);
            String id = biome.unwrapKey().map(k -> k.location().toString()).orElse("");
            if ((id.equals("zombieplague2:biome_rad1") || id.equals("zombieplague2:biome_rad2"))
                    && level.getBlockState(pos).is(Blocks.STONE) && hasAirNeighbour(level, pos)) {
                level.setBlock(pos, ore, 3);
                placed = true;
            }
        }
        return placed;
    }

    private static boolean hasAirNeighbour(WorldGenLevel level, BlockPos pos) {
        return level.getBlockState(pos.west()).isAir() || level.getBlockState(pos.east()).isAir()
                || level.getBlockState(pos.north()).isAir() || level.getBlockState(pos.south()).isAir()
                || level.getBlockState(pos.below()).isAir() || level.getBlockState(pos.above()).isAir();
    }
}
