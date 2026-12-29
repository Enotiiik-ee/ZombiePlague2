package ru.bouh.zombieplague2.blocks.gas;

import net.minecraft.core.BlockPos;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import ru.bouh.zombieplague2.utils.EntityUtils;

import java.util.List;
import java.util.function.Supplier;

/**
 * 1.7.10 BlockInstantEffect (gas blocks "virus" and "hunger"):
 * every living entity inside that does not wear the full radiation suit (rad_*) or the full
 * industrial costume (indcostume_*) receives the configured potion effects.
 * update = false: an effect is applied only if the entity does not already have it;
 * update = true: the effect is always (re)applied.
 *
 * <p>Effect references are suppliers because blocks are registered before mob effects.
 */
public class InstantEffectGasBlock extends GasBlock {
    public record EffectSpec(Supplier<MobEffect> effect, int duration, int amplifier) {
    }

    private final boolean update;
    private final List<EffectSpec> effects;

    public InstantEffectGasBlock(Properties properties, boolean update, EffectSpec... effects) {
        super(properties);
        this.update = update;
        this.effects = List.of(effects);
    }

    @Override
    public void entityInside(BlockState state, Level level, BlockPos pos, Entity entity) {
        if (level.isClientSide || !(entity instanceof LivingEntity living)) {
            return;
        }
        if (EntityUtils.isInRadSuit(living) || EntityUtils.isInIndCostume(living)) {
            return;
        }
        for (EffectSpec spec : this.effects) {
            MobEffect effect = spec.effect().get();
            if (this.update || !living.hasEffect(effect)) {
                living.addEffect(new MobEffectInstance(effect, spec.duration(), spec.amplifier()));
            }
        }
    }
}
