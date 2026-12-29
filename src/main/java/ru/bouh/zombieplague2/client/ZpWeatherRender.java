package ru.bouh.zombieplague2.client;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import java.util.Random;
import net.minecraft.client.GraphicsStatus;
import net.minecraft.client.Minecraft;
import net.minecraft.client.ParticleStatus;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.client.event.ViewportEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.joml.Matrix4f;
import ru.bouh.zombieplague2.ZombiePlague2Mod;
import ru.bouh.zombieplague2.gameplay.ZpWorldManager;
import ru.bouh.zombieplague2.registry.ZpParticles;
import ru.bouh.zombieplague2.weather.base.WeatherFog;
import ru.bouh.zombieplague2.weather.base.WeatherHandler;
import ru.bouh.zombieplague2.weather.base.WeatherRain;

/**
 * 1.7.10 weather client renderers: weather.render.RenderFog, RenderRain and RenderSandStorm,
 * plus the client half of WeatherHandler.onClientTick (strength interpolation and the
 * addRainParticles / addStormParticles calls).
 * Port notes:
 * - GL11 immediate mode is gone: the weather quads use the Tesselator with POSITION_TEX_COLOR and
 *   GameRenderer.getPositionTexColorShader; the fog uses ViewportEvent.RenderFog /
 *   ViewportEvent.ComputeFogColor instead of GL fog start/end and FogColors.
 * - the old EntityRenderer fields (rainXCoords/rainZCoords arrays, random, nextSoundRain, ticks)
 *   live here; ticks = RenderLevelStageEvent.getRenderTick().
 * - 1.7 biome flags (canSpawnLightningBolt/getEnableSnow/temperatureAtHeight) map to
 *   Biome.getPrecipitationAt(pos); the desert hard-codes Biomes.DESERT (desert_hills no longer
 *   exists as a biome in 1.20.1).
 * - the 1.7 light map (Tessellator.setBrightness) is baked into the vertex colour from
 *   Level.getRawBrightness(pos, 0).
 * - Main.settingsZp.ambientVolume is not ported, so the rain ambient sound is always allowed
 *   (nextSoundRain counter kept as in the original).
 * - medium-strength snow uses rain.png, exactly as the original locationSnowPng constant did.
 */
