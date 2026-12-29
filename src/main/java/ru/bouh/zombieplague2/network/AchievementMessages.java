package ru.bouh.zombieplague2.network;

import java.util.function.Supplier;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.network.PacketDistributor;
import ru.bouh.zombieplague2.client.ZpClientPacketHandlers;

/** 1.7.10 PacketTriggerAchievement: server -> client, play the achievement notification. */
public final class AchievementMessages {
    private AchievementMessages() {
    }

    public record TriggerAchievement(int id) {
        public static void encode(TriggerAchievement m, FriendlyByteBuf buf) {
            buf.writeVarInt(m.id());
        }

        public static TriggerAchievement decode(FriendlyByteBuf buf) {
            return new TriggerAchievement(buf.readVarInt());
        }

        public static void handle(TriggerAchievement m, Supplier<NetworkEvent.Context> supplier) {
            NetworkEvent.Context ctx = supplier.get();
            ctx.enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT,
                    () -> () -> ZpClientPacketHandlers.achievementTrigger(m.id())));
            ctx.setPacketHandled(true);
        }
    }

    public static void sendTo(ServerPlayer player, int id) {
        ZpNetwork.CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), new TriggerAchievement(id));
    }
}
