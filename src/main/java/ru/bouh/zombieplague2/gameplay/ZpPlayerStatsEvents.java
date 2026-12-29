package ru.bouh.zombieplague2.gameplay;

import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import ru.bouh.zombieplague2.registry.ZpItems;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import ru.bouh.zombieplague2.ZombiePlague2Mod;
import ru.bouh.zombieplague2.player.Hunger;
import ru.bouh.zombieplague2.player.Thirst;

/**
 * Drives the custom hunger and thirst updates server-side.
 * 1.7.10 PlayerManager.updateStats called thirst.onUpdate() and hunger.onUpdate() for every
 * non-creative player each tick and then added exhaustion for movement, effects, temperature and
 * so on; the exhaustion part belongs to the PlayerManager port (stage H) and is not included yet.
 */
@Mod.EventBusSubscriber(modid = ZombiePlague2Mod.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class ZpPlayerStatsEvents {
    private ZpPlayerStatsEvents() {
    }

    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || event.player.level().isClientSide) {
            return;
        }
        Player player = event.player;
        if (player.isCreative()) {
            return;
        }
        if (!player.isSpectator() && player.tickCount % 20 == 0) {
            ItemStack held = player.getMainHandItem();
            if (held.is(ZpItems.GPS.get())) {
                held.hurtAndBreak(1, player, p -> p.broadcastBreakEvent(InteractionHand.MAIN_HAND));
            }
        }
        if (!player.isSpectator() && player.tickCount % 100 == 0) {
            ItemStack helmet = player.getItemBySlot(EquipmentSlot.HEAD);
            if (helmet.is(ZpItems.PNV.get())) {
                helmet.hurtAndBreak(1, player, p -> p.broadcastBreakEvent(EquipmentSlot.HEAD));
            }
        }
        Thirst.getThirst(player).onUpdate();
        Hunger.getHunger(player).onUpdate();
    }
}
