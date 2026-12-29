package ru.bouh.zombieplague2.network;

import java.util.function.Supplier;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;
import ru.bouh.zombieplague2.client.ZpNauseaParticles;

/** Server-to-client notification of a nausea episode. */
public record NauseaMsg(int entityId) {
    public static void encode(NauseaMsg message, FriendlyByteBuf buffer) {
        buffer.writeVarInt(message.entityId());
    }

    public static NauseaMsg decode(FriendlyByteBuf buffer) {
        return new NauseaMsg(buffer.readVarInt());
    }

    public static void handle(NauseaMsg message, Supplier<NetworkEvent.Context> supplier) {
        NetworkEvent.Context context = supplier.get();
        context.enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT,
                () -> () -> ZpNauseaParticles.start(message.entityId())));
        context.setPacketHandled(true);
    }
}
