package ru.bouh.zombieplague2.client;

/**
 * 1.7.10 GuiInGameMenuZp static flags filled by PacketAchSkillData
 * (skillsCrafts / skillsProgression / achievementsEnabled).
 */
public final class ZpClientSkillState {
    public static boolean skillsCrafts = true;
    public static boolean skillsProgression = true;
    public static boolean achievementsEnabled = true;

    private ZpClientSkillState() {
    }
}
