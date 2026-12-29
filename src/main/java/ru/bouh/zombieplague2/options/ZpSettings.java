package ru.bouh.zombieplague2.options;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.PrintWriter;
import net.minecraft.client.Minecraft;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import ru.bouh.zombieplague2.ZombiePlague2Mod;
import ru.bouh.zombieplague2.network.PickUpMsg;
import ru.bouh.zombieplague2.network.ZpNetwork;

/**
 * 1.7.10 ru.BouH_.options.SettingsZp (optionsZpm.txt): client option flags and sliders with the
 * 1.7.10 defaults. The port uses static fields read by the gameplay code (autoReload,
 * notificationChat, notificationHud, pickUp_F...); load/save keeps the same "name:value" format
 * in the game directory. The 1.7.10 settings GUI screen is not ported; PacketClientSettings
 * (pickUp_F sync to the server) is deferred with the pick-up subsystem.
 */
@Mod.EventBusSubscriber(modid = ZombiePlague2Mod.MODID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD)
public final class ZpSettings {
    public static boolean fancyGrass = true;
    public static boolean fancyLeaf = true;
    public static boolean pickUp_F = true;
    public static boolean showPing = true;
    public static boolean fastFly = true;
    public static boolean fancyDrop = true;
    public static boolean autoReload = true;
    public static boolean scaleCross = false;
    public static boolean strafes = true;
    public static boolean redScreen = true;
    public static boolean progressBar = true;
    public static boolean dot = false;
    public static boolean crossEffect = true;
    public static float length = 3.0F;
    public static float distance = 0.0F;
    public static float dynamicStr = 1.0F;
    public static float crossRed = 1.0F;
    public static float crossGreen = 1.0F;
    public static float crossBlue = 1.0F;
    public static boolean selector = true;
    public static boolean lowParticles = false;
    public static float entDistance = 256.0F;
    public static float itemDistance = 256.0F;
    public static float chestDistance = 256.0F;
    public static boolean notificationHud = true;
    public static boolean notificationChat = true;
    public static boolean musicVolume = true;
    public static boolean ambientVolume = true;

    private ZpSettings() {
    }

    @SubscribeEvent
    public static void onClientSetup(FMLClientSetupEvent event) {
        load(net.minecraft.client.Minecraft.getInstance().gameDirectory);
    }

    public static void load(File gameDir) {
        File file = new File(gameDir, "optionsZpm.txt");
        if (!file.exists()) {
            save(gameDir);
            return;
        }
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(":");
                if (parts.length < 2) {
                    continue;
                }
                String key = parts[0];
                String value = parts[1];
                switch (key) {
                    case "fancyGrass" -> fancyGrass = Boolean.parseBoolean(value);
                    case "fancyLeaf" -> fancyLeaf = Boolean.parseBoolean(value);
                    case "pickUp_F" -> pickUp_F = Boolean.parseBoolean(value);
                    case "showPing" -> showPing = Boolean.parseBoolean(value);
                    case "fastFly" -> fastFly = Boolean.parseBoolean(value);
                    case "fancyDrop" -> fancyDrop = Boolean.parseBoolean(value);
                    case "autoReload" -> autoReload = Boolean.parseBoolean(value);
                    case "scaleCross" -> scaleCross = Boolean.parseBoolean(value);
                    case "strafes" -> strafes = Boolean.parseBoolean(value);
                    case "redScreen" -> redScreen = Boolean.parseBoolean(value);
                    case "progressBar" -> progressBar = Boolean.parseBoolean(value);
                    case "dot" -> dot = Boolean.parseBoolean(value);
                    case "crossEffect" -> crossEffect = Boolean.parseBoolean(value);
                    case "length" -> length = Float.parseFloat(value);
                    case "distance" -> distance = Float.parseFloat(value);
                    case "dynamicStr" -> dynamicStr = Float.parseFloat(value);
                    case "crossRed" -> crossRed = Float.parseFloat(value);
                    case "crossGreen" -> crossGreen = Float.parseFloat(value);
                    case "crossBlue" -> crossBlue = Float.parseFloat(value);
                    case "selector" -> selector = Boolean.parseBoolean(value);
                    case "lowParticles" -> lowParticles = Boolean.parseBoolean(value);
                    case "entDistance" -> entDistance = Float.parseFloat(value);
                    case "itemDistance" -> itemDistance = Float.parseFloat(value);
                    case "chestDistance" -> chestDistance = Float.parseFloat(value);
                    case "notificationHud" -> notificationHud = Boolean.parseBoolean(value);
                    case "notificationChat" -> notificationChat = Boolean.parseBoolean(value);
                    case "musicVolume" -> musicVolume = Boolean.parseBoolean(value);
                    case "ambientVolume" -> ambientVolume = Boolean.parseBoolean(value);
                    default -> {
                    }
                }
            }
        } catch (Exception ignored) {
        }
    }

    public static void save(File gameDir) {
        File file = new File(gameDir, "optionsZpm.txt");
        try (PrintWriter writer = new PrintWriter(new FileWriter(file))) {
            writer.println("fancyGrass:" + fancyGrass);
            writer.println("fancyLeaf:" + fancyLeaf);
            writer.println("pickUp_F:" + pickUp_F);
            writer.println("showPing:" + showPing);
            writer.println("fastFly:" + fastFly);
            writer.println("fancyDrop:" + fancyDrop);
            writer.println("autoReload:" + autoReload);
            writer.println("scaleCross:" + scaleCross);
            writer.println("strafes:" + strafes);
            writer.println("redScreen:" + redScreen);
            writer.println("progressBar:" + progressBar);
            writer.println("dot:" + dot);
            writer.println("crossEffect:" + crossEffect);
            writer.println("length:" + length);
            writer.println("distance:" + distance);
            writer.println("dynamicStr:" + dynamicStr);
            writer.println("crossRed:" + crossRed);
            writer.println("crossGreen:" + crossGreen);
            writer.println("crossBlue:" + crossBlue);
            writer.println("selector:" + selector);
            writer.println("lowParticles:" + lowParticles);
            writer.println("entDistance:" + entDistance);
            writer.println("itemDistance:" + itemDistance);
            writer.println("chestDistance:" + chestDistance);
            writer.println("notificationHud:" + notificationHud);
            writer.println("notificationChat:" + notificationChat);
            writer.println("musicVolume:" + musicVolume);
            writer.println("ambientVolume:" + ambientVolume);
        } catch (Exception ignored) {
        }
        // 1.7.10 SettingsZp.saveOptions: after saving, sync the client settings to the server.
        sendSettingsToServer();
    }

    /** 1.7.10 SettingsZp.sendSettingsToServer: PacketClientSettings(pickUp_F). */
    public static void sendSettingsToServer() {
        if (Minecraft.getInstance().player != null) {
            ZpNetwork.CHANNEL.sendToServer(new PickUpMsg.ClientSettings(pickUp_F));
        }
    }
}
