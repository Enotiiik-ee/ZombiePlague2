package ru.bouh.zombieplague2.misc;

import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

/** 1.7.10 ru.BouH_.misc.MovingSoundRepeatingEntity (doesSoundRepeat = true). */
@OnlyIn(Dist.CLIENT)
public class MovingSoundRepeatingEntity extends MovingSoundEntity {
    public MovingSoundRepeatingEntity(Entity entity, SoundEvent sound, float pitch, float volume) {
        super(entity, sound, pitch, volume);
        this.looping = true;
    }

    public MovingSoundRepeatingEntity(Entity entity, SoundEvent sound, float pitch, float volume, SoundSource source) {
        super(entity, sound, pitch, volume, source);
        this.looping = true;
    }
}
