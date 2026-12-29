package ru.bouh.zombieplague2.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.client.event.RenderHandEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.ForgeRegistries;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import ru.bouh.zombieplague2.ZombiePlague2Mod;
import ru.bouh.zombieplague2.registry.ZpItems;

/**
 * 1.20.1 first-person renderers for the flat items that had a custom 1.7.10 IItemRenderer:
 * BinocularsItemRender (iostream-scope tilt animation, hidden while zoomed) and SpearRender
 * (-90 deg Z, (-1, -0.1, -0.1) offset, thinner slab 0.08).
 * The base held-item pose (translate 0.56, -0.52, -0.72; rotate Y 45; scale 0.4) reproduces
 * the 1.7.10 ItemRenderer.renderItemInFirstPerson pose the custom renderers were invoked in.
 */
@OnlyIn(Dist.CLIENT)
@Mod.EventBusSubscriber(modid = ZombiePlague2Mod.MODID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class ZpToolRenderers {
    private ZpToolRenderers() {
    }

    @SubscribeEvent
    public static void onRenderHand(RenderHandEvent event) {
        if (event.getHand() != InteractionHand.MAIN_HAND) {
            return;
        }
        ItemStack stack = event.getItemStack();
        if (stack.isEmpty()) {
            return;
        }
        if (stack.is(ZpItems.BINOCULARS.get())) {
            event.setCanceled(true);
            renderBinoculars(event.getPoseStack(), event.getMultiBufferSource(), event.getPartialTick(), stack);
        } else if (stack.is(ZpItems.STEEL_SPEAR.get()) || stack.is(ZpItems.COPPER_SPEAR.get())) {
            event.setCanceled(true);
            renderSpear(event.getPoseStack(), event.getMultiBufferSource(), stack);
        }
    }

    /** Port of BinocularsItemRender.renderItem EQUIPPED_FIRST_PERSON branch. */
    private static void renderBinoculars(PoseStack pose, MultiBufferSource buffer, float partial, ItemStack stack) {
        if (ZpNavigationHud.isScopedNow()) {
            // In scope the binoculars icon is hidden; the mask overlay is drawn by ZpNavigationHud.
            return;
        }
        float scopeConst = ZpNavigationHud.getScopeInterp(partial);
        pose.pushPose();
        baseFirstPersonPose(pose);
        pose.mulPose(Axis.YP.rotationDegrees(-scopeConst / 5.0F));
        pose.mulPose(new Quaternionf().rotationAxis((float) Math.toRadians(scopeConst / 5.0F), 1.0F, 1.0F, 0.0F));
        pose.translate(-scopeConst / 65.0F, -scopeConst / 200.0F, -scopeConst / 82.0F);
        pose.mulPose(Axis.XP.rotationDegrees(80.0F));
        pose.mulPose(Axis.YP.rotationDegrees(45.0F));
        pose.mulPose(Axis.ZP.rotationDegrees(-115.0F));
        pose.translate(-0.7F, 0.4F, 0.0F);
        // 1.7.10 draws the icon quad with its corner at the origin (0..1), ours is centred (-0.5..0.5).
        pose.translate(-0.5F, -0.5F, 0.0F);
        drawSlab(pose, buffer, itemTexture(stack), 0.12F);
        pose.popPose();
    }

    /** Port of SpearRender.renderItem EQUIPPED_FIRST_PERSON branch. */
    private static void renderSpear(PoseStack pose, MultiBufferSource buffer, ItemStack stack) {
        pose.pushPose();
        baseFirstPersonPose(pose);
        pose.mulPose(Axis.ZP.rotationDegrees(-90.0F));
        pose.translate(-1.0F, -0.1F, -0.1F);
        pose.translate(-0.5F, -0.5F, 0.0F);
        drawSlab(pose, buffer, itemTexture(stack), 0.08F);
        pose.popPose();
    }

    private static void baseFirstPersonPose(PoseStack pose) {
        pose.translate(0.56F, -0.52F, -0.72F);
        pose.mulPose(Axis.YP.rotationDegrees(45.0F));
        pose.scale(0.4F, 0.4F, 0.4F);
    }

    private static ResourceLocation itemTexture(ItemStack stack) {
        ResourceLocation key = ForgeRegistries.ITEMS.getKey(stack.getItem());
        if (key == null) {
            return new ResourceLocation(ZombiePlague2Mod.MODID, "textures/item/binoculars.png");
        }
        return new ResourceLocation(key.getNamespace(), "textures/item/" + key.getPath() + ".png");
    }

    /**
     * Flat icon extruded into a slab of the given legacy thickness (0.12 / 0.08 in 1.7.10
     * renderItemIn2D units). Same layered-quad approach as ZpGunRenderer.drawExtruded.
     */
    private static void drawSlab(PoseStack pose, MultiBufferSource buffer, ResourceLocation texture, float thickness) {
        VertexConsumer vc = buffer.getBuffer(RenderType.entityCutoutNoCull(texture));
        Matrix4f m = pose.last().pose();
        int layers = 6;
        float step = thickness / (layers - 1);
        for (int i = 0; i < layers; i++) {
            float z = -i * step;
            int shade = Math.max(80, 255 - i * 32);
            vc.vertex(m, -0.5F, -0.5F, z).color(shade, shade, shade, 255).uv(0.0F, 1.0F)
                    .overlayCoords(OverlayTexture.NO_OVERLAY).uv2(LightTexture.FULL_BRIGHT).normal(0.0F, 1.0F, 0.0F).endVertex();
            vc.vertex(m, 0.5F, -0.5F, z).color(shade, shade, shade, 255).uv(1.0F, 1.0F)
                    .overlayCoords(OverlayTexture.NO_OVERLAY).uv2(LightTexture.FULL_BRIGHT).normal(0.0F, 1.0F, 0.0F).endVertex();
            vc.vertex(m, 0.5F, 0.5F, z).color(shade, shade, shade, 255).uv(1.0F, 0.0F)
                    .overlayCoords(OverlayTexture.NO_OVERLAY).uv2(LightTexture.FULL_BRIGHT).normal(0.0F, 1.0F, 0.0F).endVertex();
            vc.vertex(m, -0.5F, 0.5F, z).color(shade, shade, shade, 255).uv(0.0F, 0.0F)
                    .overlayCoords(OverlayTexture.NO_OVERLAY).uv2(LightTexture.FULL_BRIGHT).normal(0.0F, 1.0F, 0.0F).endVertex();
        }
    }
}
