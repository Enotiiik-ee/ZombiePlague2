package ru.bouh.zombieplague2.blocks.gas;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import org.joml.Vector3f;

/**
 * 1.7.10 BlockGas / BlockAcidCloud client particles:
 * BlockGas: 2% per tick a coloured cloud (0.3, 0.8, 0.3) drifting up, size 1.2 - rnd * 0.4;
 * BlockAcidCloud: 2% a pale cloud (0.85, 1.0, 0.85), 0.1% the "fizz" sound (1.0, 1.4 + rnd * 0.1).
 * The 1.7.10 custom coloured-cloud entity is approximated with vanilla DUST particles.
 */
public class CloudGasBlock extends GasBlock {
    private final DustParticleOptions particle;
    private final boolean acidSound;

    public CloudGasBlock(Properties properties, float r, float g, float b, boolean acidSound) {
        super(properties);
        this.particle = new DustParticleOptions(new Vector3f(r, g, b), 1.2F);
        this.acidSound = acidSound;
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (random.nextFloat() < 0.02F) {
            level.addParticle(this.particle, pos.getX() + random.nextFloat(), pos.getY() + random.nextFloat(),
                    pos.getZ() + random.nextFloat(), 0.0D, this.acidSound ? 0.0D : 0.1D, 0.0D);
        }
        if (this.acidSound && random.nextFloat() < 0.001F) {
            // 1.7.10: SoundUtils.playClientSound(x, y, z, "random.fizz", 1.0F, rnd * 0.1F + 1.4F)
            level.playLocalSound(pos.getX(), pos.getY(), pos.getZ(), SoundEvents.FIRE_EXTINGUISH, SoundSource.BLOCKS,
                    1.0F, random.nextFloat() * 0.1F + 1.4F, false);
        }
    }
}