@OnlyIn(Dist.CLIENT)
@Mod.EventBusSubscriber(modid = ZombiePlague2Mod.MODID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class ZpWeatherRender {
    private static final ResourceLocation RAIN = tex("rain");
    private static final ResourceLocation WEAK_RAIN = tex("weak_rain");
    private static final ResourceLocation STRONG_RAIN = tex("strong_rain");
    /** 1.7.10 RenderRain.locationSnowPng = rain.png (kept as in the original). */
    private static final ResourceLocation SNOW = tex("rain");
    private static final ResourceLocation WEAK_SNOW = tex("weak_snow");
    private static final ResourceLocation STRONG_SNOW = tex("strong_snow");
    private static final ResourceLocation SAND_STORM = tex("sand_storm");
    private static final ResourceLocation WEAK_SAND_STORM = tex("weak_sand_storm");
    private static final ResourceLocation STRONG_SAND_STORM = tex("strong_sand_storm");
    /** 1.7.10 EntityRenderer.rainXCoords / rainZCoords (float[1024]). */
    private static final float[] RAIN_X_COORDS = new float[1024];
    private static final float[] RAIN_Z_COORDS = new float[1024];
    private static boolean rainCoordsReady;
    /** 1.7.10 EntityRenderer.random. */
    private static final Random RANDOM = new Random();
    /** 1.7.10 EntityRenderer.nextSoundRain. */
    private static int nextSoundRain;
    /** 1.7.10 EntityRenderer.ticks; updated on every frame from RenderLevelStageEvent.getRenderTick(). */
    private static int renderTicks;

    private ZpWeatherRender() {
    }

    private static ResourceLocation tex(String name) {
        return new ResourceLocation(ZombiePlague2Mod.MODID, "textures/misc/" + name + ".png");
    }

    private static void ensureRainCoords() {
        if (rainCoordsReady) {
            return;
        }
        rainCoordsReady = true;
        for (int i = 0; i < 32; i++) {
            for (int j = 0; j < 32; j++) {
                float f2 = j - 16;
                float f3 = i - 16;
                float f4 = Mth.sqrt(f2 * f2 + f3 * f3);
                RAIN_X_COORDS[i << 5 | j] = -f3 / f4;
                RAIN_Z_COORDS[i << 5 | j] = f2 / f4;
            }
        }
    }

    /** 1.7.10 WeatherHandler.onClientTick (client side): interpolation and particle spawning. */
    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.START) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        ClientLevel level = mc.level;
        if (level == null || !level.dimensionType().hasSkyLight()) {
            return;
        }
        WeatherRain weatherRain = WeatherHandler.instance.getWeatherRain();
        WeatherFog weatherFog = WeatherHandler.instance.getWeatherFog();
        weatherRain.prevCloudStrength = weatherRain.currentCloudStrength;
        addRainParticles(mc, level);
        addStormParticles(mc, level);
        float f1 = Math.max(weatherRain.cloudStrength, Math.min(weatherFog.currentFogDepth, 0.75F));
        if (weatherRain.currentCloudStrength <= f1) {
            weatherRain.currentCloudStrength = Math.min(weatherRain.currentCloudStrength + 0.002F, f1);
        } else {
            weatherRain.currentCloudStrength = Math.max(weatherRain.currentCloudStrength - 0.002F, 0.0F);
        }
        if (weatherFog.currentFogDepth <= weatherFog.fogDepth) {
            weatherFog.currentFogDepth = Math.min(weatherFog.currentFogDepth + 0.02F, weatherFog.fogDepth);
        } else {
            weatherFog.currentFogDepth = Math.max(weatherFog.currentFogDepth - 0.02F, 0.0F);
        }
        if (weatherRain.currentRainStrength <= weatherRain.rainStrength) {
            weatherRain.currentRainStrength = Math.min(weatherRain.currentRainStrength + 0.002F, weatherRain.rainStrength);
        } else {
            weatherRain.currentRainStrength = Math.max(weatherRain.currentRainStrength - 0.002F, 0.0F);
        }
    }

    /** 1.7.10 RenderFog.onFog(RenderFogEvent): fog depth limits the view. */
    @SubscribeEvent
    public static void onRenderFog(ViewportEvent.RenderFog event) {
        WeatherFog weatherFog = WeatherHandler.instance.getWeatherFog();
        float farPlane = event.getFarPlaneDistance();
        if (weatherFog.currentFogDepth > 0.0F) {
            float f1 = 20.0F + farPlane * (1.0F - weatherFog.currentFogDepth / 20.0F);
            event.setNearPlaneDistance(f1 * Math.min(1.0F - weatherFog.currentFogDepth / 20.0F, 0.75F));
            event.setFarPlaneDistance(f1);
        } else {
            float f1 = farPlane + 20.0F;
            event.setNearPlaneDistance(f1 * 0.75F);
            event.setFarPlaneDistance(f1);
        }
    }

    /** 1.7.10 RenderFog.onFog(FogColors): fog takes the sky colour, dimmed by the current rain. */
    @SubscribeEvent
    public static void onComputeFogColor(ViewportEvent.ComputeFogColor event) {
        Minecraft mc = Minecraft.getInstance();
        ClientLevel level = mc.level;
        if (level == null || mc.player == null) {
            return;
        }
        float partial = (float) event.getPartialTick();
        Vec3 rgb = level.getSkyColor(mc.player.position(), partial);
        float del = 1.0F - level.getRainLevel(partial) * 0.5F;
        if (!mc.player.isInWater()) {
            event.setRed((float) (rgb.x * del));
            event.setGreen((float) (rgb.y * del));
            event.setBlue((float) (rgb.z * del));
            if (ZpWorldManager.is7Night(level)) {
                float plagueMultiplier = get7NightBrightness(mc.player);
                event.setBlue(event.getBlue() * plagueMultiplier);
                event.setRed(event.getRed() * 1.0F);
                event.setGreen(event.getGreen() * plagueMultiplier);
            }
        }
    }

    /** 1.7.10 FXHook.get7NightBrightness. */
    private static float get7NightBrightness(Entity player) {
        int i = (int) (player.level().getDayTime() % 24000L) - 9000;
        if (i < 0) {
            i = 0;
        }
        return (float) Math.pow(i / 7500.0F - 1.0F, 2.0);
    }

    /** 1.7.10 RenderRain / RenderSandStorm render(RenderWorldLastEvent). */
    @SubscribeEvent
    public static void onRenderLevel(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_WEATHER) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        ClientLevel level = mc.level;
        if (level == null || mc.player == null) {
            return;
        }
        renderTicks = event.getRenderTick();
        float partialTicks = event.getPartialTick();
        Entity viewEntity = event.getCamera().getEntity();
        if (viewEntity == null) {
            viewEntity = mc.player;
        }
        Vec3 cam = event.getCamera().getPosition();
        PoseStack pose = event.getPoseStack();
        pose.pushPose();
        pose.translate(-cam.x, -cam.y, -cam.z);
        Matrix4f matrix = pose.last().pose();
        renderRainQuads(mc, level, viewEntity, partialTicks, matrix);
        renderSandStormQuads(mc, level, viewEntity, partialTicks, matrix);
        pose.popPose();
    }

    /** 1.7.10 RenderRain.renderSandStorm (the rain/snow quad pass). */
    private static void renderRainQuads(Minecraft mc, ClientLevel level, Entity viewEntity, float partialTicks, Matrix4f matrix) {
        float f1 = WeatherHandler.instance.getWeatherRain().currentRainStrength;
        if (f1 <= 0.0F) {
            return;
        }
        ensureRainCoords();
        int k2 = Mth.floor(viewEntity.getX());
        int l2 = Mth.floor(viewEntity.getY());
        int i3 = Mth.floor(viewEntity.getZ());
        double d1 = viewEntity.yo + (viewEntity.getY() - viewEntity.yo) * partialTicks;
        int k = Mth.floor(d1);
        int b0 = mc.options.graphicsMode().get() != GraphicsStatus.FAST ? 10 : 5;
        float f5 = renderTicks + partialTicks;
        ResourceLocation rainTexture = f1 <= 0.3F ? WEAK_RAIN : (f1 <= 0.5F ? RAIN : STRONG_RAIN);
        ResourceLocation snowTexture = f1 <= 0.3F ? WEAK_SNOW : (f1 <= 0.5F ? SNOW : STRONG_SNOW);
        QuadBatch batch = beginWeatherBatch(matrix);
        for (int l = i3 - b0; l <= i3 + b0; l++) {
            for (int i1 = k2 - b0; i1 <= k2 + b0; i1++) {
                int j1 = (l - i3 + 16) * 32 + i1 - k2 + 16;
                float f6 = RAIN_X_COORDS[j1] * 0.5F;
                float f7 = RAIN_Z_COORDS[j1] * 0.5F;
                int k1 = level.getHeight(Heightmap.Types.MOTION_BLOCKING, i1, l);
                BlockPos topPos = new BlockPos(i1, k1, l);
                Biome.Precipitation precipitation = level.getBiome(topPos).value().getPrecipitationAt(topPos);
                if (precipitation == Biome.Precipitation.NONE) {
                    continue;
                }
                int l1 = l2 - b0;
                int i2 = l2 + b0;
                if (l1 < k1) {
                    l1 = k1;
                }
                if (i2 < k1) {
                    i2 = k1;
                }
                int j2 = Math.max(k1, k);
                if (l1 == i2) {
                    continue;
                }
                RANDOM.setSeed((long) i1 * i1 * 3121L + i1 * 45238971L ^ (long) l * l * 418711L + l * 13761L);
                if (precipitation == Biome.Precipitation.RAIN) {
                    float f10 = ((renderTicks + i1 * i1 * 3121 + i1 * 45238971 + l * l * 418711 + l * 13761 & 31) + partialTicks) / 32.0F * (3.0F + RANDOM.nextFloat());
                    double d3 = i1 + 0.5F - viewEntity.getX();
                    double d4 = l + 0.5F - viewEntity.getZ();
                    float f12 = Mth.sqrt((float) (d3 * d3 + d4 * d4)) / b0;
                    float alpha = ((1.0F - f12 * f12) * 0.5F + 0.5F) * f1;
                    float brightness = brightnessAt(level, i1, j2, l);
                    batch.vertex(rainTexture, i1 - f6 + 0.5F, l1, l - f7 + 0.5F, 0.0F, l1 / 4.0F + f10, brightness, alpha);
                    batch.vertex(rainTexture, i1 + f6 + 0.5F, l1, l + f7 + 0.5F, 1.0F, l1 / 4.0F + f10, brightness, alpha);
                    batch.vertex(rainTexture, i1 + f6 + 0.5F, i2, l + f7 + 0.5F, 1.0F, i2 / 4.0F + f10, brightness, alpha);
                    batch.vertex(rainTexture, i1 - f6 + 0.5F, i2, l - f7 + 0.5F, 0.0F, i2 / 4.0F + f10, brightness, alpha);
                } else {
                    float f10 = ((renderTicks & 511) + partialTicks) / 512.0F;
                    float f16 = RANDOM.nextFloat() + f5 * 0.01F * (float) RANDOM.nextGaussian();
                    float f11 = RANDOM.nextFloat() + f5 * (float) RANDOM.nextGaussian() * 0.001F;
                    double d4 = i1 + 0.5F - viewEntity.getX();
                    double d5 = l + 0.5F - viewEntity.getZ();
                    float f14 = Mth.sqrt((float) (d4 * d4 + d5 * d5)) / b0;
                    float alpha = ((1.0F - f14 * f14) * 0.3F + 0.5F) * f1;
                    float brightness = (brightnessAt(level, i1, j2, l) * 3.0F + 1.0F) / 4.0F;
                    batch.vertex(snowTexture, i1 - f6 + 0.5F, l1, l - f7 + 0.5F, 0.0F + f16, l1 / 4.0F + f10 + f11, brightness, alpha);
                    batch.vertex(snowTexture, i1 + f6 + 0.5F, l1, l + f7 + 0.5F, 1.0F + f16, l1 / 4.0F + f10 + f11, brightness, alpha);
                    batch.vertex(snowTexture, i1 + f6 + 0.5F, i2, l + f7 + 0.5F, 1.0F + f16, i2 / 4.0F + f10 + f11, brightness, alpha);
                    batch.vertex(snowTexture, i1 - f6 + 0.5F, i2, l - f7 + 0.5F, 0.0F + f16, i2 / 4.0F + f10 + f11, brightness, alpha);
                }
            }
        }
        batch.finish();
    }

    /** 1.7.10 RenderSandStorm.renderSandStorm: desert-only dust curtain over the same columns. */
    private static void renderSandStormQuads(Minecraft mc, ClientLevel level, Entity viewEntity, float partialTicks, Matrix4f matrix) {
        float f1 = WeatherHandler.instance.getWeatherRain().currentRainStrength;
        if (f1 <= 0.0F) {
            return;
        }
        ensureRainCoords();
        int k2 = Mth.floor(viewEntity.getX());
        int l2 = Mth.floor(viewEntity.getY());
        int i3 = Mth.floor(viewEntity.getZ());
        double d1 = viewEntity.yo + (viewEntity.getY() - viewEntity.yo) * partialTicks;
        int k = Mth.floor(d1);
        int b0 = mc.options.graphicsMode().get() != GraphicsStatus.FAST ? 15 : 8;
        ResourceLocation stormTexture = f1 <= 0.3F ? WEAK_SAND_STORM : (f1 <= 0.5F ? SAND_STORM : STRONG_SAND_STORM);
        QuadBatch batch = beginWeatherBatch(matrix);
        for (int l = i3 - b0; l <= i3 + b0; l++) {
            for (int i1 = k2 - b0; i1 <= k2 + b0; i1++) {
                int j1 = (l - i3 + 16) * 32 + i1 - k2 + 16;
                float f6 = RAIN_X_COORDS[j1] * 0.5F;
                float f7 = RAIN_Z_COORDS[j1] * 0.5F;
                int k1 = level.getHeight(Heightmap.Types.MOTION_BLOCKING, i1, l);
                BlockPos topPos = new BlockPos(i1, k1, l);
                if (!level.getBiome(topPos).is(Biomes.DESERT)) {
                    continue;
                }
                int l1 = l2 - b0;
                int i2 = l2 + b0;
                if (l1 < k1) {
                    l1 = k1;
                }
                if (i2 < k1) {
                    i2 = k1;
                }
                int j2 = Math.max(k1, k);
                if (l1 == i2) {
                    continue;
                }
                RANDOM.setSeed((long) i1 * i1 * 3121L + i1 * 45238971L ^ (long) l * l * 418711L + l * 13761L);
                float f10 = ((renderTicks + i1 * i1 * 3121 + i1 * 45238971 + l * l * 418711 + l * 13761 & 31) + partialTicks) / 28.0F * (3.0F + RANDOM.nextFloat());
                float f11 = ((renderTicks + i1 * i1 * 3121 + i1 * 45238971 + l * l * 418711 + l * 13761 & 31) + partialTicks) / 256.0F * (2.0F + RANDOM.nextFloat());
                double d3 = i1 + 0.5F - viewEntity.getX();
                double d4 = l + 0.5F - viewEntity.getZ();
                float f12 = Mth.sqrt((float) (d3 * d3 + d4 * d4)) / b0;
                float alpha = ((1.0F - f12 * f12) * 0.5F + 0.5F) * f1;
                float brightness = brightnessAt(level, i1, j2, l);
                batch.vertex(stormTexture, i1 - f6 + 0.5F, l1, l - f7 + 0.5F, 0.0F + f10, l1 / 4.0F + f11, brightness, alpha);
                batch.vertex(stormTexture, i1 + f6 + 0.5F, l1, l + f7 + 0.5F, 1.0F + f10, l1 / 4.0F + f11, brightness, alpha);
                batch.vertex(stormTexture, i1 + f6 + 0.5F, i2, l + f7 + 0.5F, 1.0F + f10, i2 / 4.0F + f11, brightness, alpha);
                batch.vertex(stormTexture, i1 - f6 + 0.5F, i2, l - f7 + 0.5F, 0.0F + f10, i2 / 4.0F + f11, brightness, alpha);
            }
        }
        batch.finish();
    }

    /** 1.7.10 getLightBrightnessForSkyBlocks replacement, baked into the vertex colour. */
    private static float brightnessAt(ClientLevel level, int x, int y, int z) {
        int raw = level.getRawBrightness(new BlockPos(x, y, z), 0);
        return Mth.clamp(raw / 15.0F, 0.05F, 1.0F);
    }

    private static QuadBatch beginWeatherBatch(Matrix4f matrix) {
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableCull();
        RenderSystem.setShader(GameRenderer::getPositionTexColorShader);
        return new QuadBatch(matrix);
    }

    /**
     * Immediate-mode quad buffer that rebinds the texture when the pass switches between the
     * rain and snow textures (the original closed and reopened the Tessellator at that point).
     */
    private static final class QuadBatch {
        private final Matrix4f matrix;
        private BufferBuilder buffer;
        private ResourceLocation texture;
        private boolean open;

        private QuadBatch(Matrix4f matrix) {
            this.matrix = matrix;
        }

        void vertex(ResourceLocation tex, float x, float y, float z, float u, float v, float brightness, float alpha) {
            if (!this.open || !tex.equals(this.texture)) {
                this.flush();
                RenderSystem.setShaderTexture(0, tex);
                this.buffer = Tesselator.getInstance().getBuilder();
                this.buffer.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX_COLOR);
                this.texture = tex;
                this.open = true;
            }
            this.buffer.vertex(this.matrix, x, y, z).uv(u, v).color(brightness, brightness, brightness, alpha).endVertex();
        }

        void flush() {
            if (this.open) {
                Tesselator.getInstance().end();
                this.open = false;
            }
        }

        void finish() {
            this.flush();
            RenderSystem.enableCull();
            RenderSystem.disableBlend();
        }
    }

    /** 1.7.10 RenderRain.addRainParticles. */
    private static void addRainParticles(Minecraft mc, ClientLevel level) {
        float f = WeatherHandler.instance.getWeatherRain().currentRainStrength;
        if (mc.options.graphicsMode().get() == GraphicsStatus.FAST) {
            f /= 2.0F;
        }
        if (f == 0.0F) {
            return;
        }
        RANDOM.setSeed((long) renderTicks * 312987231L);
        Entity viewEntity = mc.getCameraEntity();
        if (viewEntity == null) {
            viewEntity = mc.player;
        }
        if (viewEntity == null) {
            return;
        }
        int i = Mth.floor(viewEntity.getX());
        int j = Mth.floor(viewEntity.getY());
        int k = Mth.floor(viewEntity.getZ());
        int b0 = 20;
        double d0 = 0.0;
        double d1 = 0.0;
        double d2 = 0.0;
        int l = 0;
        int i1 = (int) (120.0F * f * f);
        ParticleStatus particleStatus = mc.options.particles().get();
        if (particleStatus == ParticleStatus.DECREASED) {
            i1 >>= 1;
        } else if (particleStatus == ParticleStatus.MINIMAL) {
            i1 = 0;
        }
        for (int j1 = 0; j1 < i1; j1++) {
            int k1 = i + RANDOM.nextInt(b0) - RANDOM.nextInt(b0);
            int l1 = k + RANDOM.nextInt(b0) - RANDOM.nextInt(b0);
            int i2 = level.getHeight(Heightmap.Types.MOTION_BLOCKING, k1, l1);
            BlockPos belowPos = new BlockPos(k1, i2 - 1, l1);
            BlockState below = level.getBlockState(belowPos);
            BlockPos topPos = new BlockPos(k1, i2, l1);
            Biome.Precipitation precipitation = level.getBiome(topPos).value().getPrecipitationAt(topPos);
            if (i2 <= j + b0 && i2 >= j - b0 && precipitation == Biome.Precipitation.RAIN) {
                float f1 = RANDOM.nextFloat();
                float f2 = RANDOM.nextFloat();
                double minY = below.getCollisionShape(level, belowPos).min(Direction.Axis.Y);
                double py = i2 + 0.1F - minY;
                if (below.getFluidState().is(FluidTags.WATER)) {
                    level.addParticle(ParticleTypes.SMOKE, k1 + f1, py, l1 + f2, 0.0, 0.0, 0.0);
                } else if (!below.isAir()) {
                    if (RANDOM.nextInt(++l) == 0) {
                        d0 = k1 + f1;
                        d1 = py;
                        d2 = l1 + f2;
                    }
                    level.addParticle(ParticleTypes.RAIN, k1 + f1, py, l1 + f2, 0.0, 0.0, 0.0);
                }
            }
        }
        if (l > 0 && RANDOM.nextInt(3) < nextSoundRain++) {
            nextSoundRain = 0;
            float f1 = Math.max(f + 0.3F, 0.75F);
            float f2 = f * 2.0F;
            if (d1 > viewEntity.getY() + 1.0
                    && level.getHeight(Heightmap.Types.MOTION_BLOCKING, Mth.floor(viewEntity.getX()), Mth.floor(viewEntity.getZ()))
                    > Mth.floor(viewEntity.getY())) {
                level.playLocalSound(d0, d1, d2, SoundEvents.WEATHER_RAIN, SoundSource.WEATHER, 0.15F * f2, f1, false);
            } else {
                level.playLocalSound(d0, d1, d2, SoundEvents.WEATHER_RAIN, SoundSource.WEATHER, 0.25F * f2, f1, false);
            }
        }
    }

    /** 1.7.10 RenderSandStorm.addStormParticles. */
    private static void addStormParticles(Minecraft mc, ClientLevel level) {
        float f = WeatherHandler.instance.getWeatherRain().currentRainStrength;
        if (mc.options.graphicsMode().get() == GraphicsStatus.FAST) {
            f /= 2.0F;
        }
        if (f == 0.0F) {
            return;
        }
        RANDOM.setSeed((long) renderTicks * 312987231L);
        Entity viewEntity = mc.getCameraEntity();
        if (viewEntity == null) {
            viewEntity = mc.player;
        }
        if (viewEntity == null) {
            return;
        }
        int i = Mth.floor(viewEntity.getX());
        int j = Mth.floor(viewEntity.getY());
        int k = Mth.floor(viewEntity.getZ());
        int b0 = 20;
        int i1 = (int) (120.0F * f * f);
        ParticleStatus particleStatus = mc.options.particles().get();
        if (particleStatus == ParticleStatus.DECREASED) {
            i1 >>= 1;
        } else if (particleStatus == ParticleStatus.MINIMAL) {
            i1 = 0;
        }
        for (int j1 = 0; j1 < i1; j1++) {
            int k1 = i + RANDOM.nextInt(b0) - RANDOM.nextInt(b0);
            int l1 = k + RANDOM.nextInt(b0) - RANDOM.nextInt(b0);
            int i2 = level.getHeight(Heightmap.Types.MOTION_BLOCKING, k1, l1);
            BlockPos belowPos = new BlockPos(k1, i2 - 1, l1);
            BlockState below = level.getBlockState(belowPos);
            BlockPos topPos = new BlockPos(k1, i2, l1);
            if (i2 <= j + b0 && i2 >= j - b0 && level.getBiome(topPos).is(Biomes.DESERT)) {
                float f1 = RANDOM.nextFloat();
                float f2 = RANDOM.nextFloat();
                if (!below.isAir() && below.getFluidState().isEmpty()) {
                    double minY = below.getCollisionShape(level, belowPos).min(Direction.Axis.Y);
                    level.addParticle(ZpParticles.SAND.get(), k1 + f1, i2 + 0.1F - minY, l1 + f2, 0.0, 0.0, 0.0);
                }
            }
        }
    }
}
