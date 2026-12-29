package ru.bouh.zombieplague2.achievements;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.HoverEvent;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import ru.bouh.zombieplague2.gameplay.ZpGameRules;
import ru.bouh.zombieplague2.network.AchievementMessages;

/**
 * 1.7.10 ru.BouH_.achievements.AchievementManager: 31 achievements in the same order (ids 0..30),
 * activation flags in the player's persistent data, tier rewards (LVL_ONE +1 xp point, LVL_TWO
 * +30 xp points, LVL_THREE +1 level, LVL_SECRET +5 levels), the "all achievements" master check,
 * the chat notification on the client (PacketTriggerAchievement), the all-players chat broadcast
 * when the achievementMessagesForAll gamerule is on.
 * Notes: the achievements toggle is ConfigZp.achievementsSystem (ZpConfig.achievementsSystem);
 * the 1.7.10 HUD notification overlay (NotificationManager) and the achievement screen icons are not ported.
 */
public class AchievementManager {
    public static final AchievementManager instance = new AchievementManager();

    public final AchievementZp study;
    public final AchievementZp enterWorld;
    public final AchievementZp firstShot;
    public final AchievementZp firstBlood;
    public final AchievementZp firstZombie;
    public final AchievementZp badCan;
    public final AchievementZp grenade;
    public final AchievementZp radiation;
    public final AchievementZp goodChemist;
    public final AchievementZp doctor;
    public final AchievementZp artillery;
    public final AchievementZp airdrop;
    public final AchievementZp antiZombie;
    public final AchievementZp armored;
    public final AchievementZp city;
    public final AchievementZp workbench;
    public final AchievementZp iron;
    public final AchievementZp diamond;
    public final AchievementZp steel;
    public final AchievementZp leg;
    public final AchievementZp alcohol;
    public final AchievementZp pvz;
    public final AchievementZp secretZombie;
    public final AchievementZp secretLoc;
    public final AchievementZp secretMaster;
    public final AchievementZp uranium;
    public final AchievementZp skillMaster;
    public final AchievementZp lockpick;
    public final AchievementZp strongZm;
    public final AchievementZp dope;
    public final AchievementZp furnace;
    private final List<AchievementZp> achievementZpList = new ArrayList<>();

    public AchievementManager() {
        this.enterWorld = this.createAchievement(TierEnum.LVL_ONE, "achievement.zp.enterWorld", "achievement.zp.enterWorld_desc");
        this.firstShot = this.createAchievement(TierEnum.LVL_ONE, "achievement.zp.firstShot", "achievement.zp.firstShot_desc");
        this.firstBlood = this.createAchievement(TierEnum.LVL_ONE, "achievement.zp.firstBlood", "achievement.zp.firstBlood_desc");
        this.firstZombie = this.createAchievement(TierEnum.LVL_ONE, "achievement.zp.firstZombie", "achievement.zp.firstZombie_desc");
        this.doctor = this.createAchievement(TierEnum.LVL_ONE, "achievement.zp.doctor", "achievement.zp.doctor_desc");
        this.armored = this.createAchievement(TierEnum.LVL_ONE, "achievement.zp.armored", "achievement.zp.armored_desc");
        this.workbench = this.createAchievement(TierEnum.LVL_ONE, "achievement.zp.workbench", "achievement.zp.workbench_desc");
        this.furnace = this.createAchievement(TierEnum.LVL_ONE, "achievement.zp.furnace", "achievement.zp.furnace_desc");
        this.iron = this.createAchievement(TierEnum.LVL_ONE, "achievement.zp.iron", "achievement.zp.iron_desc");
        this.steel = this.createAchievement(TierEnum.LVL_ONE, "achievement.zp.steel", "achievement.zp.steel_desc");
        this.diamond = this.createAchievement(TierEnum.LVL_ONE, "achievement.zp.diamond", "achievement.zp.diamond_desc");
        this.alcohol = this.createAchievement(TierEnum.LVL_ONE, "achievement.zp.alcohol", "achievement.zp.alcohol_desc");
        this.dope = this.createAchievement(TierEnum.LVL_ONE, "achievement.zp.dope", "achievement.zp.dope_desc");
        this.study = this.createAchievement(TierEnum.LVL_ONE, "achievement.zp.study", "achievement.zp.study_desc");
        this.leg = this.createAchievement(TierEnum.LVL_TWO, "achievement.zp.leg", "achievement.zp.leg_desc");
        this.strongZm = this.createAchievement(TierEnum.LVL_TWO, "achievement.zp.strongZm", "achievement.zp.strongZm_desc");
        this.city = this.createAchievement(TierEnum.LVL_TWO, "achievement.zp.city", "achievement.zp.city_desc");
        this.badCan = this.createAchievement(TierEnum.LVL_TWO, "achievement.zp.badCan", "achievement.zp.badCan_desc");
        this.radiation = this.createAchievement(TierEnum.LVL_TWO, "achievement.zp.radiation", "achievement.zp.radiation_desc");
        this.airdrop = this.createAchievement(TierEnum.LVL_TWO, "achievement.zp.airdrop", "achievement.zp.airdrop_desc");
        this.grenade = this.createAchievement(TierEnum.LVL_THREE, "achievement.zp.grenade", "achievement.zp.grenade_desc");
        this.lockpick = this.createAchievement(TierEnum.LVL_THREE, "achievement.zp.lockpick", "achievement.zp.lockpick_desc");
        this.antiZombie = this.createAchievement(TierEnum.LVL_THREE, "achievement.zp.antiZombie", "achievement.zp.antiZombie_desc");
        this.artillery = this.createAchievement(TierEnum.LVL_THREE, "achievement.zp.artillery", "achievement.zp.artillery_desc");
        this.uranium = this.createAchievement(TierEnum.LVL_THREE, "achievement.zp.uranium", "achievement.zp.uranium_desc");
        this.goodChemist = this.createAchievement(TierEnum.LVL_THREE, "achievement.zp.goodChemist", "achievement.zp.goodChemist_desc");
        this.pvz = this.createAchievement(TierEnum.LVL_THREE, "achievement.zp.pvz", "achievement.zp.pvz_desc");
        this.skillMaster = this.createAchievement(TierEnum.LVL_SECRET, "achievement.zp.skillMaster", "achievement.zp.skillMaster_desc");
        this.secretLoc = this.createAchievement(TierEnum.LVL_SECRET, "achievement.zp.secretLoc", "achievement.zp.secretLoc_desc");
        this.secretMaster = this.createAchievement(TierEnum.LVL_SECRET, "achievement.zp.secretMaster", "achievement.zp.secretMaster_desc");
        this.secretZombie = this.createAchievement(TierEnum.LVL_SECRET, "achievement.zp.secretZombie", "achievement.zp.secretZombie_desc");
    }

