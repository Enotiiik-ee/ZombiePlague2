package ru.bouh.zombieplague2.misc;

/**
 * Pending parameters for the custom client particles (ColoredCloud, ZpFlame, FlareFlame).
 * The 1.20.1 particle provider runs synchronously inside ClientLevel.addParticle, so the values
 * set right before the addParticle call are always consumed by it. Lives in the common package
 * because entities set these fields before calling level.addParticle on the client.
 */
public final class ZpParticlePending {
    public static float cloudRed;
    public static float cloudGreen;
    public static float cloudBlue;
    public static float cloudScale;
    public static float flameScale;
    public static float flareFlameScale;

    private ZpParticlePending() {
    }
}
