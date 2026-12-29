package ru.bouh.zombieplague2.client;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import ru.bouh.zombieplague2.ZombiePlague2Mod;
import ru.bouh.zombieplague2.entity.zombie.AZombieBase;

/** 1.7.10 ModelWolfZombie: 64x32 wolf model (0.5 box inflation as in RenderZombieWolfZp). */
@OnlyIn(Dist.CLIENT)
public class ZpWolfZombieModel extends EntityModel<AZombieBase> {
    public static final ModelLayerLocation WOLF_LAYER = new ModelLayerLocation(
            new ResourceLocation(ZombiePlague2Mod.MODID, "wolf_zombie"), "main");

    private final ModelPart head;
    private final ModelPart body;
    private final ModelPart mane;
    private final ModelPart leg1;
    private final ModelPart leg2;
    private final ModelPart leg3;
    private final ModelPart leg4;
    private final ModelPart tail;

    public ZpWolfZombieModel(ModelPart root) {
        this.head = root.getChild("head");
        this.body = root.getChild("body");
        this.mane = root.getChild("mane");
        this.leg1 = root.getChild("leg1");
        this.leg2 = root.getChild("leg2");
        this.leg3 = root.getChild("leg3");
        this.leg4 = root.getChild("leg4");
        this.tail = root.getChild("tail");
    }

    public static LayerDefinition createLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        CubeDeformation def = new CubeDeformation(0.5F);
        root.addOrReplaceChild("head", CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-3.0F, -3.0F, -2.0F, 6, 6, 4, def)
                        .texOffs(16, 14).addBox(-3.0F, -5.0F, 0.0F, 2, 2, 1, def)
                        .texOffs(16, 14).addBox(1.0F, -5.0F, 0.0F, 2, 2, 1, def)
                        .texOffs(0, 10).addBox(-1.5F, 0.0F, -5.0F, 3, 3, 4, def),
                PartPose.offset(-1.0F, 13.5F, -7.0F));
        root.addOrReplaceChild("body", CubeListBuilder.create()
                        .texOffs(18, 14).addBox(-4.0F, -2.0F, -3.0F, 6, 9, 6, def),
                PartPose.offset(0.0F, 14.0F, 2.0F));
        root.addOrReplaceChild("mane", CubeListBuilder.create()
                        .texOffs(21, 0).addBox(-4.0F, -3.0F, -3.0F, 8, 6, 7, def),
                PartPose.offset(-1.0F, 14.0F, -3.0F));
        root.addOrReplaceChild("leg1", CubeListBuilder.create()
                        .texOffs(0, 18).addBox(-1.0F, 0.0F, -1.0F, 2, 8, 2, def),
                PartPose.offset(-2.5F, 16.0F, 7.0F));
        root.addOrReplaceChild("leg2", CubeListBuilder.create()
                        .texOffs(0, 18).addBox(-1.0F, 0.0F, -1.0F, 2, 8, 2, def),
                PartPose.offset(0.5F, 16.0F, 7.0F));
        root.addOrReplaceChild("leg3", CubeListBuilder.create()
                        .texOffs(0, 18).addBox(-1.0F, 0.0F, -1.0F, 2, 8, 2, def),
                PartPose.offset(-2.5F, 16.0F, -4.0F));
        root.addOrReplaceChild("leg4", CubeListBuilder.create()
                        .texOffs(0, 18).addBox(-1.0F, 0.0F, -1.0F, 2, 8, 2, def),
                PartPose.offset(0.5F, 16.0F, -4.0F));
        root.addOrReplaceChild("tail", CubeListBuilder.create()
                        .texOffs(9, 18).addBox(-1.0F, 0.0F, -1.0F, 2, 8, 2, def),
                PartPose.offset(-1.0F, 12.0F, 8.0F));
        return LayerDefinition.create(mesh, 64, 32);
    }

    @Override
    public void setupAnim(AZombieBase entity, float limbSwing, float limbSwingAmount,
                          float ageInTicks, float netHeadYaw, float headPitch) {
        this.head.xRot = headPitch * ((float) Math.PI / 180.0F);
        this.head.yRot = netHeadYaw * ((float) Math.PI / 180.0F);
        this.tail.xRot = ageInTicks;
        this.body.xRot = (float) (Math.PI / 2.0);
        this.mane.xRot = this.body.xRot;
        this.tail.xRot = Mth.cos(limbSwing * 0.6662F) * 1.4F * limbSwingAmount;
        this.leg1.xRot = Mth.cos(limbSwing * 0.6662F) * 1.4F * limbSwingAmount;
        this.leg2.xRot = Mth.cos(limbSwing * 0.6662F + (float) Math.PI) * 1.4F * limbSwingAmount;
        this.leg3.xRot = Mth.cos(limbSwing * 0.6662F + (float) Math.PI) * 1.4F * limbSwingAmount;
        this.leg4.xRot = Mth.cos(limbSwing * 0.6662F) * 1.4F * limbSwingAmount;
    }

    @Override
    public void renderToBuffer(com.mojang.blaze3d.vertex.PoseStack poseStack,
                               com.mojang.blaze3d.vertex.VertexConsumer buffer,
                               int packedLight, int packedOverlay,
                               float red, float green, float blue, float alpha) {
        this.head.render(poseStack, buffer, packedLight, packedOverlay, red, green, blue, alpha);
        this.body.render(poseStack, buffer, packedLight, packedOverlay, red, green, blue, alpha);
        this.leg1.render(poseStack, buffer, packedLight, packedOverlay, red, green, blue, alpha);
        this.leg2.render(poseStack, buffer, packedLight, packedOverlay, red, green, blue, alpha);
        this.leg3.render(poseStack, buffer, packedLight, packedOverlay, red, green, blue, alpha);
        this.leg4.render(poseStack, buffer, packedLight, packedOverlay, red, green, blue, alpha);
        this.tail.render(poseStack, buffer, packedLight, packedOverlay, red, green, blue, alpha);
        this.mane.render(poseStack, buffer, packedLight, packedOverlay, red, green, blue, alpha);
    }
}
