package ru.bouh.zombieplague2.player.skills;

import net.minecraft.world.item.Item;

/** Stable skill IDs and translation keys from 1.7.10. */
public enum Skill {
    HUNTER(0, "hunter"),
    FISHER(1, "fisher"),
    GUNSMITH(2, "gunSmith"),
    MINER(3, "miner"),
    SURVIVOR(4, "survivor"),
    FARMER(5, "farmer");

    private final int id;
    private final String translationKey;
    private final String nbtKey;
    /** 1.7.10 SkillZp.logo: client-side icon (icon of the skill in HUD notifications and the screen). */
    private Item logo;

    Skill(int id, String legacyName) {
        this.id = id;
        this.translationKey = "skill.zp." + legacyName;
        this.nbtKey = "skill_zp_" + id;
    }

    public int id() {
        return this.id;
    }

    public String translationKey() {
        return this.translationKey;
    }

    public String descriptionKey() {
        return this.translationKey + ".desc";
    }

    public String nbtKey() {
        return this.nbtKey;
    }

    public Item getLogo() {
        return this.logo;
    }

    public void setLogo(Item logo) {
        this.logo = logo;
    }
}
