package ru.bouh.zombieplague2.audio.data;

/** 1.7.10 ru.BouH_.audio.data.SoundSource. */
public class SoundSource {
    private final boolean isRelative;
    private final boolean isLoop;

    public SoundSource(boolean isRelative, boolean isLoop) {
        this.isRelative = isRelative;
        this.isLoop = isLoop;
    }

    public boolean isRelative() {
        return this.isRelative;
    }

    public boolean isLoop() {
        return this.isLoop;
    }
}
