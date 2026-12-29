package ru.bouh.zombieplague2.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import ru.bouh.zombieplague2.entity.projectile.EntityTrashProjectile;

/** Billboard item renderer for thrown zombie trash (rock / brick / bone / rotten flesh). */
public class ZpTrashRenderer<T extends net.minecraft.world.entity.Entity> extends EntityRenderer<T> {
    private final ItemRenderer itemRenderer;
    private final ItemStack stack;

    public ZpTrashRenderer(EntityRendererProvider.Context context, ItemStack stack) {
        super(context);
        this.itemRenderer = context.getItemRenderer();
        this.stack = stack;
    }

    @Override
    public void render(T entity, float yaw, float partialTick, PoseStack poseStack,
                       MultiBufferSource buffer, int packedLight) {
        poseStack.pushPose();
        poseStack.translate(0.0D, 0.15D, 0.0D);
        poseStack.mulPose(this.entityRenderDispatcher.cameraOrientation());
        poseStack.mulPose(Axis.YP.rotationDegrees(180.0F));
        poseStack.scale(1.3F, 1.3F, 1.3F);
        this.itemRenderer.renderStatic(this.stack, ItemDisplayContext.GROUND, packedLight, OverlayTexture.NO_OVERLAY,
                poseStack, buffer, entity.level(), entity.getId());
        poseStack.popPose();
        super.render(entity, yaw, partialTick, poseStack, buffer, packedLight);
    }

    @Override
    public ResourceLocation getTextureLocation(T entity) {
        return InventoryMenu.BLOCK_ATLAS;
    }
}

