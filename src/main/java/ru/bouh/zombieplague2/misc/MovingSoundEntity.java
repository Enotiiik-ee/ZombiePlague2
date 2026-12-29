package ru.bouh.zombieplague2.misc;

import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

/**
 * 1.7.10 ru.BouH_.misc.MovingSoundEntity: a sound following an entity each tick, linear
 * attenuation, stopped once the entity is removed.
 */
@OnlyIn(Dist.CLIENT)
public class MovingSoundEntity extends AbstractTickableSoundInstance {
    private final Entity entity;

    public MovingSoundEntity(Entity entity, SoundEvent sound, float pitch, float volume) {
        this(entity, sound, pitch, volume, SoundSource.PLAYERS);
    }

    public MovingSoundEntity(Entity entity, SoundEvent sound, float pitch, float volume, SoundSource source) {
        super(sound, source, RandomSource.create());
        this.entity = entity;
        this.x = entity.getX();
        this.y = entity.getY();
        this.z = entity.getZ();
        this.pitch = pitch;
        this.volume = volume;
        this.looping = false;
    }

    @Override
    public SoundInstance.Attenuation getAttenuation() {
        return SoundInstance.Attenuation.LINEAR;
    }

    @Override
    public void tick() {
        if (this.entity.isRemoved()) {
            this.stop();
        } else {
            this.x = this.entity.getX();
            this.y = this.entity.getY();
            this.z = this.entity.getZ();
        }
    }
}
