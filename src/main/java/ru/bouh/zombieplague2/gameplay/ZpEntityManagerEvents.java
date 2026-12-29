package ru.bouh.zombieplague2.gameplay;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.animal.IronGolem;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import ru.bouh.zombieplague2.ZombiePlague2Mod;
import ru.bouh.zombieplague2.achievements.AchievementManager;
import ru.bouh.zombieplague2.damage.ZpDamageTypes;
import ru.bouh.zombieplague2.entity.projectile.EntityGrenadeGas;
import ru.bouh.zombieplague2.entity.zombie.AZombieBase;
import ru.bouh.zombieplague2.network.ParticleMessages;
import ru.bouh.zombieplague2.registry.ZpBlocks;
import ru.bouh.zombieplague2.registry.ZpEffects;
import ru.bouh.zombieplague2.registry.ZpItems;
import ru.bouh.zombieplague2.utils.EntityUtils;

/**
 * Port of the EntityManager.onUpdate hazard block (1.7.10 lines ~468-657): boiling water,
 * anti-zombie barrier / biome dissolving, gas / acid / toxic water / acid cloud counters with the
 * "toxin" and "acid" persistent counters, radiation stage potion effects for living entities and
 * the radiation achievement, the zombie radiation modifier ids and the "holy" counter
 * (holy water: hurts zombies, heals everything else).
 *
 * Not ported here (separate systems / not yet in the port): client-side particle effects
 * (spawnParticlesBoiling/Acid/Holy), the player-only nausea/oxygen/water branches (already in
 * ZpOxygenEvents/ZpRadiationEvents), the "poisoned" countdown and the AABB history tracking
 * (PlayerMiscData.updateAABBHistory is called later by ZpPlayerStatsEvents if ported).
 */
