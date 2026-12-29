package ru.bouh.zombieplague2.achievements;

/** 1.7.10 ru.BouH_.achievements.TierEnum: achievement tiers and their chat colour codes. */
public enum TierEnum {
    LVL_ONE(16777215),
    LVL_TWO(10800631),
    LVL_THREE(16749716),
    LVL_SECRET(16122111);

    private final int colorCode;

    TierEnum(int colorCode) {
        this.colorCode = colorCode;
    }

    public int getColorCode() {
        return this.colorCode;
    }
}
