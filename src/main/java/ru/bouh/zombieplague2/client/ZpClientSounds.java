package ru.bouh.zombieplague2.client;

import net.minecraft.client.Minecraft;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import ru.bouh.zombieplague2.registry.ZpSounds;

/** Client-side sound playback helpers (SoundUtils delegates here via DistExecutor). */
@OnlyIn(Dist.CLIENT)
public final class ZpClientSounds {
    private ZpClientSounds() {
    }

    public static void playClientSound(Player player, SoundEvent sound, float volume, float pitch) {
        if (player.level().isClientSide) {
            player.level().playLocalSound(player.getX(), player.getY(), player.getZ(), sound,
                    SoundSource.PLAYERS, volume, pitch, false);
        }
    }

    /** 1.7.10 playClientMovingSound: moving sound following the entity (misc.MovingSoundEntity). */
    public static void playClientMovingSound(Entity entity, SoundEvent sound, float pitch, float volume) {
        if (entity.level().isClientSide) {
            Minecraft.getInstance().getSoundManager().play(
                    new ru.bouh.zombieplague2.misc.MovingSoundEntity(entity, sound, pitch, volume));
        }
    }

    /** 1.7.10 playClientMovingRepeatingSound: looping moving sound (misc.MovingSoundRepeatingEntity). */
    public static void playClientMovingRepeatingSound(Entity entity, SoundEvent sound, float pitch, float volume) {
        if (entity.level().isClientSide) {
            Minecraft.getInstance().getSoundManager().play(
                    new ru.bouh.zombieplague2.misc.MovingSoundRepeatingEntity(entity, sound, pitch, volume));
        }
    }

    /** 1.7.10 positional client sound (SoundUtils.playClientSound(x, y, z, ...)). */
    public static void playClientSoundAt(double x, double y, double z, SoundEvent sound, float volume, float pitch) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level != null) {
            mc.level.playLocalSound(x, y, z, sound, SoundSource.PLAYERS, volume, pitch, false);
        }
    }

    /** 1.7.10 SoundUtils.playMonoSound(name): master-channel UI sound (select). */
    public static void playMonoSound(SoundEvent sound) {
        Minecraft.getInstance().getSoundManager().play(
                net.minecraft.client.resources.sounds.SimpleSoundInstance.forUI(sound, 1.0F));
    }

    /** 1.7.10 playShootSound: a non-local shooter further than sqrt(f1 * 16) is heard as far_s. */
    public static void playFarShoot(Player shooter, float f1, float pitch) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || shooter.isLocalPlayer()) {
            return;
        }
        if (mc.player.distanceToSqr(shooter) >= f1 * 16.0F) {
            SoundEvent far = ZpSounds.getByName("zombieplague2:far_s");
            if (far != null) {
                playClientSound(shooter, far, Math.min(f1 * 2.0F, 16.0F), pitch);
            }
        }
    }
}
