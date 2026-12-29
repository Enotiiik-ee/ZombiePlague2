package ru.bouh.zombieplague2.gameplay;

import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingEntityUseItemEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import ru.bouh.zombieplague2.ZombiePlague2Mod;
import ru.bouh.zombieplague2.achievements.AchievementManager;
import ru.bouh.zombieplague2.player.PlayerMiscData;
import ru.bouh.zombieplague2.registry.ZpBlocks;
import ru.bouh.zombieplague2.registry.ZpItems;

/**
 * 1.7.10 PlayerManager / BlockHook / MiscHook achievement triggers that only need ported systems:
 * crafting table/furnace on craft, inventory checks each tick (uranium, iron, diamond, steel,
 * full armor), 500 zombie kills, dope items (coke/heroin/meth) on use and the brewing stand
 * (goodChemist). Not yet possible (unported systems): city / enterWorld / secretLoc (city
 * generator and world types), radiation / firstBlood / secretZombie / strongZm / pvz /
 * firstZombie / leg (EntityManager), lockpick (loot cases), grenade (ItemGrenade).
 */
@Mod.EventBusSubscriber(modid = ZombiePlague2Mod.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class ZpAchievementEvents {
    private ZpAchievementEvents() {
    }

    @SubscribeEvent
    public static void onCraft(PlayerEvent.ItemCraftedEvent event) {
        if (event.getEntity().level().isClientSide || event.getCrafting().isEmpty()) {
            return;
        }
        Item item = event.getCrafting().getItem();
        if (item == Blocks.CRAFTING_TABLE.asItem()) {
            AchievementManager.instance.triggerAchievement(AchievementManager.instance.workbench, event.getEntity());
        } else if (item == Blocks.FURNACE.asItem()) {
            AchievementManager.instance.triggerAchievement(AchievementManager.instance.furnace, event.getEntity());
        }
    }

    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || event.player.level().isClientSide) {
            return;
        }
        Player player = event.player;
        if (hasItem(player, ZpItems.URAN_MATERIAL.get()) || hasItem(player, ZpBlocks.URANIUM.get().asItem())) {
            AchievementManager.instance.triggerAchievement(AchievementManager.instance.uranium, player);
        }
        if (hasItem(player, net.minecraft.world.item.Items.IRON_INGOT)) {
            AchievementManager.instance.triggerAchievement(AchievementManager.instance.iron, player);
        }
        if (hasItem(player, net.minecraft.world.item.Items.DIAMOND)) {
            AchievementManager.instance.triggerAchievement(AchievementManager.instance.diamond, player);
        }
        if (hasItem(player, ZpItems.STEEL_INGOT.get())) {
            AchievementManager.instance.triggerAchievement(AchievementManager.instance.steel, player);
        }
        if (!player.getItemBySlot(EquipmentSlot.HEAD).isEmpty()
                && !player.getItemBySlot(EquipmentSlot.CHEST).isEmpty()
                && !player.getItemBySlot(EquipmentSlot.LEGS).isEmpty()
                && !player.getItemBySlot(EquipmentSlot.FEET).isEmpty()) {
            AchievementManager.instance.triggerAchievement(AchievementManager.instance.armored, player);
        }
        if (PlayerMiscData.getPlayerData(player).getZombiesKilled() >= 500) {
            AchievementManager.instance.triggerAchievement(AchievementManager.instance.antiZombie, player);
        }
    }

    private static boolean hasItem(Player player, Item item) {
        for (ItemStack stack : player.getInventory().items) {
            if (stack.is(item)) {
                return true;
            }
        }
        return false;
    }

    /** 1.7.10 PlayerManager.onUsed (Finish): coke / heroin / meth trigger the dope achievement. */
    @SubscribeEvent
    public static void onUseFinish(LivingEntityUseItemEvent.Finish event) {
        if (event.getEntity().level().isClientSide || !(event.getEntity() instanceof Player player)) {
            return;
        }
        Item item = event.getItem().getItem();
        if (item == ZpItems.COKE.get() || item == ZpItems.HEROIN.get() || item == ZpItems.METH.get()) {
            AchievementManager.instance.triggerAchievement(AchievementManager.instance.dope, player);
        }
    }

    /** 1.7.10 BlockHook.onBlockActivated(BlockBrewingStand): using a brewing stand. */
    @SubscribeEvent
    public static void onRightClick(PlayerInteractEvent.RightClickBlock event) {
        if (event.getLevel().isClientSide) {
            return;
        }
        Player player = event.getEntity();
        if (event.getLevel().getBlockState(event.getPos()).is(Blocks.BREWING_STAND)) {
            AchievementManager.instance.triggerAchievement(AchievementManager.instance.goodChemist, player);
        }
    }
}
