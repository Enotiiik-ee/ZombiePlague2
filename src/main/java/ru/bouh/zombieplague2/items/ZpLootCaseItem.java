package ru.bouh.zombieplague2.items;

import java.util.function.Consumer;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.client.extensions.common.IClientItemExtensions;
import ru.bouh.zombieplague2.client.ZpLootCaseItemRenderer;

/**
 * Loot case block item. In 1.7.10 BlockHook.renderChest intercepted the chest item/block renderer
 * and drew the loot case with its tier texture (TileChestRenderer.textureTier[type - 2]); in
 * 1.20.1 the same is done through a custom BlockEntityWithoutLevelRenderer.
 */
public class ZpLootCaseItem extends BlockItem {
    public ZpLootCaseItem(Block block, Properties properties) {
        super(block, properties);
    }

    @Override
    public void initializeClient(Consumer<IClientItemExtensions> consumer) {
        consumer.accept(new IClientItemExtensions() {
            @Override
            public BlockEntityWithoutLevelRenderer getCustomRenderer() {
                return ZpLootCaseItemRenderer.get();
            }
        });
    }
}
