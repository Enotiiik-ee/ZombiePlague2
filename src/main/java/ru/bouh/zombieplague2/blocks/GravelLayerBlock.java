package ru.bouh.zombieplague2.blocks;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.loot.LootParams;

import java.util.List;

/**
 * 1.7.10 BlocksZp.gravel_layer: the second BlockLayer instance (gravel sound, decorations tab).
 * Behaviour is identical to SandLayerBlock; only the dropped item differs (layers pieces of gravel).
 */
public class GravelLayerBlock extends SandLayerBlock {
    public GravelLayerBlock(Properties properties) {
        super(properties);
    }

    @Override
    public List<ItemStack> getDrops(BlockState state, LootParams.Builder params) {
        return List.of(new ItemStack(Items.GRAVEL, state.getValue(LAYERS)));
    }
}
