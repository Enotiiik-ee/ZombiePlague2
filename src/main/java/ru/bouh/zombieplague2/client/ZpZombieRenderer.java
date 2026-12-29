package ru.bouh.zombieplague2.client;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import ru.bouh.zombieplague2.entity.zombie.AZombieBase;
import ru.bouh.zombieplague2.entity.zombie.ZpZombieKind;

/** Renders the ported 1.7.10 zombies with their skin textures and per-kind model/pose. */
@OnlyIn(Dist.CLIENT)
public class ZpZombieRenderer extends MobRenderer<AZombieBase, ZpZombieModel> {
    public ZpZombieRenderer(EntityRendererProvider.Context context, ZpZombieKind kind) {
        super(context, new ZpZombieModel(bakeModel(context, kind), kind), 0.5F);
    }

    private static ModelPart bakeModel(EntityRendererProvider.Context context, ZpZombieKind kind) {
        if (kind == ZpZombieKind.STRONG) {
            return context.bakeLayer(ZpZombieModel.STRONG_LAYER);
        }
        return context.bakeLayer(ModelLayers.ZOMBIE);
    }

    @Override
    public ResourceLocation getTextureLocation(AZombieBase entity) {
        return entity.getResourceLocation();
    }

    @Override
    protected void scale(AZombieBase entity, PoseStack poseStack, float partialTick) {
        float s = entity.kind.scale;
        poseStack.scale(s, s, s);
    }
}
