package ru.bouh.zombieplague2.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.client.event.RenderHandEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.ForgeRegistries;
import ru.bouh.zombieplague2.ZombiePlague2Mod;
import ru.bouh.zombieplague2.items.gun.base.AGunBase;
import ru.bouh.zombieplague2.items.gun.modules.base.EnumModule;
import ru.bouh.zombieplague2.items.gun.modules.base.ItemModule;
import ru.bouh.zombieplague2.items.gun.modules.base.ModuleInfo;

/**
 * 1.20.1 first-person 3D gun renderer replacing the flat vanilla item in hand
 * (port of the GunItemRender first-person branch). Draws the 16x16 gun icon extruded into a
 * layered slab with module overlay icons, recoil / reload / run / scope / shutter animations and
 * the muzzle flash texture.
 */
@OnlyIn(Dist.CLIENT)
@Mod.EventBusSubscriber(modid = ZombiePlague2Mod.MODID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class ZpGunRenderer {
    private ZpGunRenderer() {
    }

    @SubscribeEvent
    public static void onRenderHand(RenderHandEvent event) {
        if (event.getHand() != InteractionHand.MAIN_HAND) {
            return;
        }
        ItemStack stack = event.getItemStack();
        if (stack.isEmpty() || !(stack.getItem() instanceof AGunBase gun)) {
            return;
        }
        event.setCanceled(true);
        if (gun.isPlayerInOpticScope(stack)) {
            return;
        }
        renderFirstPerson(event.getPoseStack(), event.getMultiBufferSource(), stack, gun, event.getPartialTick());
    }

    private static void renderFirstPerson(PoseStack pose, MultiBufferSource buffer, ItemStack stack,
                                          AGunBase gun, float partial) {
        LocalPlayer player = Minecraft.getInstance().player;
        if (player == null) {
            return;
        }
        AGunBase.GunType type = gun.getRenderType();
        float scale;
        float tx;
        float ty;
        float tz;
        float yaw;
        float pitch;
        if (type == AGunBase.GunType.RPG) {
            scale = 0.52F;
            tx = 0.34F;
            ty = -0.34F;
            tz = -0.85F;
            yaw = -15.0F;
            pitch = 2.0F;
        } else if (type == AGunBase.GunType.CROSSBOW) {
            scale = 0.44F;
            tx = 0.34F;
            ty = -0.30F;
            tz = -0.75F;
            yaw = -18.0F;
            pitch = 4.0F;
        } else if (type == AGunBase.GunType.RIFLE || type == AGunBase.GunType.RIFLE2) {
            scale = 0.42F;
            tx = 0.32F;
            ty = -0.28F;
            tz = -0.72F;
            yaw = -18.0F;
            pitch = 4.0F;
        } else {
            scale = 0.30F;
            tx = 0.36F;
            ty = -0.28F;
            tz = -0.58F;
            yaw = -16.0F;
            pitch = 4.0F;
        }

        float reload = ZpGunRenderState.getReload(partial);
        float run = ZpGunRenderState.getRun(partial);
        float recoil = ZpGunRenderState.getRecoilInterp(partial);
        float scope = ZpGunRenderState.getScope(partial);
        float shutter = ZpGunRenderState.getShutter(partial);
        boolean watching = ZpGunRenderState.isWatchingGun();

        pose.pushPose();
        pose.translate(tx, ty, tz);
        pose.mulPose(Axis.YP.rotationDegrees(yaw));
        pose.mulPose(Axis.XP.rotationDegrees(pitch));
        pose.scale(scale, scale, scale);
        if (watching) {
            pose.mulPose(Axis.YP.rotationDegrees(25.0F));
            pose.mulPose(Axis.XP.rotationDegrees(-10.0F));
            pose.translate(-0.15F, 0.05F, 0.0F);
        }
        pose.translate(-scope * 0.22F, scope * 0.10F, 0.0F);
        pose.mulPose(Axis.YP.rotationDegrees(scope * 1.2F));
        pose.translate(recoil * 0.07F, recoil * 0.035F, 0.0F);
        pose.mulPose(Axis.XP.rotationDegrees(-recoil * 2.5F));
        pose.translate(shutter * -0.01F, shutter * -0.02F, 0.0F);
        pose.mulPose(Axis.ZP.rotationDegrees(shutter * 0.5F));
        pose.translate(0.0F, run * 0.016F, 0.0F);
        pose.mulPose(Axis.XP.rotationDegrees(run * 0.5F));
        pose.mulPose(Axis.ZP.rotationDegrees(run * 1.0F));
        pose.mulPose(Axis.YP.rotationDegrees(reload * 1.2F));
        pose.mulPose(Axis.XP.rotationDegrees(reload * 1.4F));
        pose.mulPose(Axis.ZP.rotationDegrees(reload * 1.0F));

        ResourceLocation gunTexture = gunTexture(stack);
        drawExtruded(pose, buffer, gunTexture);
        drawModule(pose, buffer, stack, gun, EnumModule.SCOPE);
        drawModule(pose, buffer, stack, gun, EnumModule.BARREL);
        drawModule(pose, buffer, stack, gun, EnumModule.UNDERBARREL);

        if (ZpGunRenderState.muzzleFlashTimer > 0 && gun.addTranslateMuzzle1st(player, stack)
                && !player.isInWater()) {
            int id = Math.floorMod(ZpGunRenderState.muzzleFlashId, 6) + 1;
            ResourceLocation flash = new ResourceLocation(ZombiePlague2Mod.MODID,
                    "textures/misc/muzzleflash" + id + ".png");
            pose.pushPose();
            pose.translate(0.52F, 0.08F, 0.03F);
            pose.mulPose(Axis.ZP.rotationDegrees(40.0F));
            drawQuad(pose, buffer, RenderType.entityTranslucent(flash), 0.75F, 0.0F, 0.0F);
            pose.popPose();
        }
        pose.popPose();
    }

    private static ResourceLocation gunTexture(ItemStack stack) {
        ResourceLocation key = ForgeRegistries.ITEMS.getKey(stack.getItem());
        String path = key == null ? "deagle" : key.getPath();
        if (key != null && "crossbow".equals(path) && stack.hasTag()
                && stack.getTag().getCompound("zombieplague2").getInt("ammo") == 1
                && Minecraft.getInstance().getResourceManager().getResource(
                new ResourceLocation(key.getNamespace(), "textures/item/crossbow_1.png")).isPresent()) {
            path = "crossbow_1";
        }
        String namespace = key == null ? ZombiePlague2Mod.MODID : key.getNamespace();
        return new ResourceLocation(namespace, "textures/item/" + path + ".png");
    }

    private static void drawModule(PoseStack pose, MultiBufferSource buffer, ItemStack stack, AGunBase gun,
                                   EnumModule slot) {
        ModuleInfo info = gun.getCurrentModule(stack, slot);
        if (info == null || !info.isShouldBeRendered()) {
            return;
        }
        ItemModule module = info.getMod();
        if (module == null) {
            return;
        }
        ResourceLocation key = ForgeRegistries.ITEMS.getKey(module);
        if (key == null) {
            return;
        }
        ResourceLocation tex = new ResourceLocation(key.getNamespace(), "textures/item/" + key.getPath() + ".png");
        if (Minecraft.getInstance().getResourceManager().getResource(tex).isEmpty()) {
            return;
        }
        pose.pushPose();
        pose.translate(info.getXOffset() * 0.0625F, info.getYOffset() * 0.0625F, 0.01F);
        drawQuad(pose, buffer, RenderType.entityCutoutNoCull(tex), 1.0F, 0.0F, 0.0F);
        pose.popPose();
    }

    private static void drawExtruded(PoseStack pose, MultiBufferSource buffer, ResourceLocation texture) {
        VertexConsumer vc = buffer.getBuffer(RenderType.entityCutoutNoCull(texture));
        org.joml.Matrix4f m = pose.last().pose();
        int layers = 6;
        for (int i = 0; i < layers; i++) {
            float z = -i * 0.012F;
            int shade = Math.max(80, 255 - i * 32);
            float u0 = 0.0F;
            float u1 = 1.0F;
            float v0 = 0.0F;
            float v1 = 1.0F;
            vc.vertex(m, -0.5F, -0.5F, z).color(shade, shade, shade, 255).uv(u0, v1)
                    .overlayCoords(OverlayTexture.NO_OVERLAY).uv2(LightTexture.FULL_BRIGHT).normal(0.0F, 1.0F, 0.0F).endVertex();
            vc.vertex(m, 0.5F, -0.5F, z).color(shade, shade, shade, 255).uv(u1, v1)
                    .overlayCoords(OverlayTexture.NO_OVERLAY).uv2(LightTexture.FULL_BRIGHT).normal(0.0F, 1.0F, 0.0F).endVertex();
            vc.vertex(m, 0.5F, 0.5F, z).color(shade, shade, shade, 255).uv(u1, v0)
                    .overlayCoords(OverlayTexture.NO_OVERLAY).uv2(LightTexture.FULL_BRIGHT).normal(0.0F, 1.0F, 0.0F).endVertex();
            vc.vertex(m, -0.5F, 0.5F, z).color(shade, shade, shade, 255).uv(u0, v0)
                    .overlayCoords(OverlayTexture.NO_OVERLAY).uv2(LightTexture.FULL_BRIGHT).normal(0.0F, 1.0F, 0.0F).endVertex();
        }
    }

    private static void drawQuad(PoseStack pose, MultiBufferSource buffer, RenderType type,
                                 float size, float ox, float oy) {
        VertexConsumer vc = buffer.getBuffer(type);
        org.joml.Matrix4f m = pose.last().pose();
        float s = size * 0.5F;
        vc.vertex(m, ox - s, oy - s, 0.0F).color(255, 255, 255, 255).uv(0.0F, 1.0F)
                .overlayCoords(OverlayTexture.NO_OVERLAY).uv2(LightTexture.FULL_BRIGHT).normal(0.0F, 0.0F, 1.0F).endVertex();
        vc.vertex(m, ox + s, oy - s, 0.0F).color(255, 255, 255, 255).uv(1.0F, 1.0F)
                .overlayCoords(OverlayTexture.NO_OVERLAY).uv2(LightTexture.FULL_BRIGHT).normal(0.0F, 0.0F, 1.0F).endVertex();
        vc.vertex(m, ox + s, oy + s, 0.0F).color(255, 255, 255, 255).uv(1.0F, 0.0F)
                .overlayCoords(OverlayTexture.NO_OVERLAY).uv2(LightTexture.FULL_BRIGHT).normal(0.0F, 0.0F, 1.0F).endVertex();
        vc.vertex(m, ox - s, oy + s, 0.0F).color(255, 255, 255, 255).uv(0.0F, 0.0F)
                .overlayCoords(OverlayTexture.NO_OVERLAY).uv2(LightTexture.FULL_BRIGHT).normal(0.0F, 0.0F, 1.0F).endVertex();
    }
}

