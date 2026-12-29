package ru.bouh.zombieplague2.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import ru.bouh.zombieplague2.ZombiePlague2Mod;
import ru.bouh.zombieplague2.items.gun.base.AGunBase;
import ru.bouh.zombieplague2.items.gun.base.EnumFireModes;
import ru.bouh.zombieplague2.network.GunMessages;
import ru.bouh.zombieplague2.network.PickUpMsg;
import ru.bouh.zombieplague2.network.ZpNetwork;

/**
 * 1.7.10 ru.BouH_.items.gun.events.ClientGunEvent: client tick decrements cdShoot, mouse left
 * triggers shootPacket (once per press unless AUTO), keyReload/keyUnReload trigger reloadPacket
 * (or PacketReloadInterrupt when the gun can interrupt the reload animation).
 */
@OnlyIn(Dist.CLIENT)
@Mod.EventBusSubscriber(modid = ZombiePlague2Mod.MODID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class ZpClientGunEvents {
    private static boolean isDown;
    private static int currentItem;

    private ZpClientGunEvents() {
    }

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.START) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer player = mc.player;
        if (player == null) {
            return;
        }
        ItemStack stack = player.getMainHandItem();
        CompoundTag data = player.getPersistentData();
        if (data.getInt("cdShoot") > 0) {
            data.putInt("cdShoot", data.getInt("cdShoot") - 1);
        }
        if (currentItem != player.getInventory().selected) {
            currentItem = player.getInventory().selected;
            isDown = true;
        }
        if (mc.screen == null) {
            if (!stack.isEmpty() && stack.getItem() instanceof AGunBase gun) {
                if (mc.mouseHandler.isLeftPressed() && !isDown) {
                    if (gun.getCurrentFireMode(stack) != EnumFireModes.SAFE) {
                        gun.shootPacket(stack, player);
                    }
                    if (gun.getCurrentFireMode(stack) != EnumFireModes.AUTO) {
                        isDown = true;
                    }
                }
            }
            if (!mc.mouseHandler.isLeftPressed() && isDown) {
                isDown = false;
            }
        } else {
            isDown = true;
        }
        if (!stack.isEmpty() && stack.getItem() instanceof AGunBase gun) {
            if (mc.screen == null && ZpClientGunKeys.KEY_SWITCH.consumeClick()) {
                gun.switchFireMode(stack);
                ZpNetwork.CHANNEL.sendToServer(new GunMessages.SwitchFireMode());
            }
            if (mc.screen == null && ZpClientGunKeys.KEY_SEE_GUN.consumeClick()) {
                if (!ZpGunRenderState.isScoping() && !gun.isInReloadingAnim(player)) {
                    mc.setScreen(new ZpModulesScreen());
                }
            }
            boolean unReload = ZpClientGunKeys.KEY_UNRELOAD.consumeClick();
            boolean reload = ZpClientGunKeys.KEY_RELOAD.consumeClick();
            if (reload || unReload) {
                if (checkGunToInterrupt(player, stack)) {
                    gun.reloadPacket(stack, player, unReload);
                }
            }
            if (mc.screen == null && mc.mouseHandler.isRightPressed() && canStartScoping(mc, player, stack, gun)) {
                if (!ZpGunRenderState.isScoping()) {
                    ZpGunRenderState.setTicksAfterScoping(3);
                }
                ZpGunRenderState.startScopeAnimation();
            } else {
                ZpGunRenderState.stopScopeAnimation();
            }
        } else {
            ZpGunRenderState.stopScopeAnimation();
        }
        ZpGunRenderState.tick(player, stack);
        // 1.7.10 ClientHandler: ItemChecker.updateItemPickingUp every client tick.
        ZpItemPicker.updateItemPickingUp();
        // 1.7.10 ClientGunEvent.onPress: the F key picks up the item selected under the crosshair.
        // Note: keySwapOffhand is unbound from F once (onLoggingIn), otherwise vanilla F also
        // swaps the main/off hand on the same key press (the item "flies" into the second hand).
        if (mc.screen == null && ZpClientGunKeys.KEY_PICK.consumeClick()) {
            if (ZpItemPicker.selectedItem != null) {
                ZpNetwork.CHANNEL.sendToServer(new PickUpMsg.PickUp(ZpItemPicker.selectedItem.getId()));
            }
        }
    }

    /**
     * 1.7.10 has no "swap items in hands" key on F (the F key is keyPick), while 1.20.1 binds
     * Options.keySwapOffhand to F by default: pressing F picked up the item and swapped hands at
     * the same time. When the vanilla binding is still the untouched default F, unbind it so
     * that F only picks up the item under the crosshair. A custom user binding is left alone.
     */
    private static void disableVanillaSwapOffhandOnF(Minecraft mc) {
        if (mc.options == null) {
            return;
        }
        net.minecraft.client.KeyMapping swap = mc.options.keySwapOffhand;
        if (swap != null && swap.getKey() != null
                && swap.getKey().getValue() == com.mojang.blaze3d.platform.InputConstants.KEY_F) {
            swap.setKey(com.mojang.blaze3d.platform.InputConstants.UNKNOWN);
        }
    }

    /** 1.7.10 EntityManager player join: PacketClientSettings is re-sent on entering the world. */
    @SubscribeEvent
    public static void onLoggingIn(net.minecraftforge.client.event.ClientPlayerNetworkEvent.LoggingIn event) {
        disableVanillaSwapOffhandOnF(Minecraft.getInstance());
        ru.bouh.zombieplague2.options.ZpSettings.sendSettingsToServer();
    }

    private static boolean canStartScoping(Minecraft mc, LocalPlayer player, ItemStack stack, AGunBase gun) {
        return mc.options.getCameraType().isFirstPerson()
                && !player.isSprinting()
                && !gun.isInReloadingAnim(player)
                && !ZpGunRenderState.isWatchingGun()
                && ZpGunRenderState.getShootTimer() == 0
                && gun.getCurrentFireMode(stack) != EnumFireModes.SAFE
                && !gun.isOnLadder(player);
    }

    @SubscribeEvent
    public static void onFov(net.minecraftforge.client.event.ViewportEvent.ComputeFov event) {
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer player = mc.player;
        if (player == null) {
            return;
        }
        ItemStack stack = player.getMainHandItem();
        if (stack.getItem() instanceof AGunBase gun
                && ZpGunRenderState.isScoping()
                && ZpGunRenderState.getTicksAfterScoping() == 3
                && gun.isPlayerInOpticScope(stack)) {
            ru.bouh.zombieplague2.items.gun.modules.base.ModuleInfo modScope =
                    gun.getCurrentModule(stack, ru.bouh.zombieplague2.items.gun.modules.base.EnumModule.SCOPE);
            if (modScope != null && modScope.getMod() instanceof ru.bouh.zombieplague2.items.gun.modules.ItemScope scope
                    && scope.getFov() > 0.0F) {
                event.setFOV(event.getFOV() * (1.0F - scope.getFov()));
            }
        }
    }

    private static boolean checkGunToInterrupt(LocalPlayer player, ItemStack stack) {
        AGunBase gun = (AGunBase) stack.getItem();
        if (gun.canInterruptReloading(player, stack)) {
            ZpNetwork.CHANNEL.sendToServer(new GunMessages.ReloadInterrupt());
            player.getPersistentData().putBoolean("interruptReloading", true);
            return false;
        }
        return true;
    }
}
