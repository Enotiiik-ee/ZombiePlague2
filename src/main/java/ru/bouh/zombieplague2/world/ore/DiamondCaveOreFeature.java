package ru.bouh.zombieplague2.world.ore;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

/**
 * 1.7.10 world.ore.DiamondGen: 16 attempts per chunk at y = 1 + rand(18); a stone block with an
 * air neighbour becomes vanilla diamond ore (so diamonds only appear next to caves).
 */
public class DiamondCaveOreFeature extends Feature<NoneFeatureConfiguration> {
    public DiamondCaveOreFeature() {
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
        for (int i = 0; i < 16; i++) {
            int x = baseX + rand.nextInt(16);
            int y = 1 + rand.nextInt(18);
            int z = baseZ + rand.nextInt(16);
            BlockPos pos = new BlockPos(x, y, z);
            if (level.getBlockState(pos).is(Blocks.STONE) && hasAirNeighbour(level, pos)) {
                level.setBlock(pos, Blocks.DIAMOND_ORE.defaultBlockState(), 3);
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
