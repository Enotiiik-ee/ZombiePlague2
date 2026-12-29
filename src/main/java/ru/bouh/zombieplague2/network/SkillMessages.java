package ru.bouh.zombieplague2.network;

import java.util.function.Supplier;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.network.PacketDistributor;
import ru.bouh.zombieplague2.client.ZpClientPacketHandlers;

/**
 * 1.7.10 skill packets (all server -> client):
 * PacketAddSkillPoints (skill id + delta), PacketSkillProgressData (entity id, skill id, progress)
 * and PacketAchSkillData (entity id, player persistent data, skillsSystemCrafts,
 * skillsSystemProgression, achievementsSystem).
 */
public final class SkillMessages {
    private SkillMessages() {
    }

    public record AddSkillPoints(int skillId, int points) {
        public static void encode(AddSkillPoints m, FriendlyByteBuf buf) {
            buf.writeVarInt(m.skillId());
            buf.writeVarInt(m.points());
        }

        public static AddSkillPoints decode(FriendlyByteBuf buf) {
            return new AddSkillPoints(buf.readVarInt(), buf.readVarInt());
        }

        public static void handle(AddSkillPoints m, Supplier<NetworkEvent.Context> supplier) {
            NetworkEvent.Context ctx = supplier.get();
            ctx.enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT,
                    () -> () -> ZpClientPacketHandlers.skillAddPoints(m.skillId(), m.points())));
            ctx.setPacketHandled(true);
        }
    }

    public record ProgressData(int entityId, int skillId, float progress) {
        public static void encode(ProgressData m, FriendlyByteBuf buf) {
            buf.writeVarInt(m.entityId());
            buf.writeVarInt(m.skillId());
            buf.writeFloat(m.progress());
        }

        public static ProgressData decode(FriendlyByteBuf buf) {
            return new ProgressData(buf.readVarInt(), buf.readVarInt(), buf.readFloat());
        }

        public static void handle(ProgressData m, Supplier<NetworkEvent.Context> supplier) {
            NetworkEvent.Context ctx = supplier.get();
            ctx.enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT,
                    () -> () -> ZpClientPacketHandlers.skillProgressData(m.entityId(), m.skillId(), m.progress())));
            ctx.setPacketHandled(true);
        }
    }

    public record AchSkillData(int entityId, CompoundTag data, boolean skillsCrafts, boolean skillsProgression,
                               boolean achievements) {
        public static void encode(AchSkillData m, FriendlyByteBuf buf) {
            buf.writeVarInt(m.entityId());
            buf.writeBoolean(m.skillsCrafts());
            buf.writeBoolean(m.skillsProgression());
            buf.writeBoolean(m.achievements());
            buf.writeNbt(m.data());
        }

        public static AchSkillData decode(FriendlyByteBuf buf) {
            int id = buf.readVarInt();
            boolean b0 = buf.readBoolean();
            boolean b1 = buf.readBoolean();
            boolean b2 = buf.readBoolean();
            CompoundTag tag = buf.readNbt();
            return new AchSkillData(id, tag == null ? new CompoundTag() : tag, b0, b1, b2);
        }

        public static void handle(AchSkillData m, Supplier<NetworkEvent.Context> supplier) {
            NetworkEvent.Context ctx = supplier.get();
            ctx.enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT,
                    () -> () -> ZpClientPacketHandlers.achSkillData(m.entityId(), m.data(),
                            m.skillsCrafts(), m.skillsProgression(), m.achievements())));
            ctx.setPacketHandled(true);
        }
    }

    public static void sendAddSkillPoints(ServerPlayer player, int skillId, int points) {
        ZpNetwork.CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), new AddSkillPoints(skillId, points));
    }

    public static void sendProgress(ServerPlayer player, int entityId, int skillId, float progress) {
        ZpNetwork.CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), new ProgressData(entityId, skillId, progress));
    }

    public static void sendAchSkillData(ServerPlayer player, int entityId, CompoundTag data,
                                        boolean skillsCrafts, boolean skillsProgression, boolean achievements) {
        ZpNetwork.CHANNEL.send(PacketDistributor.PLAYER.with(() -> player),
                new AchSkillData(entityId, data, skillsCrafts, skillsProgression, achievements));
    }
}
