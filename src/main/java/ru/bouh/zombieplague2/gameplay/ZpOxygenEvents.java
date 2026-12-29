package ru.bouh.zombieplague2.gameplay;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import ru.bouh.zombieplague2.ZombiePlague2Mod;
import ru.bouh.zombieplague2.registry.ZpItems;
import ru.bouh.zombieplague2.registry.ZpBlocks;
import ru.bouh.zombieplague2.registry.ZpEffects;
import ru.bouh.zombieplague2.registry.ZpSounds;
import ru.bouh.zombieplague2.player.Hunger;
import ru.bouh.zombieplague2.player.Thirst;
import net.minecraft.sounds.SoundSource;
import ru.bouh.zombieplague2.utils.EntityUtils;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.PacketDistributor;
import ru.bouh.zombieplague2.network.NauseaMsg;
import ru.bouh.zombieplague2.network.ZpNetwork;

/** Server-side oxygen supply from the 1.7.10 EntityManager water branch. */
@Mod.EventBusSubscriber(modid = ZombiePlague2Mod.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class ZpOxygenEvents {
    private ZpOxygenEvents() {
    }

    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        Player player = event.player;
        if (event.phase != TickEvent.Phase.END || player.level().isClientSide
                || player.isSpectator() || !player.isAlive()) return;
        CompoundTag data = player.getPersistentData();
        if (player.isCreative()) {
            if (data.getInt("nausea") != 0) data.putInt("nausea", 0);
            return;
        }
        updateNausea(player, data, player.isEyeInFluid(FluidTags.WATER) && !supplyAir(player));
    }

    private static boolean supplyAir(Player player) {
        if (EntityUtils.isInIndCostume(player) || EntityUtils.isInArmor(player,
                ZpItems.AQUALUNG_HELMET.get(), ZpItems.AQUALUNG_CHESTPLATE.get(),
                ZpItems.AQUALUNG_LEGGINGS.get(), ZpItems.AQUALUNG_BOOTS.get())) {
            for (ItemStack stack : player.getInventory().items) {
                if (!stack.is(ZpItems.OXYGEN.get())) continue;
                if (player.tickCount % 60 == 0) {
                    player.setAirSupply(300);
                    stack.hurtAndBreak(1, player, ignored -> {});
                }
                if (player.tickCount % 300 == 0) {
                    player.getInventory().hurtArmor(player.damageSources().generic(), 4.0F, new int[] {0, 1, 2, 3});
                }
                return true;
            }
        }
        return false;
    }

    private static void updateNausea(Player player, CompoundTag data, boolean unprotectedInWater) {
        int tick = player.tickCount;
        int previous = data.getInt("nausea");
        int nausea = previous;
        if (unprotectedInWater && tick % 10 == 0) {
            if (nausea >= 80) player.addEffect(new MobEffectInstance(MobEffects.CONFUSION, 100));
            nausea++;
        }
        boolean toxicWater = ZpRadiationEvents.overlaps(player, ZpBlocks.TOXICWATER_BLOCK.get());
        if (toxicWater && tick % 2 == 0) nausea++;
        int radiation = data.getInt("radiation");
        if (radiation >= 20 && tick % Math.max(300.0F - radiation * 0.5F, 10.0F) == 0.0F) nausea++;
        if (!unprotectedInWater && !toxicWater && radiation < 20 && tick % 10 == 0 && nausea > 0) nausea--;

        if (nausea >= 100) {
            if (player instanceof ServerPlayer) {
                ZpNetwork.CHANNEL.send(PacketDistributor.NEAR.with(() ->
                                new PacketDistributor.TargetPoint(player.getX(), player.getY(), player.getZ(), 256.0,
                                        player.level().dimension())),
                        new NauseaMsg(player.getId()));
            }
            player.level().playSound(null, player.getX(), player.getY(), player.getZ(), ZpSounds.NAUSEA.get(),
                    SoundSource.PLAYERS, 3.0F, 0.8F + player.getRandom().nextFloat() * 0.2F);
            Thirst.getThirst(player).removeThirst(75);
            Hunger.getHunger(player).removeHunger(50);
            player.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 200));
            player.addEffect(new MobEffectInstance(MobEffects.HUNGER, 300));
            player.addEffect(new MobEffectInstance(ZpEffects.DEHYDRATION.get(), 300));
            nausea = 0;
        } else if (nausea >= 50) {
            MobEffectInstance effect = player.getEffect(MobEffects.CONFUSION);
            if (effect == null || effect.getDuration() <= 120) {
                player.addEffect(new MobEffectInstance(MobEffects.CONFUSION, 120));
            }
        }
        if (nausea != previous) data.putInt("nausea", nausea);
    }
}
