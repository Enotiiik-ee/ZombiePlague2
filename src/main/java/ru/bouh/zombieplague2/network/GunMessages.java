package ru.bouh.zombieplague2.network;

import java.util.function.Supplier;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.network.PacketDistributor;
import ru.bouh.zombieplague2.client.ZpClientPacketHandlers;
import ru.bouh.zombieplague2.gameplay.ZpGameRules;
import ru.bouh.zombieplague2.items.gun.base.AGunBase;
import ru.bouh.zombieplague2.items.gun.base.fun.ALauncherBase;

/**
 * 1.7.10 gun packets (network.packets.gun) converted to Forge SimpleChannel messages:
 * PacketShooting / PacketShootingC, PacketReloading / PacketReloadingC, PacketReloadFinishC,
 * PacketReloadInterrupt, PacketResetGun, PacketSwitchFireMode, PacketHitscanBlockC, PacketHitscanEntC.
 * S2C messages are unpacked on the client via DistExecutor (client classes never load on a server).
 */
public final class GunMessages {
    private GunMessages() {
    }

    private static void sendNear(Level level, double x, double y, double z, double range, Object message) {
        ZpNetwork.CHANNEL.send(PacketDistributor.NEAR.with(
                () -> new PacketDistributor.TargetPoint(x, y, z, range, level.dimension())), message);
    }

    /** 1.7.10 PacketShooting: client -> server, held gun shoot request (pitch, yaw, scoping). */
    public record Shooting(float rPitch, float rYaw, boolean scoping) {
        public static void encode(Shooting m, FriendlyByteBuf buf) {
            buf.writeFloat(m.rPitch());
            buf.writeFloat(m.rYaw());
            buf.writeBoolean(m.scoping());
        }

        public static Shooting decode(FriendlyByteBuf buf) {
            return new Shooting(buf.readFloat(), buf.readFloat(), buf.readBoolean());
        }

        public static void handle(Shooting m, Supplier<NetworkEvent.Context> supplier) {
            NetworkEvent.Context ctx = supplier.get();
            ctx.enqueueWork(() -> {
                ServerPlayer player = ctx.getSender();
                if (player == null) {
                    return;
                }
                ItemStack stack = player.getMainHandItem();
                if (!stack.isEmpty() && stack.getItem() instanceof AGunBase gun) {
                    if (gun.isReadyToShoot(stack, player)) {
                        sendNear(player.level(), player.getX(), player.getY(), player.getZ(), 256.0D,
                                new ShootingC(player.getId(), stack.copy()));
                        gun.shoot(player, stack, m.rYaw(), m.rPitch(), m.scoping());
                    }
                }
            });
            ctx.setPacketHandled(true);
        }
    }

    /** 1.7.10 PacketShootingC: broadcast to other clients so they see/hear the shot of that player. */
    public record ShootingC(int id, ItemStack stack) {
        public static void encode(ShootingC m, FriendlyByteBuf buf) {
            buf.writeVarInt(m.id());
            buf.writeItem(m.stack());
        }

        public static ShootingC decode(FriendlyByteBuf buf) {
            return new ShootingC(buf.readVarInt(), buf.readItem());
        }

