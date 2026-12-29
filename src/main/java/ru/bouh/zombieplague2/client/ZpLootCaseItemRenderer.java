package ru.bouh.zombieplague2.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import ru.bouh.zombieplague2.blocks.ZpLootCaseBlock;

/**
 * Inventory/ground rendering of the loot case items: the same chest model and tier texture as
 * ZpLootCaseRenderer (1.7.10 BlockHook.renderChest drew the block through TileChestRenderer with
 * the block's type whenever the item had to be rendered as a chest).
 */
public final class ZpLootCaseItemRenderer extends BlockEntityWithoutLevelRenderer {
    private static ZpLootCaseItemRenderer instance;
    private final ModelPart bottom;
    private final ModelPart lid;
    private final ModelPart lock;

    private ZpLootCaseItemRenderer() {
        super(Minecraft.getInstance().getBlockEntityRenderDispatcher(), Minecraft.getInstance().getEntityModels());
        ModelPart root = Minecraft.getInstance().getEntityModels().bakeLayer(ModelLayers.CHEST);
        this.bottom = root.getChild("bottom");
        this.lid = root.getChild("lid");
        this.lock = root.getChild("lock");
    }

    public static ZpLootCaseItemRenderer get() {
        if (instance == null) {
            instance = new ZpLootCaseItemRenderer();
        }
        return instance;
    }

    @Override
    public void renderByItem(ItemStack stack, ItemDisplayContext displayContext, PoseStack poseStack,
                             MultiBufferSource buffer, int packedLight, int packedOverlay) {
        int tier = 1;
        if (stack.getItem() instanceof BlockItem blockItem && blockItem.getBlock() instanceof ZpLootCaseBlock lootCase) {
            tier = lootCase.getTier();
        }
        VertexConsumer consumer = buffer.getBuffer(RenderType.entityCutout(ZpLootCaseRenderer.textureFor(tier)));
        poseStack.pushPose();
        poseStack.translate(0.5F, 0.5F, 0.5F);
        poseStack.translate(-0.5F, -0.5F, -0.5F);
        this.lid.xRot = 0.0F;
        this.lock.xRot = 0.0F;
        this.lid.render(poseStack, consumer, packedLight, packedOverlay);
        this.lock.render(poseStack, consumer, packedLight, packedOverlay);
        this.bottom.render(poseStack, consumer, packedLight, packedOverlay);
        poseStack.popPose();
    }
}
