package ru.bouh.zombieplague2.items.gun;

/**
 * 1.7.10 Shell: colour and scale of the ejected shell particles.
 * Used by AAmmo (per ammo type) and EntityParticleShell.
 */
public final class Shell {
    private final float red;
    private final float green;
    private final float blue;
    private final float scale;

    public Shell(float red, float green, float blue, float scale) {
        this.red = red;
        this.green = green;
        this.blue = blue;
        this.scale = scale;
    }

    public float getBlue() {
        return blue;
    }

    public float getGreen() {
        return green;
    }

    public float getRed() {
        return red;
    }

    public float getScale() {
        return scale;
    }
}
