package ru.bouh.zombieplague2.audio;

import ru.bouh.zombieplague2.audio.data.SoundSource;

/** 1.7.10 ru.BouH_.audio.SoundType. */
public enum SoundType {
    AMBIENT(new SoundSource(false, true)),
    BACKGROUND_MUSIC(new SoundSource(false, true)),
    BACKGROUND_EVENT(new SoundSource(false, false)),
    RELATIVE(new SoundSource(true, false)),
    RELATIVE_LOOP(new SoundSource(true, true)),
    EVENT(new SoundSource(false, false));

    private final SoundSource soundSource;

    SoundType(SoundSource soundSource) {
        this.soundSource = soundSource;
    }

    public SoundSource getSoundSource() {
        return this.soundSource;
    }
}
