package ru.bouh.zombieplague2.audio;

import java.io.InputStream;
import java.net.URL;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.util.HashSet;
import java.util.Set;
import org.lwjgl.BufferUtils;
import org.lwjgl.openal.AL10;
import org.lwjgl.openal.ALC10;
import ru.bouh.zombieplague2.ZombiePlague2Mod;
import ru.bouh.zombieplague2.audio.data.SoundSource;
import ru.bouh.zombieplague2.audio.data.SoundSourceData;

/**
 * 1.7.10 ru.BouH_.audio.ALSoundZp ported to LWJGL3 OpenAL: each instance owns one AL buffer
 * decoded from /assets/zombieplague2/sounds/wav/&lt;name&gt;.wav and one AL source, with the
 * same gain/pitch/position handling and smooth start/stop (0.01 gain per update tick).
 */
public class ALSoundZp {
    public static final Set<ALSoundZp> soundSetZp = new HashSet<>();
    private static final String WAV_DIR = "/assets/zombieplague2/sounds/wav/";
    private final int bufferId;
    private final int sourceId;
    private final boolean valid;
    private final SoundSource soundSource;
    private SoundType soundType;
    private SoundSourceData soundSourceData;
    private boolean smoothPause;
    private boolean smoothStart;

    public ALSoundZp(String soundName, SoundType soundType) {
        this(soundName, soundType.getSoundSource(), 1.0F, 1.0F);
        this.soundType = soundType;
    }

    public ALSoundZp(String soundName, SoundType soundType, float pitch, float gain) {
        this(soundName, soundType.getSoundSource(), pitch, gain);
        this.soundType = soundType;
    }

    protected ALSoundZp(String soundName, SoundSource soundSource, float pitch, float gain) {
        this.soundSource = soundSource;
        this.soundSourceData = new SoundSourceData();
        this.valid = ALC10.alcGetCurrentContext() != 0L;
        if (!this.valid) {
            ZombiePlague2Mod.LOGGER.warn("[zp] OpenAL context is not created; sound {} is silent", soundName);
            this.bufferId = 0;
            this.sourceId = 0;
            soundSetZp.add(this);
            return;
        }
        this.bufferId = AL10.alGenBuffers();
        URL url = ALSoundZp.class.getResource(WAV_DIR + soundName + ".wav");
        if (url == null) {
            ZombiePlague2Mod.LOGGER.warn("[zp] missing wav resource: {}", soundName);
        }
        this.readWave(url, soundSource.isRelative());
        this.sourceId = AL10.alGenSources();
        AL10.alSourcei(this.sourceId, AL10.AL_LOOPING, 0);
        this.buildSources();
        this.setPitch(pitch);
        this.setGain(gain);
        soundSetZp.add(this);
    }

    private void buildSources() {
        // Literal port of the 1.7.10 constants: the AL_SOURCE_RELATIVE flag is written inverted
        // there (ambient loops behave as listener-relative, RELATIVE/RELATIVE_LOOP as positioned).
        AL10.alSourcei(this.sourceId, AL10.AL_SOURCE_RELATIVE, this.soundSource.isRelative() ? 0 : 1);
        AL10.alSourcei(this.sourceId, AL10.AL_LOOPING, this.soundSource.isLoop() ? 1 : 0);
        AL10.alSourcei(this.sourceId, AL10.AL_BUFFER, this.bufferId);
        // 53253 (0xD005) is AL_EXPONENT_DISTANCE, the constant LWJGL3 AL10 does not expose.
        AL10.alDistanceModel(53253);
        AL10.alSource3f(this.sourceId, AL10.AL_POSITION, 0.0F, 0.0F, 0.0F);
        AL10.alSource3f(this.sourceId, AL10.AL_VELOCITY, 0.0F, 0.0F, 0.0F);
        checkError("buildSources");
    }

    private void checkError(String where) {
        int err = AL10.alGetError();
        if (err != AL10.AL_NO_ERROR) {
            ZombiePlague2Mod.LOGGER.warn("[zp] OpenAL error {} in {}", err, where);
        }
    }

