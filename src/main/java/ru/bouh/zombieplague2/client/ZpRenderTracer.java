package ru.bouh.zombieplague2.client;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.joml.Matrix4f;
import ru.bouh.zombieplague2.ZombiePlague2Mod;
import ru.bouh.zombieplague2.items.gun.base.AGunBase;

/**
 * 1.7.10 ru.BouH_.items.gun.render.tracer.RenderTracer: short glowing line segments that fly from
 * the muzzle to the hit point (motion advanced 9 per client tick, drawn for 4 blocks of each step).
 * Ported to a RenderLevelStageEvent.AFTER_LEVEL Tesselator line; GL11 immediate mode is not
 * available in the 1.20.1 core profile. The underwater branch spawns vanilla bubble particles.
 * The sodagun colour (1, 0.1, 1) waits for the sodagun (stage F).
 */
@OnlyIn(Dist.CLIENT)
@Mod.EventBusSubscriber(modid = ZombiePlague2Mod.MODID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class ZpRenderTracer {
    private static final Set<ZpRenderTracer> TRACERS = ConcurrentHashMap.newKeySet();
    private final double startX;
    private final double startY;
    private final double startZ;
    private double motionX;
    private double motionY;
    private double motionZ;
    private double motionXPrev;
    private double motionYPrev;
    private double motionZPrev;
    private final Vec3 startVec;
    private final Vec3 endVec;
    private final float red;
    private final float green;
    private final float blue;
    private final boolean shouldRender;

    public ZpRenderTracer(Player player, boolean shouldRender, double x, double y, double z) {
        Vec3 lookVec = player.getLookAngle();
        double sx = player.getX() + lookVec.x;
        double sz = player.getZ() + lookVec.z;
        this.shouldRender = shouldRender;
        if (player.isLocalPlayer()) {
            ItemStack stack = player.getMainHandItem();
            this.red = 1.0F;
            this.green = 1.0F;
            this.blue = 1.0F;
            if (!stack.isEmpty() && stack.getItem() instanceof AGunBase gun && !gun.isPlayerInOpticScope(stack)) {
                sx -= Mth.cos((float) (player.getYRot() / 180.0F * (float) Math.PI)) * 0.25F;
                sz -= Mth.sin((float) (player.getYRot() / 180.0F * (float) Math.PI)) * 0.25F;
            }
        } else {
            this.red = 1.0F;
            this.green = 1.0F;
            this.blue = 1.0F;
        }
        this.startX = sx;
        this.startZ = sz;
        this.startY = player.getBoundingBox().maxY - (ZpGunRenderState.isInScope() ? 0.35F : 0.325F) + lookVec.y;
        this.startVec = new Vec3(this.startX, this.startY, this.startZ);
        this.endVec = new Vec3(x, y, z);
    }

    public static void register(ZpRenderTracer tracer) {
        if (tracer.startVec.distanceTo(tracer.endVec) > 2.0) {
            TRACERS.add(tracer);
        }
    }

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.START) {
            return;
        }
        for (ZpRenderTracer trace : TRACERS) {
            double length = trace.startVec.distanceTo(trace.endVec);
            if (length <= 0.0) {
                continue;
            }
            trace.motionXPrev = trace.motionX;
            trace.motionYPrev = trace.motionY;
            trace.motionZPrev = trace.motionZ;
            trace.motionX += (trace.endVec.x - trace.startVec.x) / length * 9.0;
            trace.motionY += (trace.endVec.y - trace.startVec.y) / length * 9.0;
            trace.motionZ += (trace.endVec.z - trace.startVec.z) / length * 9.0;
        }
    }

    @SubscribeEvent
    public static void onRenderLevel(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_LEVEL || TRACERS.isEmpty()) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.level == null) {
            return;
        }
        float partialTicks = event.getPartialTick();
        Vec3 cam = event.getCamera().getPosition();
        PoseStack pose = event.getPoseStack();
        pose.pushPose();
        pose.translate(-cam.x, -cam.y, -cam.z);
        for (ZpRenderTracer tracer : TRACERS) {
            if (tracer.render(mc, pose, partialTicks)) {
                TRACERS.remove(tracer);
            }
        }
        pose.popPose();
    }

    private boolean render(Minecraft mc, PoseStack pose, float partialTicks) {
        double length = this.startVec.distanceTo(this.endVec);
        if (length <= 0.0) {
            return true;
        }
        Vec3 newEnd = new Vec3(
                this.startX + (this.endVec.x - this.startVec.x) / length * 4.0,
                this.startY + (this.endVec.y - this.startVec.y) / length * 4.0,
                this.startZ + (this.endVec.z - this.startVec.z) / length * 4.0);
        double speedX = this.motionXPrev + (this.motionX - this.motionXPrev) * partialTicks;
        double speedY = this.motionYPrev + (this.motionY - this.motionYPrev) * partialTicks;
        double speedZ = this.motionZPrev + (this.motionZ - this.motionZPrev) * partialTicks;
        Vec3 start = this.startVec.add(speedX, speedY, speedZ);
        newEnd = newEnd.add(speedX, speedY, speedZ);
        ClientLevel level = mc.level;
        if (level != null) {
            BlockPos bl = new BlockPos(Mth.floor(start.x), Mth.floor(start.y), Mth.floor(start.z));
            if (level.getFluidState(bl).is(FluidTags.WATER)) {
                // 1.7.10: bubble particles at start and newEnd when the water block is still (metadata 0/9).
                level.addParticle(ParticleTypes.BUBBLE, start.x, start.y, start.z, 0.0, 0.0, 0.0);
                level.addParticle(ParticleTypes.BUBBLE, newEnd.x, newEnd.y, newEnd.z, 0.0, 0.0, 0.0);
            } else if (this.shouldRender) {
                Matrix4f matrix = pose.last().pose();
                RenderSystem.setShader(GameRenderer::getPositionColorShader);
                RenderSystem.enableBlend();
                RenderSystem.defaultBlendFunc();
                Tesselator tesselator = Tesselator.getInstance();
                BufferBuilder buffer = tesselator.getBuilder();
                buffer.begin(VertexFormat.Mode.LINES, DefaultVertexFormat.POSITION_COLOR);
                buffer.vertex(matrix, (float) start.x, (float) start.y, (float) start.z)
                        .color(this.red, this.green, this.blue, 0.825F).endVertex();
                buffer.vertex(matrix, (float) newEnd.x, (float) newEnd.y, (float) newEnd.z)
                        .color(this.red, this.green, this.blue, 0.825F).endVertex();
                tesselator.end();
                RenderSystem.disableBlend();
            }
        }
        return this.startVec.distanceTo(newEnd) > this.startVec.distanceTo(this.endVec);
    }
}