        public static void handle(ShootingC m, Supplier<NetworkEvent.Context> supplier) {
            NetworkEvent.Context ctx = supplier.get();
            ctx.enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT,
                    () -> () -> ZpClientPacketHandlers.gunShootingC(m.id(), m.stack())));
            ctx.setPacketHandled(true);
        }
    }

    /** 1.7.10 PacketReloading: client -> server, start reload / unload request. */
    public record Reloading(boolean unReload) {
        public static void encode(Reloading m, FriendlyByteBuf buf) {
            buf.writeBoolean(m.unReload());
        }

        public static Reloading decode(FriendlyByteBuf buf) {
            return new Reloading(buf.readBoolean());
        }

        public static void handle(Reloading m, Supplier<NetworkEvent.Context> supplier) {
            NetworkEvent.Context ctx = supplier.get();
            ctx.enqueueWork(() -> {
                ServerPlayer player = ctx.getSender();
                if (player == null) {
                    return;
                }
                ItemStack stack = player.getMainHandItem();
                if (!stack.isEmpty() && stack.getItem() instanceof AGunBase gun) {
                    if (gun.canStartReloading(player, stack, m.unReload())) {
                        sendNear(player.level(), player.getX(), player.getY(), player.getZ(), 256.0D,
                                new ReloadingC(m.unReload(), player.getId(), stack.copy()));
                        gun.reloadStart(stack, player, m.unReload());
                    }
                }
            });
            ctx.setPacketHandled(true);
        }
    }

    /** 1.7.10 PacketReloadingC: broadcast of reload start to other clients. */
    public record ReloadingC(boolean unReloading, int id, ItemStack stack) {
        public static void encode(ReloadingC m, FriendlyByteBuf buf) {
            buf.writeBoolean(m.unReloading());
            buf.writeVarInt(m.id());
            buf.writeItem(m.stack());
        }

        public static ReloadingC decode(FriendlyByteBuf buf) {
            return new ReloadingC(buf.readBoolean(), buf.readVarInt(), buf.readItem());
        }

        public static void handle(ReloadingC m, Supplier<NetworkEvent.Context> supplier) {
            NetworkEvent.Context ctx = supplier.get();
            ctx.enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT,
                    () -> () -> ZpClientPacketHandlers.gunReloadingC(m.unReloading(), m.id(), m.stack())));
            ctx.setPacketHandled(true);
        }
    }

    /** 1.7.10 PacketReloadFinishC: reload finished for another player. */
    public record ReloadFinishC(int id, ItemStack stack) {
        public static void encode(ReloadFinishC m, FriendlyByteBuf buf) {
            buf.writeVarInt(m.id());
            buf.writeItem(m.stack());
        }

        public static ReloadFinishC decode(FriendlyByteBuf buf) {
            return new ReloadFinishC(buf.readVarInt(), buf.readItem());
        }

        public static void handle(ReloadFinishC m, Supplier<NetworkEvent.Context> supplier) {
            NetworkEvent.Context ctx = supplier.get();
            ctx.enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT,
                    () -> () -> ZpClientPacketHandlers.gunReloadFinishC(m.id(), m.stack())));
            ctx.setPacketHandled(true);
        }
    }

    /** 1.7.10 PacketReloadInterrupt: client -> server, ask to interrupt the reload animation. */
    public record ReloadInterrupt() {
        public static void encode(ReloadInterrupt m, FriendlyByteBuf buf) {
        }

        public static ReloadInterrupt decode(FriendlyByteBuf buf) {
            return new ReloadInterrupt();
        }

        public static void handle(ReloadInterrupt m, Supplier<NetworkEvent.Context> supplier) {
            NetworkEvent.Context ctx = supplier.get();
            ctx.enqueueWork(() -> {
                ServerPlayer player = ctx.getSender();
                if (player == null) {
                    return;
                }
                ItemStack stack = player.getMainHandItem();
                if (!stack.isEmpty() && stack.getItem() instanceof AGunBase gun) {
                    if (gun.canInterruptReloading(player, stack)) {
                        player.getPersistentData().putBoolean("interruptReloading", true);
                    }
                }
            });
            ctx.setPacketHandled(true);
        }
    }

    /** 1.7.10 PacketResetGun: reset reload/shoot timers of another player. */
    public record ResetGun(int plId) {
        public static void encode(ResetGun m, FriendlyByteBuf buf) {
            buf.writeVarInt(m.plId());
        }

        public static ResetGun decode(FriendlyByteBuf buf) {
            return new ResetGun(buf.readVarInt());
        }

        public static void handle(ResetGun m, Supplier<NetworkEvent.Context> supplier) {
            NetworkEvent.Context ctx = supplier.get();
            ctx.enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT,
                    () -> () -> ZpClientPacketHandlers.gunReset(m.plId())));
            ctx.setPacketHandled(true);
        }
    }

    /** 1.7.10 PacketSwitchFireMode: client -> server, cycle the fire mode of the held gun. */
    public record SwitchFireMode() {
        public static void encode(SwitchFireMode m, FriendlyByteBuf buf) {
        }

        public static SwitchFireMode decode(FriendlyByteBuf buf) {
            return new SwitchFireMode();
        }

        public static void handle(SwitchFireMode m, Supplier<NetworkEvent.Context> supplier) {
            NetworkEvent.Context ctx = supplier.get();
            ctx.enqueueWork(() -> {
                ServerPlayer player = ctx.getSender();
                if (player == null) {
                    return;
                }
                ItemStack stack = player.getMainHandItem();
                if (!stack.isEmpty() && stack.getItem() instanceof AGunBase gun) {
                    gun.switchFireMode(stack);
                }
            });
            ctx.setPacketHandled(true);
        }
    }

    /** 1.7.10 PacketHitscanBlockC: bullet hit a block (tracer + particles for other clients). */
    public record HitscanBlockC(int plId, int blockX, int blockY, int blockZ, int side, double x, double y, double z, boolean flag) {
        public static void encode(HitscanBlockC m, FriendlyByteBuf buf) {
            buf.writeVarInt(m.plId());
            buf.writeInt(m.blockX());
            buf.writeInt(m.blockY());
            buf.writeInt(m.blockZ());
            buf.writeInt(m.side());
            buf.writeDouble(m.x());
            buf.writeDouble(m.y());
            buf.writeDouble(m.z());
            buf.writeBoolean(m.flag());
        }

        public static HitscanBlockC decode(FriendlyByteBuf buf) {
            return new HitscanBlockC(buf.readVarInt(), buf.readInt(), buf.readInt(), buf.readInt(), buf.readInt(),
                    buf.readDouble(), buf.readDouble(), buf.readDouble(), buf.readBoolean());
        }

        public static void handle(HitscanBlockC m, Supplier<NetworkEvent.Context> supplier) {
            NetworkEvent.Context ctx = supplier.get();
            ctx.enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT,
                    () -> () -> ZpClientPacketHandlers.gunHitscanBlock(m.plId(), m.blockX(), m.blockY(), m.blockZ(),
                            m.side(), m.x(), m.y(), m.z(), m.flag())));
            ctx.setPacketHandled(true);
        }
    }

    /** 1.7.10 PacketHitscanEntC: bullet hit an entity (blood particles + tracer for other clients). */
    public record HitscanEntC(int plId, int entId, boolean isHead, double x, double y, double z, boolean flag) {
        public static void encode(HitscanEntC m, FriendlyByteBuf buf) {
            buf.writeVarInt(m.plId());
            buf.writeVarInt(m.entId());
            buf.writeBoolean(m.isHead());
            buf.writeDouble(m.x());
            buf.writeDouble(m.y());
            buf.writeDouble(m.z());
            buf.writeBoolean(m.flag());
        }

        public static HitscanEntC decode(FriendlyByteBuf buf) {
            return new HitscanEntC(buf.readVarInt(), buf.readVarInt(), buf.readBoolean(),
                    buf.readDouble(), buf.readDouble(), buf.readDouble(), buf.readBoolean());
        }

        public static void handle(HitscanEntC m, Supplier<NetworkEvent.Context> supplier) {
            NetworkEvent.Context ctx = supplier.get();
            ctx.enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT,
                    () -> () -> ZpClientPacketHandlers.gunHitscanEnt(m.plId(), m.entId(), m.isHead(),
                            m.x(), m.y(), m.z(), m.flag())));
            ctx.setPacketHandled(true);
        }
    }

    /** 1.7.10 PacketShootingLauncher: client -> server, launcher shot at the chosen target entity. */
    public record ShootingLauncher(int entId) {
        public static void encode(ShootingLauncher m, FriendlyByteBuf buf) {
            buf.writeInt(m.entId());
        }

        public static ShootingLauncher decode(FriendlyByteBuf buf) {
            return new ShootingLauncher(buf.readInt());
        }

        public static void handle(ShootingLauncher m, Supplier<NetworkEvent.Context> supplier) {
            NetworkEvent.Context ctx = supplier.get();
            ctx.enqueueWork(() -> {
                ServerPlayer player = ctx.getSender();
                if (player == null) {
                    return;
                }
                ItemStack stack = player.getMainHandItem();
                if (!stack.isEmpty() && stack.hasTag() && stack.getItem() instanceof ALauncherBase gun
                        && gun.isReadyToShoot(stack, player)) {
                    sendNear(player.level(), player.getX(), player.getY(), player.getZ(), 256.0D,
                            new ShootingLauncherC(player.getId()));
                    gun.shoot2(player, stack, player.level().getEntity(m.entId()));
                }
            });
            ctx.setPacketHandled(true);
        }
    }

    /** 1.7.10 PacketShootingLauncherC: replay another player's launcher shot on the clients around. */
    public record ShootingLauncherC(int id) {
        public static void encode(ShootingLauncherC m, FriendlyByteBuf buf) {
            buf.writeInt(m.id());
        }

        public static ShootingLauncherC decode(FriendlyByteBuf buf) {
            return new ShootingLauncherC(buf.readInt());
        }

        public static void handle(ShootingLauncherC m, Supplier<NetworkEvent.Context> supplier) {
            NetworkEvent.Context ctx = supplier.get();
            ctx.enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT,
                    () -> () -> ZpClientPacketHandlers.gunShootingLauncherC(m.id())));
            ctx.setPacketHandled(true);
        }
    }

    /** 1.7.10 PacketJavelinInfoC: assigns the target entity to a javelin rocket on the clients. */
    public record JavelinInfoC(int id, int entId) {
        public static void encode(JavelinInfoC m, FriendlyByteBuf buf) {
            buf.writeInt(m.id());
            buf.writeInt(m.entId());
        }

        public static JavelinInfoC decode(FriendlyByteBuf buf) {
            return new JavelinInfoC(buf.readInt(), buf.readInt());
        }

        public static void handle(JavelinInfoC m, Supplier<NetworkEvent.Context> supplier) {
            NetworkEvent.Context ctx = supplier.get();
            ctx.enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT,
                    () -> () -> ZpClientPacketHandlers.gunJavelinInfoC(m.id(), m.entId())));
            ctx.setPacketHandled(true);
        }
    }

    /** 1.7.10 PacketIglaInfoC: assigns the target entity to an igla rocket on the clients. */
    public record IglaInfoC(int id, int entId) {
        public static void encode(IglaInfoC m, FriendlyByteBuf buf) {
            buf.writeInt(m.id());
            buf.writeInt(m.entId());
        }

        public static IglaInfoC decode(FriendlyByteBuf buf) {
            return new IglaInfoC(buf.readInt(), buf.readInt());
        }

        public static void handle(IglaInfoC m, Supplier<NetworkEvent.Context> supplier) {
            NetworkEvent.Context ctx = supplier.get();
            ctx.enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT,
                    () -> () -> ZpClientPacketHandlers.gunIglaInfoC(m.id(), m.entId())));
            ctx.setPacketHandled(true);
        }
    }

    public static void broadcastJavelinInfo(ServerPlayer player, int rocketId, int targetId) {
        sendNear(player.level(), player.getX(), player.getY(), player.getZ(), 256.0D, new JavelinInfoC(rocketId, targetId));
    }

    public static void broadcastIglaInfo(ServerPlayer player, int rocketId, int targetId) {
        sendNear(player.level(), player.getX(), player.getY(), player.getZ(), 256.0D, new IglaInfoC(rocketId, targetId));
    }

    /** Server-side helper used by RegisterHit (400-block broadcast as in 1.7.10 TargetPoint). */
    public static void broadcastHitscanBlock(Level level, int plId, int blockX, int blockY, int blockZ, int side,
                                             double x, double y, double z) {
        sendNear(level, blockX, blockY, blockZ, 400.0D,
                new HitscanBlockC(plId, blockX, blockY, blockZ, side, x, y, z, ZpGameRules.drawTracersForAll(level)));
    }

    public static void broadcastHitscanEnt(Level level, Entity target, int plId, int entId, boolean isHead,
                                           double x, double y, double z) {
        sendNear(level, target.getX(), target.getY(), target.getZ(), 400.0D,
                new HitscanEntC(plId, entId, isHead, x, y, z, ZpGameRules.drawTracersForAll(level)));
    }

    /** Broadcast PacketResetGun / PacketReloadFinishC helpers for AGunBase. */
    public static void broadcastReset(ServerPlayer player) {
        sendNear(player.level(), player.getX(), player.getY(), player.getZ(), 256.0D, new ResetGun(player.getId()));
    }

    public static void broadcastReloadFinish(ServerPlayer player, ItemStack stack) {
        sendNear(player.level(), player.getX(), player.getY(), player.getZ(), 256.0D,
                new ReloadFinishC(player.getId(), stack.copy()));
    }
}
