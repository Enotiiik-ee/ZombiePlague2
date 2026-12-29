package ru.bouh.zombieplague2.items.gun.tracer;

import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.decoration.HangingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.vehicle.Boat;
import net.minecraft.world.entity.vehicle.Minecart;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.entity.item.PrimedTnt;
import ru.bouh.zombieplague2.damage.ZpDamageSources;
import ru.bouh.zombieplague2.moving.MovingUtils;
import ru.bouh.zombieplague2.network.GunMessages;
import ru.bouh.zombieplague2.registry.ZpSounds;
import ru.bouh.zombieplague2.utils.EntityUtils;
import ru.bouh.zombieplague2.utils.PluginUtils;

/**
 * 1.7.10 ru.BouH_.items.gun.tracer.RegisterHit: applies a bullet hit.
 * Server logic ported: block impact sounds by block sound type (1.7.10 material branches:
 * metal1 / concrete1 / wood1 / impact1 / dirt1), TNT trigger, hanging/boat/minecart handling,
 * living damage with distance falloff, mob multiplier, armour and protection-enchant reduction,
 * headshot check (players and villagers; AZombieBase is stage F), bullet damage sources.
 * Deferred: PacketHitscanBlockC / PacketHitscanEntC broadcasts (network subbatch),
 * spawnBulletHitParticles / spawnBulletBlood (client FX subbatch, particle entities are stage F).
 */
public class RegisterHit {
    public static void registerHit(
            Player player,
            int maxDistance,
            int effectiveDistance,
            int blockX,
            int blockY,
            int blockZ,
            double x,
            double y,
            double z,
            int side,
            Entity ent,
            int damage
    ) {
        Level world = player.level();
        BlockPos blockPos = new BlockPos(blockX, blockY, blockZ);
        BlockState inTile = world.getBlockState(blockPos);
        if (!world.isClientSide) {
            if (ent == null) {
                // 1.7.10: NetworkHandler.sendToAllAround(new PacketHitscanBlockC(... drawTracersForAll), 400).
                GunMessages.broadcastHitscanBlock(world, player.getId(), blockX, blockY, blockZ, side, x, y, z);
                if (!PluginUtils.isInPrivate2(world, blockX, blockY, blockZ) && inTile.is(Blocks.TNT)) {
                    world.setBlock(blockPos, Blocks.AIR.defaultBlockState(), 3);
                    // 1.7.10: BlockTNT.explode(world, x, y, z, 1, player) — a primed TNT with 1-tick fuse.
                    PrimedTnt tnt = new PrimedTnt(world, blockX + 0.5D, blockY, blockZ + 0.5D, player);
                    tnt.setFuse(1);
                    world.addFreshEntity(tnt);
                }
                if (side >= 0 && inTile.getFluidState().isEmpty() && !inTile.isAir()) {
                    SoundEvent sound = impactSound(inTile);
                    if (sound != null) {
                        world.playSound(null, blockX + 0.5D, blockY + 0.5D, blockZ + 0.5D, sound,
                                SoundSource.BLOCKS, 1.0F, 1.2F / (world.random.nextFloat() * 0.2F + 0.9F));
                    }
                }
            } else if (ent.isAlive()) {
                if (ent instanceof HangingEntity && !PluginUtils.isInPrivate(ent)) {
                    ent.discard();
                }
                if ((ent instanceof Boat || ent instanceof Minecart) && !PluginUtils.isInPrivate(ent)) {
                    ent.hurt(world.damageSources().generic(), world.random.nextInt(3) + 1);
                }
                if (ent instanceof LivingEntity living) {
                    double distance = player.distanceTo(ent);
                    float distanceMultiplier = Mth.clamp((float) ((maxDistance - distance) / (maxDistance - effectiveDistance)), 0.1F, 1.0F);
                    float mobMultiplier = ent instanceof Player ? 1.0F : 0.5F;
                    damageEntity(
                            player,
                            living,
                            (float) Math.max(EntityUtils.armorCalculations(damage * mobMultiplier * distanceMultiplier, ent) - calcEnchant(player), 1.0),
                            x, y, z
                    );
                }
            }
        }
    }

