package ru.bouh.zombieplague2.client;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import ru.bouh.zombieplague2.entity.zombie.AZombieBase;

@OnlyIn(Dist.CLIENT)
public class ZpWolfZombieRenderer extends MobRenderer<AZombieBase, ZpWolfZombieModel> {
    public ZpWolfZombieRenderer(EntityRendererProvider.Context context) {
        super(context, new ZpWolfZombieModel(context.bakeLayer(ZpWolfZombieModel.WOLF_LAYER)), 0.5F);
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