@Mod.EventBusSubscriber(modid = ZombiePlague2Mod.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class ZpEntityManagerEvents {
    private ZpEntityManagerEvents() {
    }

    @SubscribeEvent
    public static void onLivingTick(LivingEvent.LivingTickEvent event) {
        LivingEntity ent = event.getEntity();
        if (ent == null || !ent.isAlive() || ent.level().isClientSide) {
            return;
        }
        Level level = ent.level();
        CompoundTag data = ent.getPersistentData();
        int tick = ent.tickCount;

        // 1.7.10: players, animals and villagers in boiling water take 1 boil damage
        if ((ent instanceof Player || ent instanceof Animal || ent instanceof Villager) && isInBoilingWater(ent)) {
            ent.hurt(ZpEffectEvents.damage(level, ZpDamageTypes.BOIL), 1.0F);
        }

        // 1.7.10: non-player mobs are dissolved by anti-zombie barriers / biome or living barriers
        if (!(ent instanceof Player)) {
            boolean anti = (ent instanceof AZombieBase && isBiome(level, ent, ZombiePlague2Mod.MODID + ":biome_antiZm"))
                    || overlaps(ent, ZpBlocks.BARRIER.get());
            boolean living = overlaps(ent, ZpBlocks.LIVING_BARRIER.get());
            if (anti || living) {
                level.playSound(null, ent.getX(), ent.getY(), ent.getZ(), SoundEvents.FIRE_EXTINGUISH,
                        SoundSource.NEUTRAL, 1.0F, 0.8F);
                ParticleMessages.sendCloud(level, ent.getX(), ent.getY() + 0.5D, ent.getZ(),
                        ent.getRandom().nextGaussian() * 0.05D, ent.getRandom().nextGaussian() * 0.05D + 0.1D,
                        ent.getRandom().nextGaussian() * 0.05D, 0.8F, 1.0F, 1.0F,
                        1.2F - ent.getRandom().nextFloat() * 0.4F, 24);
                ent.discard();
                return;
            }
        }

        if (ent instanceof AZombieBase zombie) {
            int radiation = data.getInt("radiation");
            if (radiation >= 100 && radiation <= 240) {
                zombie.setModifierId(1);
            } else if (radiation > 360) {
                zombie.setModifierId(2);
            }
        } else {
            boolean cleanse = true;

            // gas: gas block, gas biome, or within 4 blocks of a started gas grenade
            if (overlaps(ent, ZpBlocks.GAS.get()) || isBiome(level, ent, ZombiePlague2Mod.MODID + ":biome_gas")
                    || isInGasGrenadeRange(ent)) {
                boolean gasmask = EntityUtils.isInArmor(ent, ZpItems.GASMASK.get(), null, null, null);
                boolean radHelmet = EntityUtils.isInArmor(ent, ZpItems.RAD_HELMET.get(), null, null, null)
                        || EntityUtils.isInArmor(ent, ZpItems.INDCOSTUME_HELMET.get(), null, null, null);
                if (ent instanceof Player player && (gasmask || radHelmet)) {
                    if (tick % (gasmask ? 80 : 20) == 0) {
                        damageHeadgear(player);
                    }
                } else {
                    data.putInt("toxin", Math.min(data.getInt("toxin") + 1, 300));
                    ent.addEffect(new MobEffectInstance(MobEffects.POISON, 300));
                    ent.addEffect(new MobEffectInstance(MobEffects.CONFUSION, 300));
                    cleanse = false;
                }
            }

            // acid block
            if (overlaps(ent, ZpBlocks.ACID_BLOCK.get())) {
                if (!(ent instanceof Player) || !EntityUtils.isInIndCostume(ent)) {
                    data.putInt("acid", data.getInt("acid") + 1);
                    ent.hurt(ZpEffectEvents.damage(level, ZpDamageTypes.ACID), 1.0F);
                    data.putInt("toxin", Math.min(data.getInt("toxin") + 1, 300));
                    cleanse = false;
                } else if (tick % 40 == 0) {
                    hurtArmor((Player) ent);
                }
            }

            // toxic water
            if (overlaps(ent, ZpBlocks.TOXICWATER_BLOCK.get())) {
                boolean protectedPlayer = ent instanceof Player
                        && (EntityUtils.isInIndCostume(ent)
                        || EntityUtils.isInArmor(ent, ZpItems.AQUALUNG_HELMET.get(), ZpItems.AQUALUNG_CHESTPLATE.get(),
                        ZpItems.AQUALUNG_LEGGINGS.get(), ZpItems.AQUALUNG_BOOTS.get())
                        || EntityUtils.isInRadSuit(ent));
                if (!protectedPlayer) {
                    data.putInt("toxin", Math.min(data.getInt("toxin") + 1, 300));
                    cleanse = false;
                } else if (tick % 60 == 0) {
                    hurtArmor((Player) ent);
                }
            }

            // acid cloud / acid biome
            if (isBiome(level, ent, ZombiePlague2Mod.MODID + ":biome_acid") || overlaps(ent, ZpBlocks.ACID_CLOUD.get())) {
                if (ent instanceof Player player && EntityUtils.isInIndCostume(player)) {
                    if (tick % 40 == 0) {
                        hurtArmor(player);
                    }
                } else {
                    if (tick % 8 == 0) {
                        data.putInt("acid", data.getInt("acid") + 1);
                    }
                    if (tick % 2 == 0) {
                        data.putInt("toxin", Math.min(data.getInt("toxin") + 1, 300));
                    }
                    cleanse = false;
                }
            }

            // high toxin levels
            if (data.getInt("toxin") >= 150) {
                ent.addEffect(new MobEffectInstance(MobEffects.HUNGER, 600));
                ent.addEffect(new MobEffectInstance(ZpEffects.DEHYDRATION.get(), 600));
                ent.addEffect(new MobEffectInstance(MobEffects.POISON, 300));
            }
            if (cleanse && data.getInt("toxin") > 0) {
                data.putInt("toxin", data.getInt("toxin") - 1);
            }

            // radiation stage effects
            int radiation = data.getInt("radiation");
            if (radiation >= 100 && radiation < 180) {
                if (ent instanceof Player player) {
                    AchievementManager.instance.triggerAchievement(AchievementManager.instance.radiation, player);
                }
                ent.addEffect(new MobEffectInstance(MobEffects.HUNGER, 2400));
                ent.addEffect(new MobEffectInstance(ZpEffects.DEHYDRATION.get(), 2400));
            } else if (radiation >= 180 && radiation < 240) {
                ent.addEffect(new MobEffectInstance(MobEffects.HUNGER, 6000));
                ent.addEffect(new MobEffectInstance(ZpEffects.DEHYDRATION.get(), 6000));
                ent.addEffect(new MobEffectInstance(MobEffects.CONFUSION, 6000));
            } else if (radiation >= 240 && radiation < 360) {
                ent.addEffect(new MobEffectInstance(MobEffects.POISON, 2400));
                ent.addEffect(new MobEffectInstance(MobEffects.HUNGER, 6000));
                ent.addEffect(new MobEffectInstance(ZpEffects.DEHYDRATION.get(), 6000));
                ent.addEffect(new MobEffectInstance(MobEffects.CONFUSION, 6000));
                ent.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 3600));
            } else if (radiation >= 360) {
                ent.addEffect(new MobEffectInstance(ZpEffects.BLEEDING.get(), 2400, 2));
                ent.addEffect(new MobEffectInstance(MobEffects.HUNGER, 6000));
                ent.addEffect(new MobEffectInstance(ZpEffects.DEHYDRATION.get(), 6000));
                ent.addEffect(new MobEffectInstance(MobEffects.CONFUSION, 6000));
                ent.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 6000));
            }
            if (radiation >= 50 && tick % 100 == 0 && ent.getRandom().nextFloat() <= radiation * 1.0E-5F
                    && !ent.hasEffect(ZpEffects.ZOMBIE_PLAGUE.get())) {
                ent.addEffect(new MobEffectInstance(ZpEffects.ZOMBIE_PLAGUE.get(), 21600));
            }
        }

        // holy water counter: damages zombies, heals everything else, decays by 1 each tick
        if (data.getInt("holy") > 0) {
            if (ent instanceof AZombieBase) {
                ent.hurt(ent.damageSources().generic(), 15.0F);
            } else {
                ent.heal(1.0F);
            }
            data.putInt("holy", data.getInt("holy") - 1);
        }

        // acid counter
        if (data.getInt("acid") > 0) {
            boolean inLiquid = overlaps(ent, Blocks.WATER) || overlaps(ent, ZpBlocks.TOXICWATER_BLOCK.get());
            int acidCd = !inLiquid ? 2 : 1;
            if (tick % acidCd == 0) {
                data.putInt("acid", data.getInt("acid") - 1);
            }
            if (ent instanceof Player player) {
                if (EntityUtils.isInIndCostume(player)) {
                    if (data.getInt("acid") % 6 == 0) {
                        hurtArmor(player);
                    }
                } else if (tick % 2 == 0) {
                    damageAllItems(player);
                }
            } else if (ent instanceof IronGolem) {
                ent.hurt(ent.damageSources().generic(), 10.0F);
            }
        }
    }

    private static boolean overlaps(LivingEntity entity, Block block) {
        AABB box = entity.getBoundingBox();
        BlockPos min = BlockPos.containing(box.minX, box.minY, box.minZ);
        BlockPos max = new BlockPos(Mth.floor(box.maxX + 0.999D) - 1,
                Mth.floor(box.maxY + 0.999D) - 1, Mth.floor(box.maxZ + 0.999D) - 1);
        for (BlockPos pos : BlockPos.betweenClosed(min, max)) {
            if (entity.level().getBlockState(pos).is(block)) {
                return true;
            }
        }
        return false;
    }

    private static boolean isBiome(Level level, LivingEntity entity, String id) {
        Holder<Biome> biome = level.getBiome(entity.blockPosition());
        return biome.unwrapKey().map(k -> k.location().toString()).map(id::equals).orElse(false);
    }

    private static boolean isInGasGrenadeRange(LivingEntity entity) {
        return !entity.level().getEntitiesOfClass(EntityGrenadeGas.class,
                entity.getBoundingBox().inflate(4.0D), EntityGrenadeGas::isStarted).isEmpty();
    }

    /** 1.7.10 EntityManager.isInBoilingWater: water above lava/fire with stone or iron below it. */
    private static boolean isInBoilingWater(LivingEntity entity) {
        Level level = entity.level();
        AABB box = entity.getBoundingBox();
        int x1 = Mth.floor(box.minX);
        int x2 = Mth.floor(box.maxX + 0.999D);
        int y1 = Mth.floor(box.minY);
        int y2 = Mth.floor(box.maxY + 0.999D);
        int z1 = Mth.floor(box.minZ);
        int z2 = Mth.floor(box.maxZ + 0.999D);
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        for (int x = x1; x < x2; x++) {
            for (int y = y1; y < y2; y++) {
                for (int z = z1; z < z2; z++) {
                    if (level.getFluidState(pos.set(x, y, z)).is(FluidTags.WATER)) {
                        return isBoilingWater(level, x, y, z) || isBoilingWater(level, x, y - 1, z);
                    }
                }
            }
        }
        return false;
    }

    private static boolean isBoilingWater(Level level, int x, int y, int z) {
        if (!level.getFluidState(new BlockPos(x, y, z)).is(FluidTags.WATER)) {
            return false;
        }
        BlockState twoBelow = level.getBlockState(new BlockPos(x, y - 2, z));
        boolean hot = twoBelow.is(Blocks.FIRE) || twoBelow.getFluidState().is(FluidTags.LAVA);
        if (!hot) {
            return false;
        }
        BlockState oneBelow = level.getBlockState(new BlockPos(x, y - 1, z));
        return oneBelow.is(BlockTags.BASE_STONE_OVERWORLD) || oneBelow.is(Blocks.IRON_BLOCK);
    }

    private static void damageHeadgear(Player player) {
        ItemStack helmet = player.getItemBySlot(EquipmentSlot.HEAD);
        if (!helmet.isEmpty()) {
            helmet.hurtAndBreak(1, player, p -> p.broadcastBreakEvent(EquipmentSlot.HEAD));
        }
    }

    private static void hurtArmor(Player player) {
        player.getInventory().hurtArmor(player.damageSources().generic(), 4.0F, new int[] {0, 1, 2, 3});
    }

    /** 1.7.10 EntityManager.damageAllItems: acid burns every inventory item 1 durability (no poison/bandage). */
    private static void damageAllItems(Player player) {
        for (ItemStack stack : player.getInventory().items) {
            if (stack.isEmpty()) {
                continue;
            }
            if (stack.is(ZpItems.POISON.get()) || stack.is(ZpItems.MILITARY_BANDAGE.get())) {
                continue;
            }
            stack.hurtAndBreak(1, player, ignored -> { });
        }
        hurtArmor(player);
    }
}