    /**
     * 1.7.10 sound choice was by block material: iron/anvil → metal1, stone → concrete1,
     * wood → wood1, sand/grass/ground/plants → dirt1, everything else → impact1.
     * The port uses the block SoundType for the same grouping.
     */
    private static SoundEvent impactSound(BlockState state) {
        SoundType type = state.getSoundType();
        if (type == SoundType.METAL) {
            return ZpSounds.METAL1.get();
        } else if (type == SoundType.STONE) {
            return ZpSounds.CONCRETE1.get();
        } else if (type == SoundType.WOOD) {
            return ZpSounds.WOOD1.get();
        } else if (type == SoundType.SAND || type == SoundType.GRAVEL || type == SoundType.GRASS
                || type == SoundType.SWEET_BERRY_BUSH) {
            return ZpSounds.DIRT1.get();
        }
        return ZpSounds.IMPACT1.get();
    }

    public static void damageEntity(Player player, LivingEntity ent, float damage, double x, double y, double z) {
        if (ent instanceof Player entityPlayer) {
            if (!PluginUtils.canDamage(ent, player) || !PluginUtils.canDamage(player, ent)) {
                return;
            }
            // 1.7.10: entityPlayer.inventory.damageArmor(4.0F).
            entityPlayer.getInventory().hurtArmor(entityPlayer.damageSources().generic(), 4.0F, new int[]{0, 1, 2, 3});
        }
        boolean flag = checkHeadShot(ent, y);
        // 1.7.10: NetworkHandler.sendToAllAround(new PacketHitscanEntC(...), 400).
        GunMessages.broadcastHitscanEnt(ent.level(), ent, player.getId(), ent.getId(), flag, x, y, z);
        if (flag) {
            ent.hurt(ZpDamageSources.bulletHeadshot(ent.level(), player),
                    damage + EntityUtils.armorCalculationsId(10.0F, ent, 1));
        } else {
            ent.hurt(ZpDamageSources.bullet(ent.level(), player), damage);
        }
        ent.invulnerableTime = 0;
    }

    /** 1.7.10 EnchantmentHelper.getEnchantmentLevel(Enchantment.protection) summed over the 4 armour pieces, floor(x * 0.5). */
    public static double calcEnchant(LivingEntity entityLivingBase) {
        int i1 = EnchantmentHelper.getItemEnchantmentLevel(Enchantments.ALL_DAMAGE_PROTECTION, entityLivingBase.getItemBySlot(EquipmentSlot.HEAD));
        int i2 = EnchantmentHelper.getItemEnchantmentLevel(Enchantments.ALL_DAMAGE_PROTECTION, entityLivingBase.getItemBySlot(EquipmentSlot.CHEST));
        int i3 = EnchantmentHelper.getItemEnchantmentLevel(Enchantments.ALL_DAMAGE_PROTECTION, entityLivingBase.getItemBySlot(EquipmentSlot.LEGS));
        int i4 = EnchantmentHelper.getItemEnchantmentLevel(Enchantments.ALL_DAMAGE_PROTECTION, entityLivingBase.getItemBySlot(EquipmentSlot.FEET));
        return Mth.floor((i1 + i2 + i3 + i4) * 0.5F);
    }

    private static final net.minecraft.util.RandomSource RAND = net.minecraft.util.RandomSource.create();

    /** 1.7.10 calcRanFl: (rand.nextFloat() - rand.nextFloat()) * mul (used by the client blood FX). */
    public static float calcRanFl(float mul) {
        return (RAND.nextFloat() - RAND.nextFloat()) * mul;
    }

    /**
     * 1.7.10 checkHeadShot: target is a player (not swimming), an AZombieBase with canReceiveHeadshot
     * (stage F) or a villager, and the hit point is above posY + height - 0.45.
     */
    public static boolean checkHeadShot(LivingEntity entityLivingBase, double y) {
        return (entityLivingBase instanceof Player
                || entityLivingBase instanceof net.minecraft.world.entity.npc.Villager)
                && (!(entityLivingBase instanceof Player) || !MovingUtils.isSwimming((Player) entityLivingBase))
                ? y > entityLivingBase.getY() + entityLivingBase.getBbHeight() - 0.45F
                : false;
    }
}