    private AchievementZp createAchievement(TierEnum tierEnum, String unlocalizedName, String unlocalizedDescription) {
        AchievementZp achievementZp = new AchievementZp(tierEnum, unlocalizedName, unlocalizedDescription);
        this.achievementZpList.add(achievementZp);
        return achievementZp;
    }

    /** 1.7.10 createAchievementBase: every achievement flag starts at 0. */
    public void createAchievementBase(Player entityPlayer) {
        for (AchievementZp achievementZp : this.getAchievementZpList()) {
            if (!entityPlayer.getPersistentData().contains(achievementZp.getNBT())) {
                entityPlayer.getPersistentData().putByte(achievementZp.getNBT(), (byte) 0);
            }
        }
    }

    public AchievementZp findAchievementById(int id) {
        return this.getAchievementZpList().get(id);
    }

    public void triggerAchievement(AchievementZp achievementZp, Player entityPlayer) {
        if (!entityPlayer.level().isClientSide) {
            if (ru.bouh.zombieplague2.config.ZpConfig.achievementsSystem) {
                if (!this.isAchievementActivated(achievementZp, entityPlayer) && !entityPlayer.isCreative()) {
                    if (entityPlayer instanceof ServerPlayer serverPlayer) {
                        AchievementMessages.sendTo(serverPlayer, achievementZp.getId());
                    }
                    if (ZpGameRules.achievementMessagesForAll(entityPlayer.level())) {
                        for (Player other : entityPlayer.level().players()) {
                            if (other != entityPlayer) {
                                Component playerName = Component.literal(entityPlayer.getScoreboardName()).withStyle(ChatFormatting.YELLOW);
                                MutableComponent badge = Component.literal("[")
                                        .append(Component.translatable(achievementZp.getUnlocalizedName()))
                                        .append("]")
                                        .withStyle(ChatFormatting.LIGHT_PURPLE)
                                        .withStyle(style -> style.withHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT,
                                                Component.translatable(achievementZp.getUnlocalizedDescription()).withStyle(ChatFormatting.GREEN))));
                                other.sendSystemMessage(Component.translatable("achievement.zp.chat_message_all", playerName, badge));
                            }
                        }
                    }
                    switch (achievementZp.getLvlEnum()) {
                        case LVL_ONE -> entityPlayer.giveExperiencePoints(1);
                        case LVL_TWO -> entityPlayer.giveExperiencePoints(30);
                        case LVL_THREE -> entityPlayer.giveExperienceLevels(1);
                        case LVL_SECRET -> entityPlayer.giveExperienceLevels(5);
                    }
                    achievementZp.trigger(entityPlayer);
                }
                if (this.checkMaster(entityPlayer)) {
                    this.triggerAchievement(this.secretMaster, entityPlayer);
                }
            }
        }
    }

    /** 1.7.10 initIcons(): called once on the client after items are registered. */
    public void initIcons() {
        net.minecraftforge.fml.DistExecutor.unsafeRunWhenOn(net.minecraftforge.api.distmarker.Dist.CLIENT,
                () -> this::setAchievementsIcons);
    }

    /** 1.7.10 setAchievementsIcons (client): icons for the HUD notifications and the screens. */
    public void setAchievementsIcons() {
        this.enterWorld.setLogo(net.minecraft.world.item.Items.WOODEN_SWORD);
        this.firstShot.setLogo(ru.bouh.zombieplague2.registry.ZpItems.AMMO_9MM.get());
        this.firstBlood.setLogo(ru.bouh.zombieplague2.registry.ZpItems.AID_KIT.get());
        this.firstZombie.setLogo(ru.bouh.zombieplague2.registry.ZpItems.BAT.get());
        this.secretLoc.setLogo(ru.bouh.zombieplague2.registry.ZpItems.BURN.get());
        this.badCan.setLogo(ru.bouh.zombieplague2.registry.ZpItems.SOUP.get());
        this.doctor.setLogo(ru.bouh.zombieplague2.registry.ZpItems.BANDAGE.get());
        this.radiation.setLogo(ru.bouh.zombieplague2.registry.ZpItems.ANTIRADIATION_PILL.get());
        this.grenade.setLogo(ru.bouh.zombieplague2.registry.ZpItems.FRAG_GRENADE.get());
        this.artillery.setLogo(ru.bouh.zombieplague2.items.gun.ZpGuns.RPG28.get());
        this.goodChemist.setLogo(ru.bouh.zombieplague2.registry.ZpItems.CHEMICALS2.get());
        this.armored.setLogo(ru.bouh.zombieplague2.registry.ZpItems.STEEL_CHESTPLATE.get());
        this.antiZombie.setLogo(ru.bouh.zombieplague2.registry.ZpItems.LUCILLE.get());
        this.secretMaster.setLogo(net.minecraft.world.item.Items.DIAMOND);
        this.airdrop.setLogo(ru.bouh.zombieplague2.items.gun.ZpGuns.FLARE.get());
        this.leg.setLogo(ru.bouh.zombieplague2.registry.ZpItems.MORPHINE.get());
        this.secretZombie.setLogo(net.minecraft.world.item.Items.ROTTEN_FLESH);
        // 1.7.10 ItemsZp.old_backpack: backpacks are not ported yet.
        this.city.setLogo(null);
        this.workbench.setLogo(ru.bouh.zombieplague2.registry.ZpItems.WRENCH.get());
        this.alcohol.setLogo(ru.bouh.zombieplague2.registry.ZpItems.VODKA.get());
        this.iron.setLogo(net.minecraft.world.item.Items.IRON_INGOT);
        this.diamond.setLogo(net.minecraft.world.item.Items.DIAMOND);
        this.steel.setLogo(ru.bouh.zombieplague2.registry.ZpItems.STEEL_INGOT.get());
        this.pvz.setLogo(net.minecraft.world.item.Items.POTATO);
        this.uranium.setLogo(ru.bouh.zombieplague2.registry.ZpItems.URAN_MATERIAL.get());
        this.skillMaster.setLogo(net.minecraft.world.item.Items.POTION);
        this.lockpick.setLogo(ru.bouh.zombieplague2.registry.ZpItems.LOCKPICK.get());
        this.strongZm.setLogo(net.minecraft.world.item.Items.DIAMOND_SWORD);
        this.dope.setLogo(ru.bouh.zombieplague2.registry.ZpItems.METH.get());
        this.furnace.setLogo(ru.bouh.zombieplague2.registry.ZpItems.BELLOWS.get());
        this.study.setLogo(net.minecraft.world.item.Items.BOOK);
    }

    /** 1.7.10 client branch: chat notification (when notificationChat setting is on) + local flag. */
    public void triggerAchievementClient(AchievementZp achievementZp, Player entityPlayer) {
        MutableComponent badge = Component.literal("[")
                .append(Component.translatable(achievementZp.getUnlocalizedName()))
                .append("]")
                .withStyle(ChatFormatting.LIGHT_PURPLE)
                .withStyle(style -> style.withHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT,
                        Component.translatable(achievementZp.getUnlocalizedDescription()).withStyle(ChatFormatting.GREEN))));
        Component message = Component.translatable("achievement.zp.chat_message", badge);
        net.minecraftforge.fml.DistExecutor.unsafeRunWhenOn(net.minecraftforge.api.distmarker.Dist.CLIENT,
                () -> () -> {
                    ru.bouh.zombieplague2.client.ZpNotificationManager.instance.setNotificationMessage(entityPlayer, message);
                    ru.bouh.zombieplague2.client.ZpNotificationManager.instance.triggerNotification(achievementZp);
                });
        achievementZp.trigger(entityPlayer);
    }

    public int calcAchievements(Player entityPlayer) {
        int i1 = 0;
        for (AchievementZp achievementZp : this.getAchievementZpList()) {
            if (this.isAchievementActivated(achievementZp, entityPlayer)) {
                i1++;
            }
        }
        return i1;
    }

    private boolean checkMaster(Player entityPlayer) {
        for (AchievementZp achievementZp : this.getAchievementZpList()) {
            if (!this.isAchievementActivated(achievementZp, entityPlayer)) {
                return false;
            }
        }
        return true;
    }

    public boolean isAchievementActivated(AchievementZp achievementZp, Player entityPlayer) {
        return entityPlayer.getPersistentData().contains(achievementZp.getNBT(), 1)
                && entityPlayer.getPersistentData().getByte(achievementZp.getNBT()) == 1;
    }

    public List<AchievementZp> getAchievementZpList() {
        return this.achievementZpList;
    }
}
