package ru.bouh.zombieplague2.network;

import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;
import ru.bouh.zombieplague2.client.ZpClientPacketHandlers;

import java.util.function.Supplier;

/**
 * 1.7.10 PacketTacticBlockOwner: sent to the owner player; the client writes its own display name
 * into the TileTacticalBlock at the given position.
 */
public class TacticBlockOwnerMsg {
    private final BlockPos pos;

    public TacticBlockOwnerMsg(BlockPos pos) {
        this.pos = pos;
    }

    public static void encode(TacticBlockOwnerMsg msg, FriendlyByteBuf buf) {
        buf.writeBlockPos(msg.pos);
    }

    public static TacticBlockOwnerMsg decode(FriendlyByteBuf buf) {
        return new TacticBlockOwnerMsg(buf.readBlockPos());
    }

    public static void handle(TacticBlockOwnerMsg msg, Supplier<NetworkEvent.Context> ctx) {
        NetworkEvent.Context context = ctx.get();
        context.enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT,
                () -> () -> ZpClientPacketHandlers.handleTacticBlockOwner(msg.pos)));
        context.setPacketHandled(true);
    }
}
