package ru.bouh.zombieplague2.client;

import net.minecraft.client.model.HumanoidModel;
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
import ru.bouh.zombieplague2.entity.zombie.ZpZombieKind;

/**
 * Humanoid zombie model with the 1.7.10 RenderModelZombie arm pose and the custom geometry of
 * ModelStrongZombie (128x128 model space for its 256x256 skins). Hunter/sprinter/swamp postures
 * follow RenderModelHunterZombie / RenderModelSprinterZombie.
 */
@OnlyIn(Dist.CLIENT)
public class ZpZombieModel extends HumanoidModel<AZombieBase> {
    public static final ModelLayerLocation STRONG_LAYER = new ModelLayerLocation(
            new ResourceLocation(ZombiePlague2Mod.MODID, "strong_zombie"), "main");

    private final ZpZombieKind kind;

    public ZpZombieModel(ModelPart root, ZpZombieKind kind) {
        super(root);
        this.kind = kind;
    }

    /**
     * 1.7.10 ModelStrongZombie / RenderModelStrongZombie geometry (textureWidth/Height = 128).
     * All parts are direct children of the root: HumanoidModel's constructor looks up "head",
     * "hat", "body", "right_arm", "left_arm", "right_leg" and "left_leg" on the root part.
     */
    public static LayerDefinition createStrongLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild("body", CubeListBuilder.create()
                        .texOffs(0, 40).addBox(-9.0F, -4.0F, -6.0F, 18, 12, 11, CubeDeformation.NONE)
                        .texOffs(0, 70).addBox(-4.5F, 8.0F, -3.0F, 9, 5, 6, new CubeDeformation(0.5F)),
                PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("head", CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-4.0F, -12.0F, -2.5F, 8, 8, 8, CubeDeformation.NONE),
                PartPose.offset(0.0F, 0.0F, -2.0F));
        // 1.7.10: bipedHeadwear.showModel = false, kept as an empty part for HumanoidModel
        root.addOrReplaceChild("hat", CubeListBuilder.create(), PartPose.ZERO);
        root.addOrReplaceChild("right_arm", CubeListBuilder.create()
                        .texOffs(60, 21).addBox(-5.725F, 0.0F, 4.0F, 4, 24, 6, CubeDeformation.NONE),
                PartPose.offset(0.0F, -7.0F, 0.0F));
        root.addOrReplaceChild("left_arm", CubeListBuilder.create()
                        .texOffs(60, 58).addBox(2.0F, 0.0F, 4.0F, 4, 24, 6, CubeDeformation.NONE),
                PartPose.offset(0.0F, -7.0F, 0.0F));
        root.addOrReplaceChild("right_leg", CubeListBuilder.create()
                        .texOffs(37, 0).addBox(-3.5F, -1.0F, -3.0F, 6, 16, 5, CubeDeformation.NONE),
                PartPose.offset(-4.0F, 18.0F, 0.0F));
        root.addOrReplaceChild("left_leg", CubeListBuilder.create()
                        .texOffs(60, 0).addBox(-3.5F, -1.0F, -3.0F, 6, 16, 5, CubeDeformation.NONE),
                PartPose.offset(5.0F, 18.0F, 0.0F));
        return LayerDefinition.create(mesh, 128, 128);
    }

    @Override
    public void setupAnim(AZombieBase entity, float limbSwing, float limbSwingAmount,
                          float ageInTicks, float netHeadYaw, float headPitch) {
        super.setupAnim(entity, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);
        float f6 = Mth.sin(limbSwingAmount * (float) Math.PI);
        float f7 = Mth.sin((1.0F - (1.0F - limbSwingAmount) * (1.0F - limbSwingAmount)) * (float) Math.PI);
        this.rightArm.zRot = 0.2F;
        this.leftArm.zRot = -0.2F;
        this.rightArm.yRot = -(0.12F - f6 * 0.6F);
        this.leftArm.yRot = 0.12F - f6 * 0.6F;
        this.rightArm.xRot = -1.336848F - f6 * 1.2F + f7 * 0.4F;
        this.leftArm.xRot = -1.336848F - f6 * 1.2F + f7 * 0.4F;
        this.rightArm.zRot += Mth.cos(ageInTicks * 0.09F) * 0.09F + 0.09F;
        this.leftArm.zRot -= Mth.cos(ageInTicks * 0.09F) * 0.09F + 0.09F;
        this.rightArm.xRot += Mth.sin(ageInTicks * 0.067F) * 0.09F;
        this.leftArm.xRot -= Mth.sin(ageInTicks * 0.067F) * 0.09F;

        if (this.kind == ZpZombieKind.HUNTER) {
            this.rightArm.zRot = -0.2F;
            this.leftArm.zRot = -0.4F;
            this.rightArm.yRot = -(0.02F - f6 * 0.6F);
            this.leftArm.yRot = 0.22F - f6 * 0.6F;
            this.rightArm.xRot = -1.6110731F - f6 * 1.2F + f7 * 0.4F;
            this.leftArm.xRot = -1.336848F - f6 * 1.2F + f7 * 0.4F;
            this.rightArm.zRot += Mth.cos(ageInTicks * 0.09F) * 0.09F + 0.09F;
            this.leftArm.zRot -= Mth.cos(ageInTicks * 0.09F) * 0.09F + 0.09F;
            this.rightArm.xRot += Mth.sin(ageInTicks * 0.067F) * 0.09F;
            this.leftArm.xRot -= Mth.sin(ageInTicks * 0.067F) * 0.09F;
            this.body.xRot = 0.35F;
            this.rightArm.xRot += 0.4F;
            this.leftArm.xRot += 0.4F;
            // 1.7.10 RenderModelHunterZombie part offsets (legs forward, hips higher, head lifted)
            this.rightLeg.z = 4.0F;
            this.leftLeg.z = 4.0F;
            this.rightLeg.y = 11.0F;
            this.leftLeg.y = 11.0F;
            this.head.y = 1.0F;
            this.hat.y = 1.0F;
        } else if (this.kind == ZpZombieKind.SPRINTER || this.kind == ZpZombieKind.SWAMP) {
            this.rightArm.zRot = 0.2F;
            this.leftArm.zRot = -0.2F;
            this.body.xRot = 0.5F;
            this.rightArm.xRot += 0.4F;
            this.leftArm.xRot += 0.4F;
            // 1.7.10 RenderModelSprinterZombie part offsets
            this.rightLeg.z = 4.0F;
            this.leftLeg.z = 4.0F;
            this.rightLeg.y = 9.0F;
            this.leftLeg.y = 9.0F;
            this.head.y = 1.0F;
            this.hat.y = 1.0F;
        } else if (this.kind == ZpZombieKind.STRONG) {
            this.body.xRot = 0.5F;
            this.rightArm.xRot += 0.4F;
            this.leftArm.xRot += 0.4F;
            // 1.7.10 RenderModelStrongZombie part offsets (same as the sprinter posture)
            this.rightLeg.z = 4.0F;
            this.leftLeg.z = 4.0F;
            this.rightLeg.y = 9.0F;
            this.leftLeg.y = 9.0F;
            this.head.y = 1.0F;
            this.hat.y = 1.0F;
        }
    }
}
