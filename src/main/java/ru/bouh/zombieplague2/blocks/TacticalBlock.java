package ru.bouh.zombieplague2.blocks;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import ru.bouh.zombieplague2.registry.ZpBlockEntities;

import javax.annotation.Nullable;

/**
 * 1.7.10 BlockC300 / BlockPancir / BlockKalibr: BlockStone + ITileEntityProvider, hardness 5,
 * metal step sound, no drops, creative tab fun. onBlockPlacedBy writes the placer's name into the
 * tile entity owner; the tile entity tick logic lives in the block entities.
 */
public class TacticalBlock extends BaseEntityBlock {
    public enum Kind {
        C300, PANCIR, KALIBR
    }

    private final Kind kind;

    public TacticalBlock(Kind kind, Properties properties) {
        super(properties);
        this.kind = kind;
    }

    @Override
    public RenderShape getRenderShape(BlockState state) {
        // BaseEntityBlock defaults to INVISIBLE; the 1.7.10 block is a normal stone-like cube
        return RenderShape.MODEL;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return switch (this.kind) {
            case C300 -> new ZpC300BlockEntity(pos, state);
            case PANCIR -> new ZpPancirBlockEntity(pos, state);
            case KALIBR -> new ZpKalibrBlockEntity(pos, state);
        };
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, @Nullable LivingEntity placer, ItemStack stack) {
        // 1.7.10 BlockC300/BlockPancir/BlockKalibr.onBlockPlacedBy: server side, placer instanceof EntityPlayer
        if (!level.isClientSide && placer instanceof Player player
                && level.getBlockEntity(pos) instanceof ZpTacticalBlockEntity tactical) {
            tactical.setOwner(player.getScoreboardName());
        }
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        if (level.isClientSide) {
            return null;
        }
        return switch (this.kind) {
            case C300 -> createTickerHelper(type, ZpBlockEntities.C300.get(), ZpTacticalBlockEntity::serverTick);
            case PANCIR -> createTickerHelper(type, ZpBlockEntities.PANCIR.get(), ZpTacticalBlockEntity::serverTick);
            case KALIBR -> createTickerHelper(type, ZpBlockEntities.KALIBR.get(), ZpTacticalBlockEntity::serverTick);
        };
    }
}
