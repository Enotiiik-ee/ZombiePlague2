package ru.bouh.zombieplague2.client;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

/**
 * Placeholder renderer for projectile entities whose 1.7.10 model renderer is still to be ported
 * (grenades, rpg rockets, flares): registered so the entity type has a renderer, draws nothing
 * until the proper model renderer subbatch.
 */
@OnlyIn(Dist.CLIENT)
public class ZpEmptyRenderer<T extends Entity> extends EntityRenderer<T> {
    private static final ResourceLocation DUMMY = new ResourceLocation("minecraft", "textures/entity/experience_orb.png");

    public ZpEmptyRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.shadowRadius = 0.0F;
    }

    @Override
    public ResourceLocation getTextureLocation(T entity) {
        return DUMMY;
    }

    @Override
    public void render(T entity, float entityYaw, float partialTicks, PoseStack pose, MultiBufferSource buffer, int packedLight) {
    }
}
