package ru.bouh.zombieplague2.client;

import com.mojang.blaze3d.platform.NativeImage;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.util.ObfuscationReflectionHelper;
import ru.bouh.zombieplague2.ZombiePlague2Mod;
import ru.bouh.zombieplague2.audio.AmbientSounds;
import ru.bouh.zombieplague2.config.ZpConfig;
import ru.bouh.zombieplague2.gameplay.ZpWorldManager;
import ru.bouh.zombieplague2.items.gun.base.AGunBase;
import ru.bouh.zombieplague2.items.gun.modules.ItemNVScope;
import ru.bouh.zombieplague2.items.gun.modules.ItemScope;
import ru.bouh.zombieplague2.items.gun.modules.base.EnumModule;
import ru.bouh.zombieplague2.items.gun.modules.base.ModuleInfo;
import ru.bouh.zombieplague2.registry.ZpEffects;
import ru.bouh.zombieplague2.registry.ZpItems;
import ru.bouh.zombieplague2.weather.base.WeatherHandler;

/**
 * 1.7.10 FXHook.updateLightmap (returnCondition ALWAYS) and the nightBrightConstant part of
 * ClientHandler.onTick. Instead of the GUI overlay used before, the whole 16x16 lightmap is
 * rebuilt each frame with the 1.7.10 formula: the wilderness night is really dark (only torches
 * and other light sources stay visible), while the night vision pill, better vision, adrenaline,
 * PNV helmet and NV scope switch the map to the 1.7.10 vision colours (the same 0.02/0.18/0.012
 * nightBrightConstant lift as in the original).
 * Port notes:
 * - 1.20.1 has no lightmap event, so the pixels of the LightTexture DynamicTexture are rewritten
 *   right after the vanilla texture update, at RenderLevelStageEvent.AFTER_SKY (before terrain).
 * - the 1.7.10 provider lightBrightnessTable equals LightTexture.getBrightness(dimension, i).
 * - worldclient.lastLightningBolt > 0 maps to ClientLevel.getSkyFlashTime() > 0.
 * - worldclient.getSunBrightness(partial) is rebuilt from getTimeOfDay/getRainLevel/getThunderLevel
 *   (1.20.1 getSkyDarken adds the 0.8/0.2 curve and is not the 1.7.10 formula).
 * - the 1.7.10 creative branch (!hideGui && isCreative ? gamma*3.0F : -0.55F) is disabled on
 *   purpose: in creative the night uses the same -0.55F lift as survival, so no night vision is
 *   applied at night in creative.
 * - RenderUtils.isBright() (canBeBrightSetting from PacketBrightnessInfo && clientHigherBrightness):
 *   the packet is not ported, only the client config value is used.
 * - WorldTypeHardCoreZp is not ported, only ZpWorldManager.is7Night is checked for the 7th-night
 *   multiplier.
 */