    private void readWave(URL url, boolean relative) {
        if (url == null) {
            return;
        }
        try (InputStream in = url.openStream()) {
            byte[] all = in.readAllBytes();
            int pos = 12;
            int channels = 1;
            int bits = 16;
            int sampleRate = 44100;
            int dataOff = -1;
            int dataLen = 0;
            while (pos + 8 <= all.length) {
                String id = new String(all, pos, 4, StandardCharsets.US_ASCII);
                int size = readIntLE(all, pos + 4);
                if ("fmt ".equals(id)) {
                    channels = readShortLE(all, pos + 10);
                    sampleRate = readIntLE(all, pos + 12);
                    bits = readShortLE(all, pos + 22);
                } else if ("data".equals(id)) {
                    dataOff = pos + 8;
                    dataLen = Math.min(size, all.length - dataOff);
                    break;
                }
                pos += 8 + size + (size & 1);
            }
            if (dataOff < 0 || dataLen <= 0) {
                ZombiePlague2Mod.LOGGER.warn("[zp] invalid wav: {}", url);
                return;
            }
            int format;
            if (relative) {
                // 1.7.10 readWave(url, relative=true) always used 4353 (AL_FORMAT_MONO16);
                // setPitch multiplies relative pitch by 2, which restores stereo 16-bit speed.
                format = AL10.AL_FORMAT_MONO16;
            } else if (bits == 8) {
                format = channels == 1 ? AL10.AL_FORMAT_MONO8 : AL10.AL_FORMAT_STEREO8;
            } else {
                format = channels == 1 ? AL10.AL_FORMAT_MONO16 : AL10.AL_FORMAT_STEREO16;
            }
            ByteBuffer data = BufferUtils.createByteBuffer(dataLen);
            data.put(all, dataOff, dataLen);
            data.flip();
            if (!relative && bits == 8) {
                // WAV 8-bit PCM is unsigned, OpenAL 8-bit buffers are signed.
                for (int i = 0; i < dataLen; i++) {
                    data.put(i, (byte) (data.get(i) ^ 0x80));
                }
            }
            AL10.alBufferData(this.bufferId, format, data, sampleRate);
            checkError("alBufferData " + url);
        } catch (Exception e) {
            ZombiePlague2Mod.LOGGER.warn("[zp] failed to read wav {}", url, e);
        }
    }

    private static int readIntLE(byte[] b, int off) {
        return (b[off] & 0xFF) | ((b[off + 1] & 0xFF) << 8) | ((b[off + 2] & 0xFF) << 16) | ((b[off + 3] & 0xFF) << 24);
    }

    private static int readShortLE(byte[] b, int off) {
        return (b[off] & 0xFF) | ((b[off + 1] & 0xFF) << 8);
    }

    public void updateSource() {
        if (!this.valid) {
            return;
        }
        if (this.smoothPause) {
            if (this.getGain() > 0.0F) {
                this.setGain(this.getGain() - 0.01F);
            } else {
                this.stopSound();
                this.smoothPause = false;
            }
        } else if (this.smoothStart) {
            if (this.getGain() < 1.0F) {
                this.setGain(this.getGain() + 0.01F);
            } else {
                this.smoothStart = false;
            }
        }
        AL10.alSourcef(this.sourceId, AL10.AL_REFERENCE_DISTANCE, 0.8F);
        AL10.alSource3f(this.sourceId, AL10.AL_POSITION,
                this.getSoundSourceData().getX(), this.getSoundSourceData().getY(), this.getSoundSourceData().getZ());
        AL10.alSource3f(this.sourceId, AL10.AL_VELOCITY,
                this.getSoundSourceData().getVx(), this.getSoundSourceData().getVy(), this.getSoundSourceData().getVz());
    }

    public float getGain() {
        return this.valid ? AL10.alGetSourcef(this.sourceId, AL10.AL_GAIN) : 0.0F;
    }

    public void setGain(float gain) {
        if (this.valid) {
            AL10.alSourcef(this.sourceId, AL10.AL_GAIN, net.minecraft.util.Mth.clamp(gain, 0.0F, 1.0F));
        }
    }

    public float getPitch() {
        return this.valid ? AL10.alGetSourcef(this.sourceId, AL10.AL_PITCH) : 1.0F;
    }

    public void setPitch(float pitch) {
        if (this.valid) {
            AL10.alSourcef(this.sourceId, AL10.AL_PITCH,
                    pitch < 0.0F ? 0.0F : (this.getSoundSource().isRelative() ? pitch * 2.0F : pitch));
        }
    }

    public SoundType getSoundType() {
        return this.soundType;
    }

    public SoundSource getSoundSource() {
        return this.soundSource;
    }

    public void setSoundInfo(SoundSourceData soundSourceData) {
        this.soundSourceData = soundSourceData;
    }

    public boolean isPlaying() {
        return this.valid && AL10.alGetSourcei(this.sourceId, AL10.AL_SOURCE_STATE) == AL10.AL_PLAYING;
    }

    public SoundSourceData getSoundSourceData() {
        return this.soundSourceData;
    }

    public void clear() {
        if (this.valid) {
            AL10.alDeleteBuffers(this.bufferId);
            AL10.alDeleteSources(this.sourceId);
        }
    }

    public void playSound() {
        this.setGain(1.0F);
        this.smoothPause = false;
        if (this.valid) {
            AL10.alSourcePlay(this.sourceId);
        }
    }

    public void pauseSound() {
        this.smoothStart = false;
        if (this.valid) {
            AL10.alSourcePause(this.sourceId);
        }
    }

    public void smoothStopSound() {
        this.smoothPause = true;
        this.smoothStart = false;
    }

    public void smoothStartSound() {
        if (!this.isPlaying()) {
            this.setGain(0.0F);
            this.smoothStart = true;
            this.smoothPause = false;
            if (this.valid) {
                AL10.alSourcePlay(this.sourceId);
            }
        }
    }

    public void stopSound() {
        if (this.valid) {
            AL10.alSourceStop(this.sourceId);
        }
    }
}
