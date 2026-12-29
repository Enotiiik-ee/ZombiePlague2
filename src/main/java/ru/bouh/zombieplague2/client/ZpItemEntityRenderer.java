package ru.bouh.zombieplague2.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.ItemEntityRenderer;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.BowItem;
import net.minecraft.world.item.FishingRodItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TieredItem;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import ru.bouh.zombieplague2.items.ItemRocket;
import ru.bouh.zombieplague2.items.gun.base.AGunBase;
import ru.bouh.zombieplague2.options.ZpSettings;

/**
 * Port of 1.7.10 ru.BouH_.render.entity.RenderItemZp (the fancyDrop mode of dropped items).
 *
 * With fancyDrop (default on) the 1.7.10 renderer drops the vanilla bob/spin and instead lays
 * the item on the ground: a flat sprite is tipped 90 degrees around X and oriented by the
 * entity's fixed random angle bobOffs (EntityItem.hoverStart), so it rests on the floor like
 * a physical object. While airborne it tumbles around the (1,1,1) axis with
 * ((age + partial) / 8 + bobOffs) * 180/PI degrees. On the ground nothing rotates with time.
 *
 * Scales (1.7.10 renderDroppedItem, outer 0.5 included):
 *   1.2  default; 1.7  rocket / fishing rod / sword / bow / tool / hoe;
 *   2.0  crossbow, rifle, rifle2, RPG guns; 1.75  pistol2; 1.5  other guns.
 * 3D block models (isGui3d) stay upright: on the ground they get a fixed Y rotation by
 * bobOffs, airborne they tumble; lifted 0.15 (fast graphics: 0.05) and 2.0 * 0.25 = 0.5 size
 * (fast graphics: 0.25). Stacks are drawn as several copies scattered like the 1.7.10 loops.
 *
 * The item selected for "pick up on F" (ZpItemPicker.selectedItem) also gets the green
 * "[F] name" label above it on a 25% black plate (RenderItemZp.passSpecialRender).
 */
@OnlyIn(Dist.CLIENT)
public class ZpItemEntityRenderer extends ItemEntityRenderer {
    private static final float STACK_THICKNESS = 0.0625F; // f9 in RenderItemZp.renderDroppedItem
    private static final float STACK_GAP = 0.021875F;     // f10
    private final ItemRenderer itemRenderer;
    private final RandomSource random = RandomSource.create();

