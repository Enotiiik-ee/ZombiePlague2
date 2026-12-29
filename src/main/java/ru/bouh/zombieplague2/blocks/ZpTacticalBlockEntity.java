package ru.bouh.zombieplague2.blocks;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.network.PacketDistributor;
import ru.bouh.zombieplague2.network.TacticBlockOwnerMsg;
import ru.bouh.zombieplague2.network.ZpNetwork;

/**
 * 1.7.10 TileTacticalBlock: owner name and usage counter of the tactical fun blocks
 * (c300_block, pancir_block, kalibr_block).
 *
 * <p>The original updateEntity sent PacketTacticBlockOwner to the owner every 21 ticks.
 * TileC300Block and TilePancirBlock override updateEntity WITHOUT calling super, so for those two
 * the packet never ran in 1.7.10; TileKalibrBlock inherits it and the owner reaches the client
 * (needed by the tactical transmitter line rendering).
 */
public abstract class ZpTacticalBlockEntity extends BlockEntity {
    public String owner = "";
    protected int usages;
    private int ticks;

    protected ZpTacticalBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    public void setOwner(String owner) {
        this.owner = owner;
    }

    /** 1.7.10 TileTacticalBlock.updateEntity (inherited by TileKalibrBlock only). */
    public void tick(Level level, BlockPos pos, BlockState state) {
        if (!level.isClientSide && this.ticks++ >= 20) {
            if (!this.owner.isEmpty() && level instanceof ServerLevel serverLevel) {
                ServerPlayer player = serverLevel.getServer().getPlayerList().getPlayerByName(this.owner);
                if (player != null) {
                    ZpNetwork.CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), new TacticBlockOwnerMsg(pos));
                }
            }
            this.ticks = 0;
        }
    }

    public static <T extends BlockEntity> void serverTick(Level level, BlockPos pos, BlockState state, T blockEntity) {
        if (blockEntity instanceof ZpTacticalBlockEntity tactical) {
            tactical.tick(level, pos, state);
        }
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        tag.putInt("usages", this.usages);
        if (!this.owner.isEmpty()) {
            tag.putString("owner", this.owner);
        }
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        this.usages = tag.getInt("usages");
        if (tag.contains("owner")) {
            this.setOwner(tag.getString("owner"));
        }
    }
}
