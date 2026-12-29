package ru.bouh.zombieplague2.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import ru.bouh.zombieplague2.ZombiePlague2Mod;
import ru.bouh.zombieplague2.loot.ZpLootCaseBlockEntity;

/**
 * 1.7.10 TileChestRenderer for the loot cases: the simple chest model textured with
 * textures/blocks/case/tierN.png (tier = TileChestRenderer textureTier[type - 2]):
 * tier1..tier18 for the 18 loot case tiers and tier19.png for tier_x_safe.
 * Port notes: the block has no facing property (1.7.10 placed the cases with metadata 0/3, which
 * gives rotation 0 in TileChestRenderer), so the model is drawn with the default orientation.
 * The 1.7.10 _double textures are unused: TileLootCase never links adjacent chests, so the large
 * chest branch is never reached for loot cases.
 */
public class ZpLootCaseRenderer<T extends ZpLootCaseBlockEntity> implements BlockEntityRenderer<T> {
    private final ModelPart bottom;
    private final ModelPart lid;
    private final ModelPart lock;

    public ZpLootCaseRenderer(BlockEntityRendererProvider.Context ctx) {
        ModelPart root = ctx.bakeLayer(ModelLayers.CHEST);
        this.bottom = root.getChild("bottom");
        this.lid = root.getChild("lid");
        this.lock = root.getChild("lock");
    }

    public static ResourceLocation textureFor(int tier) {
        int t = Math.max(1, Math.min(tier, 19));
        return new ResourceLocation(ZombiePlague2Mod.MODID, "textures/block/loot_case/tier" + t + ".png");
    }

    @Override
    public void render(T blockEntity, float partialTick, PoseStack poseStack, MultiBufferSource buffer,
                       int packedLight, int packedOverlay) {
        int tier = blockEntity.getRenderTier();
        if (tier < 1) {
            tier = 1;
        }
        VertexConsumer consumer = buffer.getBuffer(RenderType.entityCutout(textureFor(tier)));
        poseStack.pushPose();
        // 1.7.10 TileChestRenderer: translate(0.5, 0.5, 0.5) (rotation 0) translate(-0.5, -0.5, -0.5).
        poseStack.translate(0.5F, 0.5F, 0.5F);
        poseStack.translate(-0.5F, -0.5F, -0.5F);
        this.renderParts(poseStack, consumer, 0.0F, packedLight, packedOverlay);
        poseStack.popPose();
    }

    private void renderParts(PoseStack poseStack, VertexConsumer consumer, float lidAngle,
                             int packedLight, int packedOverlay) {
        this.lid.xRot = -lidAngle;
        this.lock.xRot = this.lid.xRot;
        this.lid.render(poseStack, consumer, packedLight, packedOverlay);
        this.lock.render(poseStack, consumer, packedLight, packedOverlay);
        this.bottom.render(poseStack, consumer, packedLight, packedOverlay);
    }
}
