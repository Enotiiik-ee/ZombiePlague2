package ru.bouh.zombieplague2.items;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.PickaxeItem;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import ru.bouh.zombieplague2.registry.ZpBlocks;
import ru.bouh.zombieplague2.registry.ZpSounds;

public final class SpecialMeleeItems {
    private SpecialMeleeItems() {
    }

    public static final class Ripper extends SwordItem {
        public Ripper(Properties properties) {
            super(ZpTiers.RIPPER, 3, -2.4F, properties);
        }

        @Override
        public boolean hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
            playHit(target, ZpSounds.SAW.get());
            return super.hurtEnemy(stack, target, attacker);
        }
    }

    public static final class Inferno extends SwordItem {
        public Inferno(Properties properties) {
            super(ZpTiers.INFERNO, 3, -2.4F, properties);
        }

        @Override
        public float getDestroySpeed(ItemStack stack, BlockState state) {
            if (state.is(Blocks.COBWEB)) return 15.0F;
            if (state.is(ZpBlocks.SCRAP.get())) return 3.0F;
            return super.getDestroySpeed(stack, state);
        }

        @Override
        public boolean isCorrectToolForDrops(BlockState state) {
            return state.is(ZpBlocks.SCRAP.get()) || state.is(Blocks.COBWEB);
        }

        @Override
        public boolean hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
            if (!target.level().isClientSide) target.setSecondsOnFire(3);
            return super.hurtEnemy(stack, target, attacker);
        }
    }

    public static final class Mjolnir extends PickaxeItem {
        public Mjolnir(Properties properties) {
            super(ZpTiers.MJOLNIR, 1, -2.8F, properties);
        }

        @Override
        public boolean hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
            if (target.level() instanceof ServerLevel level) {
                target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 100));
                playHit(target, ZpSounds.ELECTRO.get());
                // 1.7.10 ItemMjolnir.onEntityHit: ParticleSpark(entity id) to all around 256
                ru.bouh.zombieplague2.network.ParticleMessages.sendSpark(level, target);
            }
            return super.hurtEnemy(stack, target, attacker);
        }
    }

    private static void playHit(LivingEntity target, SoundEvent sound) {
        if (!target.level().isClientSide) {
            target.level().playSound(null, target.getX(), target.getY(), target.getZ(), sound,
                    SoundSource.PLAYERS, 1.0F, 0.9F + target.getRandom().nextFloat() * 0.1F);
        }
    }
}