@Mod.EventBusSubscriber(modid = ZombiePlague2Mod.MODID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class ZpNightDarkness {
    /** 1.7.10 ClientHandler.nightBrightConstant. */
    private static float nightBrightConstant;

    private ZpNightDarkness() {
    }

    /** 1.7.10 ClientHandler.onTick (START): nightBrightConstant smoothing and rain damping. */
    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.START) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        ClientLevel level = mc.level;
        LocalPlayer player = mc.player;
        if (level == null || player == null || mc.isPaused()) {
            return;
        }
        float f2 = 0.0F;
        if (!AmbientSounds.isClientDayTime(level) && AmbientSounds.instance.canPlayerHearAmbientBypassGlass) {
            int curr = (int) (level.getDayTime() % 24000L);
            int i1 = ZpWorldManager.getMidNightTime(level);
            f2 = Mth.clamp(1.0F - Math.abs(curr - i1) / 4500.0F, 0.0F, 1.0F);
        }
        float funN = (float) Math.pow(f2, 2.0);
        funN = Math.min(funN, 0.7F);
        if (nightBrightConstant >= f2) {
            nightBrightConstant = Math.max(nightBrightConstant - 0.025F, funN);
        } else {
            nightBrightConstant = Math.min(nightBrightConstant + 0.025F, funN);
        }
        nightBrightConstant *= 1.0F - WeatherHandler.instance.getWeatherRain().currentRainStrength;
    }

    public static float getNightBrightConstant() {
        return nightBrightConstant;
    }

    @SubscribeEvent
    public static void onRenderLevelStage(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_SKY) {
            return;
        }
        updateLightmap(event.getPartialTick());
    }

    /** 1.7.10 FXHook.updateLightmap, rebuilt pixel by pixel. */
    private static void updateLightmap(float partial) {
        Minecraft mc = Minecraft.getInstance();
        ClientLevel level = mc.level;
        LocalPlayer player = mc.player;
        if (level == null || player == null) {
            return;
        }
        LightTexture lightTexture = mc.gameRenderer.lightTexture();
        DynamicTexture dynamicTexture = ObfuscationReflectionHelper.getPrivateValue(
                LightTexture.class, lightTexture, "f_109870_");
        NativeImage pixels = ObfuscationReflectionHelper.getPrivateValue(
                LightTexture.class, lightTexture, "f_109871_");
        Float torchFlickerX = ObfuscationReflectionHelper.getPrivateValue(
                LightTexture.class, lightTexture, "f_109874_");
        if (dynamicTexture == null || pixels == null || torchFlickerX == null) {
            return;
        }
        float sunBrightness = getSunBrightness(level, partial);
        boolean flash = level.getSkyFlashTime() > 0;
        boolean nvg = isClientInNVG(player) || isClientInNightVisionScope(player);
        boolean sevenNight = ZpWorldManager.is7Night(level);
        // 1.7.10 RenderUtils.isBright(): canBeBrightSetting (server packet not ported) && client config.
        float fB = ZpConfig.clientHigherBrightness ? 1.0F : 0.0F;
        MobEffectInstance nightVision = player.getEffect(MobEffects.NIGHT_VISION);
        MobEffectInstance betterVision = player.getEffect(ZpEffects.BETTER_VISION.get());
        MobEffectInstance adrenaline = player.getEffect(ZpEffects.ADRENALINE.get());
        MobEffectInstance zpm = player.getEffect(ZpEffects.ZOMBIE_PLAGUE.get());
        float nvgBrightness = getNVGBrightness(player, partial);
        float plagueMultiplier = zpm != null ? getPlagueMultiplier(zpm) : 0.0F;

        for (int i = 0; i < 256; i++) {
            float f1 = sunBrightness * 0.95F + 0.05F;
            float f2 = LightTexture.getBrightness(level.dimensionType(), i / 16) * f1;
            float f3 = LightTexture.getBrightness(level.dimensionType(), i % 16) * (torchFlickerX * 0.1F + 1.5F);
            if (flash) {
                f2 = LightTexture.getBrightness(level.dimensionType(), i / 16);
            }
            float f4 = f2 * (sunBrightness * 0.65F + 0.35F);
            float f5 = f2 * (sunBrightness * 0.65F + 0.35F);
            float f6 = f3 * ((f3 * 0.6F + 0.4F) * 0.6F + 0.4F);
            float f7 = f3 * (f3 * f3 * 0.6F + 0.4F);
            float f8 = f4 + f3;
            float f9 = f5 + f6;
            float f10 = f2 + f7;
            f8 = f8 * 0.96F + 0.03F;
            f9 = f9 * 0.96F + 0.03F;
            f10 = f10 * 0.96F + 0.03F;
            if (level.dimension() == Level.NETHER) {
                f8 = 0.22F + f3 * 0.75F;
                f9 = 0.28F + f6 * 0.75F;
                f10 = 0.25F + f7 * 0.75F;
            }
            boolean flag = false;
            if (!nvg) {
                if (nightVision != null) {
                    float f11 = getNightVisionBrightness(nightVision, partial) + fB;
                    float f12 = 1.0F / f8;
                    if (f12 > 1.0F / f9) {
                        f12 = 1.0F / f9;
                    }
                    if (f12 > 1.0F / f10) {
                        f12 = 1.0F / f10;
                    }
                    f8 = f8 * (1.0F - f11) + f8 * f12 * f11;
                    f9 = f9 * (1.0F - f11) + f9 * f12 * f11;
                    f10 = f10 * (1.0F - f11) + f10 * f12 * f11;
                } else if (betterVision != null) {
                    float f11 = getBetterVisionBrightness(betterVision, partial) + fB;
                    float f12 = 1.0F / f8;
                    if (f12 > 1.0F / f9) {
                        f12 = 1.0F / f9;
                    }
                    if (f12 > 1.0F / f10) {
                        f12 = 1.0F / f10;
                    }
                    f8 = f8 * (1.0F - f11) + f8 * f12 * f11;
                    f9 = f9 * (1.0F - f11) + f9 * f12 * f11;
                    f10 = f10 * (1.0F - f11) + f10 * f12 * f11;
                } else if (adrenaline != null) {
                    float f11 = getAdrenalineVisionBrightness(adrenaline, partial) + fB;
                    float f12 = 1.0F / f8;
                    if (f12 > 1.0F / f9) {
                        f12 = 1.0F / f9;
                    }
                    if (f12 > 1.0F / f10) {
                        f12 = 1.0F / f10;
                    }
                    f8 = f8 * (1.0F - f11) + f8 * f12 * f11;
                    // 1.7.10 FXHook.updateLightmap: the adrenaline branch uses 0.9F - f11 for green.
                    f9 = f9 * (0.9F - f11) + f9 * f12 * f11;
                    f10 = f10 * (1.0F - f11) + f10 * f12 * f11;
                }
                if (sevenNight) {
                    float seven = get7NightBrightness(player);
                    f9 *= seven;
                    f10 *= seven;
                }
            } else {
                flag = true;
                f8 = 0.0F;
                f9 = nvgBrightness;
                f10 = nvgBrightness * 0.6F;
            }
            if (!flag && zpm != null) {
                f9 *= plagueMultiplier;
                f10 *= plagueMultiplier;
            }
            if (f8 > 1.0F) {
                f8 = 1.0F;
            }
            if (f9 > 1.0F) {
                f9 = 1.0F;
            }
            if (f10 > 1.0F) {
                f10 = 1.0F;
            }
            // 1.7.10: !hideGui && isCreative ? gammaSetting * 3.0F : -0.55F; the creative boost
            // would give creative players night-vision-like brightness at night, so it is off.
            float f11xxxx = -0.55F;
            f8 += nightBrightConstant * 0.02F;
            f10 += nightBrightConstant * 0.18F;
            f11xxxx += nightBrightConstant * 0.012F;
            f11xxxx += fB;
            float f12xxxx = 1.0F - f8;
            float f13 = 1.0F - f9;
            float f14 = 1.0F - f10;
            f12xxxx = 1.0F - f12xxxx * f12xxxx * f12xxxx * f12xxxx;
            f13 = 1.0F - f13 * f13 * f13 * f13;
            f14 = 1.0F - f14 * f14 * f14 * f14;
            f8 = f8 * (1.0F - f11xxxx) + f12xxxx * f11xxxx;
            f9 = f9 * (1.0F - f11xxxx) + f13 * f11xxxx;
            f10 = f10 * (1.0F - f11xxxx) + f14 * f11xxxx;
            f8 = f8 * 0.96F + 0.03F;
            f9 = f9 * 0.96F + 0.03F;
            f10 = f10 * 0.96F + 0.03F;
            if (f8 > 1.0F) {
                f8 = 1.0F;
            }
            if (f9 > 1.0F) {
                f9 = 1.0F;
            }
            if (f10 > 1.0F) {
                f10 = 1.0F;
            }
            if (f8 < 0.0F) {
                f8 = 0.0F;
            }
            if (f9 < 0.0F) {
                f9 = 0.0F;
            }
            if (f10 < 0.0F) {
                f10 = 0.0F;
            }
            int j = (int) (f8 * 255.0F);
            int k = (int) (f9 * 255.0F);
            int l = (int) (f10 * 255.0F);
            pixels.setPixelRGBA(i % 16, i / 16, 0xFF000000 | j << 16 | k << 8 | l);
        }
        dynamicTexture.upload();
    }

    /** 1.7.10 World.getSunBrightness. */
    private static float getSunBrightness(ClientLevel level, float partial) {
        float f = level.getTimeOfDay(partial);
        float f1 = 1.0F - (Mth.cos(f * (float) Math.PI * 2.0F) * 2.0F + 0.2F);
        f1 = Mth.clamp(f1, 0.0F, 1.0F);
        f1 = 1.0F - f1;
        float rain = level.getRainLevel(partial);
        float thunder = level.getThunderLevel(partial);
        f1 *= 1.0F - rain * 5.0F / 16.0F;
        f1 *= 1.0F - thunder * 5.0F / 16.0F;
        return f1 * (1.0F - thunder * 0.5F);
    }

    /** 1.7.10 ClientUtils.isClientInNVG: first person and the PNV helmet on the head. */
    private static boolean isClientInNVG(LocalPlayer player) {
        Minecraft mc = Minecraft.getInstance();
        return mc.options.getCameraType().isFirstPerson()
                && player.getItemBySlot(EquipmentSlot.HEAD).is(ZpItems.PNV.get());
    }

    /** 1.7.10 ClientUtils.isClientInNightVisionScope: looking through a NV scope module. */
    private static boolean isClientInNightVisionScope(LocalPlayer player) {
        ItemStack stack = player.getMainHandItem();
        if (stack.getItem() instanceof AGunBase gun
                && ZpGunRenderState.getTicksAfterScoping() == 3
                && gun.isPlayerInOpticScope(stack)) {
            ModuleInfo modScope = gun.getCurrentModule(stack, EnumModule.SCOPE);
            return modScope != null && modScope.getMod() instanceof ItemNVScope
                    && modScope.getMod() instanceof ItemScope scope && scope.getFov() > 0.0F;
        }
        return false;
    }

    /** 1.7.10 FXHook.getNightVisionBrightness. */
    private static float getNightVisionBrightness(MobEffectInstance effect, float partial) {
        int i = effect.getDuration();
        return i > 200 ? 1.0F : 0.7F + Mth.sin((i - partial) * (float) Math.PI * 0.2F) * 0.3F;
    }

    /** 1.7.10 FXHook.getBetterVisionBrightness. */
    private static float getBetterVisionBrightness(MobEffectInstance effect, float partial) {
        int i = effect.getDuration();
        return i > 200 ? 0.375F : 0.2F + Mth.sin((i - partial) * (float) Math.PI * 0.2F) * 0.3F;
    }

    /** 1.7.10 FXHook.getAdrenalineVisionBrightness. */
    private static float getAdrenalineVisionBrightness(MobEffectInstance effect, float partial) {
        int i = effect.getDuration();
        return i > 200 ? 0.1F : 0.02F + Mth.sin((i - partial) * (float) Math.PI * 0.2F) * 0.4F;
    }

    /** 1.7.10 FXHook.getNVGBrightness. */
    private static float getNVGBrightness(Player player, float partial) {
        int i = player.tickCount;
        return 1.0F + Mth.sin((i - partial) * (float) Math.PI * 0.15F) * 0.1F;
    }

    /** 1.7.10 FXHook.getPlagueMultiplier (the zpm / zombie plague effect). */
    private static float getPlagueMultiplier(MobEffectInstance effect) {
        int i = effect.getDuration();
        return i < 12000 ? i / 12000.0F : 1.0F;
    }

    /** 1.7.10 FXHook.get7NightBrightness. */
    private static float get7NightBrightness(Player player) {
        int i = (int) (player.level().getDayTime() % 24000L) - 9000;
        if (i < 0) {
            i = 0;
        }
        return (float) Math.pow(i / 7500.0F - 1.0F, 2.0);
    }
}
