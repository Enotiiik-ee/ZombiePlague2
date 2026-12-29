package ru.bouh.zombieplague2.audio.data;

/** 1.7.10 ru.BouH_.audio.data.SoundSourceData: position and velocity fed to the OpenAL source. */
public class SoundSourceData {
    private float x = 0.0F;
    private float y = 0.0F;
    private float z = 0.0F;
    private float vx = 0.0F;
    private float vy = 0.0F;
    private float vz = 0.0F;

    public void setPos(float x, float y, float z) {
        this.x = x;
        this.y = y;
        this.z = z;
    }

    public void setVel(float x, float y, float z) {
        this.vx = x;
        this.vy = y;
        this.vz = z;
    }

    public float getX() {
        return this.x;
    }

    public float getY() {
        return this.y;
    }

    public float getZ() {
        return this.z;
    }

    public float getVx() {
        return this.vx;
    }

    public float getVy() {
        return this.vy;
    }

    public float getVz() {
        return this.vz;
    }
}
