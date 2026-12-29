package ru.bouh.zombieplague2.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

/**
 * Port of 1.7.10 RenderProjectile, RenderCustomRProjectile, RenderFlareProjectile and
 * RenderFlare2Projectile: textured quads drawn in the entity's local frame (rocket body with
 * two 7x4 faces plus four 16x4 fins; flare/flare2 only differ in scale and full-bright light).
 * The 1.7.10 immediate-mode Tessellator calls are rewritten on VertexConsumer with
 * RenderType.entityCutout and PoseStack rotations.
 */
@OnlyIn(Dist.CLIENT)
public class ZpProjectileRenderer<T extends Entity> extends EntityRenderer<T> {
    private static final int FULL_BRIGHT = 0xF000F0;

    private final ResourceLocation texture;
    private final float scaleX;
    private final float scaleY;
    private final float scaleZ;
    private final boolean bodyQuads;
    private final boolean fullBright;

    public ZpProjectileRenderer(EntityRendererProvider.Context context, ResourceLocation texture,
                                float scaleX, float scaleY, float scaleZ, boolean bodyQuads, boolean fullBright) {
        super(context);
        this.texture = texture;
        this.scaleX = scaleX;
        this.scaleY = scaleY;
        this.scaleZ = scaleZ;
        this.bodyQuads = bodyQuads;
        this.fullBright = fullBright;
        this.shadowRadius = 0.0F;
    }

    @Override
    public ResourceLocation getTextureLocation(T entity) {
        return this.texture;
    }

    @Override
    public void render(T entity, float entityYaw, float partialTicks, PoseStack pose, MultiBufferSource buffer, int packedLight) {
        int light = this.fullBright ? FULL_BRIGHT : packedLight;
        pose.pushPose();
        float yaw = entity.yRotO + (entity.getYRot() - entity.yRotO) * partialTicks - 90.0F;
        float pitch = entity.xRotO + (entity.getXRot() - entity.xRotO) * partialTicks;
        pose.mulPose(Axis.YP.rotationDegrees(yaw));
        pose.mulPose(Axis.ZP.rotationDegrees(pitch));
        VertexConsumer vc = buffer.getBuffer(RenderType.entityCutout(this.texture));
        pose.mulPose(Axis.XP.rotationDegrees(45.0F));
        pose.scale(this.scaleX, this.scaleY, this.scaleZ);
        if (this.bodyQuads) {
            quad(pose, vc, light,
                    -7.0F, -2.0F, -2.0F, 0.0F, 0.15625F,
                    -7.0F, -2.0F, 2.0F, 0.15625F, 0.15625F,
                    -7.0F, 2.0F, 2.0F, 0.15625F, 0.3125F,
                    -7.0F, 2.0F, -2.0F, 0.0F, 0.3125F);
            quad(pose, vc, light,
                    -7.0F, 2.0F, -2.0F, 0.0F, 0.15625F,
                    -7.0F, 2.0F, 2.0F, 0.15625F, 0.15625F,
                    -7.0F, -2.0F, 2.0F, 0.15625F, 0.3125F,
                    -7.0F, -2.0F, -2.0F, 0.0F, 0.3125F);
        }
        for (int i = 0; i < 4; i++) {
            pose.mulPose(Axis.XP.rotationDegrees(90.0F));
            quad(pose, vc, light,
                    -8.0F, -2.0F, 0.0F, 0.0F, 0.0F,
                    8.0F, -2.0F, 0.0F, 0.5F, 0.0F,
                    8.0F, 2.0F, 0.0F, 0.5F, 0.15625F,
                    -8.0F, 2.0F, 0.0F, 0.0F, 0.15625F);
        }
        pose.popPose();
        super.render(entity, entityYaw, partialTicks, pose, buffer, packedLight);
    }

    private static void quad(PoseStack pose, VertexConsumer vc, int light,
                             float x1, float y1, float z1, float u1, float v1,
                             float x2, float y2, float z2, float u2, float v2,
                             float x3, float y3, float z3, float u3, float v3,
                             float x4, float y4, float z4, float u4, float v4) {
        put(pose, vc, light, x1, y1, z1, u1, v1);
        put(pose, vc, light, x2, y2, z2, u2, v2);
        put(pose, vc, light, x3, y3, z3, u3, v3);
        put(pose, vc, light, x4, y4, z4, u4, v4);
    }

    private static void put(PoseStack pose, VertexConsumer vc, int light, float x, float y, float z, float u, float v) {
        vc.vertex(pose.last().pose(), x, y, z).color(255, 255, 255, 255).uv(u, v)
                .overlayCoords(OverlayTexture.NO_OVERLAY).uv2(light)
                .normal(pose.last().normal(), 0.0F, 0.0F, 1.0F).endVertex();
    }
}
