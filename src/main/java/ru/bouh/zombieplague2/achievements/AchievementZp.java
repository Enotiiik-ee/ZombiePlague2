package ru.bouh.zombieplague2.achievements;

import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;

/**
 * 1.7.10 ru.BouH_.achievements.AchievementZp: one achievement (sequential id, tier, lang keys).
 * The activation flag lives in the player's persistent data ("ach_zp_<id>": 1).
 * Client-only icons of the 1.7.10 achievement GUI are not ported (no achievement screen yet).
 */
public class AchievementZp {
    public static int globalId;
    private final int id;
    private final TierEnum tierEnum;
    private final String unlocalizedName;
    private final String unlocalizedDescription;
    /** 1.7.10 AchievementZp.logo: client-side icon (HUD notification and achievements screen). */
    private Item logo;

    public AchievementZp(TierEnum tierEnum, String unlocalizedName, String unlocalizedDescription) {
        this.id = globalId++;
        this.tierEnum = tierEnum;
        this.unlocalizedName = unlocalizedName;
        this.unlocalizedDescription = unlocalizedDescription;
    }

    public String getNBT() {
        return "ach_zp_" + this.getId();
    }

    public void trigger(Player player) {
        player.getPersistentData().putByte(this.getNBT(), (byte) 1);
    }

    public Item getLogo() {
        return this.logo;
    }

    public void setLogo(Item logo) {
        this.logo = logo;
    }

    public TierEnum getLvlEnum() {
        return this.tierEnum;
    }

    public String getUnlocalizedName() {
        return this.unlocalizedName;
    }

    public String getUnlocalizedDescription() {
        return this.unlocalizedDescription;
    }

    public String getName() {
        return Component.translatable(this.unlocalizedName).getString();
    }

    public String getDescription() {
        return Component.translatable(this.unlocalizedDescription).getString();
    }

    public int getId() {
        return this.id;
    }
}
