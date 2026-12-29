package ru.bouh.zombieplague2.world.ore;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import net.minecraft.world.level.material.Fluids;
import ru.bouh.zombieplague2.registry.ZpBlocks;

/**
 * 1.7.10 world.ore.TitanGen: 16 attempts per chunk at y = 1 + rand(20); a stone block with a lava
 * neighbour becomes titan_ore, and a lava block itself becomes titan_ore.
 * (Uses the chunk's feature random instead of the 1.7.10 global Main.rand.)
 */
public class TitanOreFeature extends Feature<NoneFeatureConfiguration> {
    public TitanOreFeature() {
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
        BlockState ore = ZpBlocks.TITAN_ORE.get().defaultBlockState();
        for (int i = 0; i < 16; i++) {
            int x = baseX + rand.nextInt(16);
            int y = 1 + rand.nextInt(20);
            int z = baseZ + rand.nextInt(16);
            BlockPos pos = new BlockPos(x, y, z);
            BlockState state = level.getBlockState(pos);
            if (state.is(Blocks.STONE)) {
                if (isLava(level, pos.west()) || isLava(level, pos.east()) || isLava(level, pos.north())
                        || isLava(level, pos.south()) || isLava(level, pos.below()) || isLava(level, pos.above())) {
                    level.setBlock(pos, ore, 3);
                    placed = true;
                }
            } else if (state.getFluidState().is(Fluids.LAVA)) {
                level.setBlock(pos, ore, 3);
                placed = true;
            }
        }
        return placed;
    }

    private static boolean isLava(WorldGenLevel level, BlockPos pos) {
        return level.getBlockState(pos).getFluidState().is(Fluids.LAVA);
    }
}