    public ZpItemEntityRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.itemRenderer = context.getItemRenderer();
    }

    @Override
    public void render(ItemEntity entity, float yaw, float partialTick, PoseStack poseStack,
                       MultiBufferSource buffer, int packedLight) {
        ItemStack stack = entity.getItem();
        if (!ZpSettings.fancyDrop || stack.isEmpty()) {
            super.render(entity, yaw, partialTick, poseStack, buffer, packedLight);
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        boolean fancyGraphics = mc.options.graphicsMode().get() != net.minecraft.client.GraphicsStatus.FAST;
        this.random.setSeed(Item.getId(stack.getItem()) + stack.getDamageValue());

        BakedModel model = this.itemRenderer.getModel(stack, entity.level(), null, entity.getId());
        boolean gui3d = model.isGui3d();
        // EntityItem hoverStart (1.7.10 field_70290_d) == 1.20.1 ItemEntity.bobOffs.
        float bobRad = entity.bobOffs;
        float tumbleRad = (entity.getAge() + partialTick) / 8.0F + entity.bobOffs;
        float spinRad = entity.getSpin(partialTick); // (age + pt) / 20 + bobOffs

        poseStack.pushPose();
        // 1.7.10: GL11.glTranslatef(x, y + f2 + id % 1000 * 0.00001, z); f2 = 0 with fancyDrop.
        poseStack.translate(0.0D, (entity.getId() % 1000) * 1.0E-5D, 0.0D);

        if (gui3d) {
            renderBlockBranch(entity, stack, model, fancyGraphics, bobRad, tumbleRad, spinRad,
                    poseStack, buffer, packedLight);
        } else {
            renderFlatBranch(entity, stack, model, fancyGraphics, bobRad, tumbleRad, mc,
                    poseStack, buffer, packedLight);
        }
        poseStack.popPose();

        if (isSelected(entity)) {
            renderPickUpLabel(stack, poseStack, buffer, packedLight);
        }
    }

    /** 1.7.10 RenderItemZp func_76986_a "ItemBlock 3D" branch. */
    private void renderBlockBranch(ItemEntity entity, ItemStack stack, BakedModel model,
                                   boolean fancyGraphics, float bobRad, float tumbleRad, float spinRad,
                                   PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
        if (fancyGraphics) {
            if (!entity.onGround()) {
                poseStack.mulPose(new Quaternionf().rotationAxis(tumbleRad, axis111()));
            } else {
                // on the ground a block only turns by its fixed hoverStart angle
                poseStack.mulPose(Axis.YP.rotation(bobRad));
            }
            // reference: translate(0, 0.15, 0), scale 2.0, then block scale 0.25 -> total 0.5.
            // Our baked cube is centred (-0.5..0.5), so its centre goes to 0.15 + 0.25.
            poseStack.translate(0.0D, 0.15D + 0.25D, 0.0D);
            poseStack.scale(0.5F, 0.5F, 0.5F);
        } else {
            // fast graphics: vanilla spin, 0.25 scale, 0.05 lift
            poseStack.mulPose(Axis.YP.rotation(spinRad));
            poseStack.translate(0.0D, 0.05D + 0.125D, 0.0D);
            poseStack.scale(0.25F, 0.25F, 0.25F);
        }
        int copies = blockCopies(stack);
        for (int l = 0; l < copies; l++) {
            poseStack.pushPose();
            if (l > 0) {
                // reference: (rand * 2 - 1) * 0.2 / f9 with f9 = 0.25, applied inside the 0.5 scale
                float spread = 0.2F / 0.25F;
                poseStack.translate((this.random.nextFloat() * 2.0F - 1.0F) * spread,
                        (this.random.nextFloat() * 2.0F - 1.0F) * spread,
                        (this.random.nextFloat() * 2.0F - 1.0F) * spread);
            }
            this.itemRenderer.render(stack, ItemDisplayContext.NONE, false, poseStack, buffer, packedLight,
                    OverlayTexture.NO_OVERLAY, model);
            poseStack.popPose();
        }
    }

    /** 1.7.10 RenderItemZp.renderDroppedItem (2D sprite branch). */
    private void renderFlatBranch(ItemEntity entity, ItemStack stack, BakedModel model,
                                  boolean fancyGraphics, float bobRad, float tumbleRad, Minecraft mc,
                                  PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
        int b0 = itemCopies(stack);
        float h = STACK_THICKNESS + STACK_GAP;
        if (fancyGraphics) {
            float scale = 0.5F * dropScale(stack);
            // tiny lift so the flat sprite does not z-fight with the ground block face
            poseStack.translate(0.0D, 0.02D, 0.0D);
            poseStack.scale(scale, scale, scale);
            if (!entity.onGround()) {
                poseStack.mulPose(new Quaternionf().rotationAxis(tumbleRad, axis111()));
            }
            poseStack.mulPose(Axis.XP.rotationDegrees(-90.0F));
            poseStack.mulPose(Axis.ZP.rotation(bobRad));
            // reference translate(-f7, -f8, -(h * b0 / 2)): quad centre sits at local y = +0.25
            poseStack.translate(0.0D, 0.25D, -h * b0 / 2.0F);
            for (int k = 0; k < b0; k++) {
                poseStack.pushPose();
                if (k > 0) {
                    // reference: (rand * 2 - 1) * 0.3 / 0.5 in the sprite plane + step along its normal
                    float x = (this.random.nextFloat() * 2.0F - 1.0F) * 0.3F / 0.5F;
                    float y = (this.random.nextFloat() * 2.0F - 1.0F) * 0.3F / 0.5F;
                    poseStack.translate(x, y, h);
                } else {
                    poseStack.translate(0.0D, 0.0D, h);
                }
                this.itemRenderer.render(stack, ItemDisplayContext.NONE, false, poseStack, buffer, packedLight,
                        OverlayTexture.NO_OVERLAY, model);
                poseStack.popPose();
            }
        } else {
            // fast graphics (1.7.10 lines 413-443): flat quads, random scatter, no per-type scale.
            float scale = 0.5F;
            poseStack.scale(scale, scale, scale);
            for (int l = 0; l < b0; l++) {
                poseStack.pushPose();
                if (l > 0) {
                    poseStack.translate((this.random.nextFloat() * 2.0F - 1.0F) * 0.3F,
                            (this.random.nextFloat() * 2.0F - 1.0F) * 0.3F,
                            (this.random.nextFloat() * 2.0F - 1.0F) * 0.3F);
                }
                if (entity.onGround()) {
                    poseStack.translate(0.0D, 0.01D, 0.0D);
                    poseStack.mulPose(Axis.XP.rotationDegrees(-90.0F));
                    poseStack.mulPose(Axis.ZP.rotation(bobRad));
                } else {
                    poseStack.mulPose(Axis.YP.rotationDegrees(180.0F - mc.gameRenderer.getMainCamera().getYRot()));
                }
                poseStack.translate(0.0D, 0.25D, 0.0D);
                this.itemRenderer.render(stack, ItemDisplayContext.NONE, false, poseStack, buffer, packedLight,
                        OverlayTexture.NO_OVERLAY, model);
                poseStack.popPose();
            }
        }
    }

    private static Vector3f axis111() {
        return new Vector3f(1.0F, 1.0F, 1.0F).normalize();
    }

    private static boolean isSelected(ItemEntity entity) {
        ItemEntity selected = ZpItemPicker.selectedItem;
        return selected != null && (selected == entity || selected.getId() == entity.getId());
    }

    /** 1.7.10 renderDroppedItem: per-item-type fancyDrop scale. */
    private static float dropScale(ItemStack stack) {
        Item item = stack.getItem();
        if (item instanceof ItemRocket || item instanceof FishingRodItem || item instanceof BowItem
                || item instanceof TieredItem) {
            // ItemSword, ItemTool (digger) and ItemHoe extend TieredItem in 1.20.1.
            return 1.7F;
        }
        if (item instanceof AGunBase gun) {
            AGunBase.GunType type = gun.getRenderType();
            if (type == AGunBase.GunType.CROSSBOW || type == AGunBase.GunType.RIFLE2
                    || type == AGunBase.GunType.RIFLE || type == AGunBase.GunType.RPG) {
                return 2.0F;
            }
            if (type == AGunBase.GunType.PISTOL2) {
                return 1.75F;
            }
            return 1.5F;
        }
        return 1.2F;
    }

    /** 1.7.10 getMiniItemCount thresholds: count <2:1, <16:2, <32:3, else 4. */
    private static int itemCopies(ItemStack stack) {
        int count = stack.getCount();
        if (count < 2) {
            return 1;
        }
        if (count < 16) {
            return 2;
        }
        if (count < 32) {
            return 3;
        }
        return 4;
    }

    /** 1.7.10 getMiniBlockCount thresholds: count >1:2, >5:3, >20:4, >40:5. */
    private static int blockCopies(ItemStack stack) {
        int count = stack.getCount();
        int copies = 1;
        if (count > 1) {
            copies = 2;
        }
        if (count > 5) {
            copies = 3;
        }
        if (count > 20) {
            copies = 4;
        }
        if (count > 40) {
            copies = 5;
        }
        return copies;
    }

    /**
     * 1.7.10 RenderItemZp.passSpecialRender: "[F] <name>" (+ " x<count>" for stacks) in green
     * (0x00FF00, no shadow) on a 0.25 alpha black plate, centered, billboarded to the camera,
     * at y = 0.8 for block items else 0.35, x - 0.1, scale -0.02.
     */
    private void renderPickUpLabel(ItemStack stack, PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.options.hideGui) {
            return;
        }
        String text = "[F] " + stack.getHoverName().getString();
        if (stack.getCount() > 1) {
            text = text + " x" + stack.getCount();
        }
        float f1 = 0.02F;
        float y = stack.getItem() instanceof BlockItem ? 0.8F : 0.35F;
        poseStack.pushPose();
        poseStack.translate(-0.1F, y, 0.0F);
        poseStack.mulPose(this.entityRenderDispatcher.cameraOrientation());
        poseStack.scale(-f1, -f1, f1);
        poseStack.translate(0.0F, 0.05F / f1, 0.0F);
        int width = mc.font.width(text);
        mc.font.drawInBatch(text, -width / 2.0F, 0.0F, 0x00FF00, false, poseStack.last().pose(), buffer,
                Font.DisplayMode.NORMAL, 0x40000000, packedLight);
        poseStack.popPose();
    }
}
