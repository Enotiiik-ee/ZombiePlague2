package ru.bouh.zombieplague2.gameplay;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import ru.bouh.zombieplague2.ZombiePlague2Mod;
import ru.bouh.zombieplague2.damage.ZpDamageTypes;
import ru.bouh.zombieplague2.registry.ZpEffects;

/**
 * Event-driven behaviour of the 1.7.10 potion effects (EffectZombiePlague, EffectBleeding,
 * EffectAdrenaline).
 */
@Mod.EventBusSubscriber(modid = ZombiePlague2Mod.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class ZpEffectEvents {
    private ZpEffectEvents() {
    }

    public static DamageSource damage(Level level, ResourceKey<DamageType> key) {
        return new DamageSource(level.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(key));
    }

    /**
     * 1.7.10 EffectZombiePlague.onEntityUpdate: while the plague runs out, the entity gets
     * mining fatigue (last 16000 ticks), slowness (12000), nausea (6000), coughs like a zombie
     * every 60 ticks, and dies with 100 damage from "virus" when the last tick is reached.
     */
    @SubscribeEvent
    public static void onLivingTick(LivingEvent.LivingTickEvent event) {
        LivingEntity entity = event.getEntity();
        Level level = entity.level();
        if (level.isClientSide) {
            return;
        }
        MobEffectInstance plague = entity.getEffect(ZpEffects.ZOMBIE_PLAGUE.get());
        if (plague != null && entity.isAlive()) {
            int duration = plague.getDuration();
            if (duration <= 16000 && duration % 60 == 0 && level.random.nextBoolean()) {
                // 1.7.10: world.playSoundAtEntity(entity, "mob.zombie.say", 1.0F, 0.9F + rnd * 0.1F)
                level.playSound(null, entity.getX(), entity.getY(), entity.getZ(), SoundEvents.ZOMBIE_AMBIENT,
                        SoundSource.HOSTILE, 1.0F, 0.9F + level.random.nextFloat() * 0.1F);
            }
            if (duration <= 16000) {
                entity.addEffect(new MobEffectInstance(MobEffects.DIG_SLOWDOWN, 600));      // 1.7.10 id 4
            }
            if (duration <= 12000) {
                entity.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 600)); // 1.7.10 id 2
            }
            if (duration <= 6000) {
                entity.addEffect(new MobEffectInstance(MobEffects.CONFUSION, 600));          // 1.7.10 id 9
            }
            if (duration == 1) {
                entity.hurt(damage(level, ZpDamageTypes.VIRUS), 100.0F);
            }
        }

        // 1.7.10 EffectBleeding.onEntityUpdate: players bleed for (amplifier + 1) damage every
        // (40 / (amplifier + 1)) ticks
        if (entity instanceof Player player) {
            MobEffectInstance bleeding = player.getEffect(ZpEffects.BLEEDING.get());
            if (bleeding != null) {
                int amplifier = bleeding.getAmplifier();
                if (player.tickCount % (40 / (amplifier + 1)) == 0) {
                    player.hurt(damage(level, ZpDamageTypes.BLOOD), amplifier + 1);
                }
            }
        }
    }

    /**
     * 1.7.10 EffectAdrenaline.onHurt: when a player with adrenaline hits an entity, the victim's
     * hurt resistance timer is set to 18 (quicker successive hits).
     */
    @SubscribeEvent
    public static void onLivingHurt(LivingHurtEvent event) {
        if (event.getSource().getEntity() instanceof Player player && player.hasEffect(ZpEffects.ADRENALINE.get())) {
            // 1.7.10: ev.entityLiving.hurtResistantTime = 18
            event.getEntity().invulnerableTime = 18;
        }
        // 1.7.10 EntityManager.onHurt: ParticleBlood2 to all around 256 when amount > 0,
        // projectile / no attacker / canDamage(attacker, victim), excluding drown and starve.
        LivingEntity victim = event.getEntity();
        DamageSource source = event.getSource();
        if (!victim.level().isClientSide && event.getAmount() > 0.0F
                && (source.is(net.minecraft.tags.DamageTypeTags.IS_PROJECTILE) || source.getEntity() == null
                        || ru.bouh.zombieplague2.utils.PluginUtils.canDamage(source.getEntity(), victim))
                && !source.is(net.minecraft.world.damagesource.DamageTypes.DROWN)
                && !source.is(net.minecraft.world.damagesource.DamageTypes.STARVE)) {
            ru.bouh.zombieplague2.network.ParticleMessages.sendBlood2(victim.level(), victim);
        }
    }
}
