package ru.bouh.zombieplague2.network;

import java.util.function.Supplier;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;
import ru.bouh.zombieplague2.client.ZpClientPacketHandlers;

/**
 * 1.7.10 PacketHoly / PacketAcid: server tells nearby clients to raise the "holy" / "acid"
 * counters of an entity in its client-side persistent data (used for the particle overlays).
 */
public final class MiscMsg {
    private MiscMsg() {
    }

    /** 1.7.10 PacketHoly(entityId): +100 to "holy". */
    public record Holy(int entityId) {
        public static void encode(Holy message, FriendlyByteBuf buffer) {
            buffer.writeVarInt(message.entityId());
        }

        public static Holy decode(FriendlyByteBuf buffer) {
            return new Holy(buffer.readVarInt());
        }

        public static void handle(Holy message, Supplier<NetworkEvent.Context> supplier) {
            NetworkEvent.Context context = supplier.get();
            context.enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () ->
                    ZpClientPacketHandlers.entityCounter(message.entityId(), "holy", 100)));
            context.setPacketHandled(true);
        }
    }

    /** 1.7.10 PacketGuidedTarget(entityId, x, y, z): target of a Kalibr guided missile. */
    public record GuidedTarget(int entityId, int x, int y, int z) {
        public static void encode(GuidedTarget message, FriendlyByteBuf buffer) {
            buffer.writeVarInt(message.entityId());
            buffer.writeInt(message.x());
            buffer.writeInt(message.y());
            buffer.writeInt(message.z());
        }

        public static GuidedTarget decode(FriendlyByteBuf buffer) {
            return new GuidedTarget(buffer.readVarInt(), buffer.readInt(), buffer.readInt(), buffer.readInt());
        }

        public static void handle(GuidedTarget message, Supplier<NetworkEvent.Context> supplier) {
            NetworkEvent.Context context = supplier.get();
            context.enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () ->
                    ZpClientPacketHandlers.guidedTarget(message.entityId(), message.x(), message.y(), message.z())));
            context.setPacketHandled(true);
        }
    }

    /** 1.7.10 PacketAcid(entityId): +60 to "acid". */
    public record Acid(int entityId) {
        public static void encode(Acid message, FriendlyByteBuf buffer) {
            buffer.writeVarInt(message.entityId());
        }

        public static Acid decode(FriendlyByteBuf buffer) {
            return new Acid(buffer.readVarInt());
        }

        public static void handle(Acid message, Supplier<NetworkEvent.Context> supplier) {
            NetworkEvent.Context context = supplier.get();
            context.enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () ->
                    ZpClientPacketHandlers.entityCounter(message.entityId(), "acid", 60)));
            context.setPacketHandled(true);
        }
    }
}
