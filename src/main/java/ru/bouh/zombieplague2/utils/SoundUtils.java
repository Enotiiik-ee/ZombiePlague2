package ru.bouh.zombieplague2.utils;

import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import ru.bouh.zombieplague2.client.ZpClientSounds;
import ru.bouh.zombieplague2.registry.ZpSounds;

/**
 * 1.7.10 ru.BouH_.utils.SoundUtils. Sound ids are written as "zombieplague2:name" (or "name") and
 * resolved against the sounds registered in ZpSounds (every ogg of the reference sounds folder).
 */
public final class SoundUtils {
    private SoundUtils() {
    }

    /** 1.7.10 playClientSound(player, id, volume, pitch): local client playback at the entity. */
    public static void playClientSound(Player player, String resourceLocation, float volume, float pitch) {
        SoundEvent sound = ZpSounds.getByName(resourceLocation);
        if (sound == null) {
            return;
        }
        DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> ZpClientSounds.playClientSound(player, sound, volume, pitch));
    }

    /** 1.7.10 playSound: server broadcasts to nearby players; the local client player plays directly. */
    public static void playSound(Player player, String resourceLocation, float volume, float pitch) {
        SoundEvent sound = ZpSounds.getByName(resourceLocation);
        if (sound == null) {
            return;
        }
        if (!player.level().isClientSide) {
            player.level().playSound(null, player.getX(), player.getY(), player.getZ(), sound, SoundSource.PLAYERS, volume, pitch);
        } else if (player.isLocalPlayer()) {
            DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> ZpClientSounds.playClientSound(player, sound, volume, pitch));
        }
    }

    /** 1.7.10 playShootSound far branch: other players hear far_s when the local player is far enough. */
    public static void playFarShoot(Player shooter, float f1, float pitch) {
        DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> ZpClientSounds.playFarShoot(shooter, f1, pitch));
    }

    /** 1.7.10 playClientMovingSound(entity, id, pitch, volume): a client sound following the entity. */
    public static void playClientMovingSound(Entity entity, String resourceLocation, float pitch, float volume) {
        SoundEvent sound = ZpSounds.getByName(resourceLocation);
        if (sound == null) {
            return;
        }
        DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> ZpClientSounds.playClientMovingSound(entity, sound, pitch, volume));
    }

    /** 1.7.10 playClientMovingSound with a vanilla SoundEvent (e.g. SoundEvents.FIZZ). */
    public static void playClientMovingSoundVanilla(Entity entity, SoundEvent sound, float pitch, float volume) {
        DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> ZpClientSounds.playClientMovingSound(entity, sound, pitch, volume));
    }

    /** 1.7.10 SoundUtils.playMonoSound(id): master-channel UI sound (client). */
    public static void playMonoSound(String resourceLocation) {
        SoundEvent sound = ZpSounds.getByName(resourceLocation);
        if (sound == null) {
            return;
        }
        DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> ZpClientSounds.playMonoSound(sound));
    }

    /** 1.7.10 SoundUtils.playClientSound(x, y, z, id, volume, pitch): positional local client sound. */
    public static void playClientSoundAt(double x, double y, double z, String resourceLocation, float volume, float pitch) {
        SoundEvent sound = ZpSounds.getByName(resourceLocation);
        if (sound == null) {
            return;
        }
        DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> ZpClientSounds.playClientSoundAt(x, y, z, sound, volume, pitch));
    }
}
