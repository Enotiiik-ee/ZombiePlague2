package ru.bouh.zombieplague2.player.skills;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import ru.bouh.zombieplague2.achievements.AchievementManager;
import ru.bouh.zombieplague2.config.ZpConfig;
import ru.bouh.zombieplague2.items.gun.ZpGuns;
import ru.bouh.zombieplague2.network.SkillMessages;

/**
 * 1.7.10 ru.BouH_.skills.SkillManager: six skills (ids 0..5, see {@link Skill}), min 0 / max 10,
 * integer points in the player's persistent data ("skill_zp_<id>").
 * Notes: the reference client branch calls RecipeMaster.checkNewRecipes for the "new recipe learned"
 * chat/HUD message; RecipeMaster (special skill-gated recipes) is not ported yet, so that check is
 * omitted until it arrives.
 */
public class SkillManager {
    public static final SkillManager instance = new SkillManager();
    public final Skill hunter = Skill.HUNTER;
    public final Skill fisher = Skill.FISHER;
    public final Skill gunSmith = Skill.GUNSMITH;
    public final Skill miner = Skill.MINER;
    public final Skill survivor = Skill.SURVIVOR;
    public final Skill farmer = Skill.FARMER;
    public final int min = 0;
    public final int max = 10;
    private final List<Skill> skillZpList = new ArrayList<>();

    public SkillManager() {
        this.skillZpList.add(this.hunter);
        this.skillZpList.add(this.fisher);
        this.skillZpList.add(this.gunSmith);
        this.skillZpList.add(this.miner);
        this.skillZpList.add(this.survivor);
        this.skillZpList.add(this.farmer);
    }

    /** 1.7.10 initIcons(): called once on the client after items are registered. */
    public void initIcons() {
        DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> this::setSkillIcons);
    }

    public void setSkillIcons() {
        this.hunter.setLogo(Items.BOW);
        this.fisher.setLogo(Items.FISHING_ROD);
        this.gunSmith.setLogo(ZpGuns.PM.get());
        this.miner.setLogo(Items.IRON_PICKAXE);
        this.survivor.setLogo(Items.IRON_SWORD);
        this.farmer.setLogo(Items.CARROT);
    }

    /** 1.7.10 getSkillPercentage: the per-level bonus in percent shown by the skills screen. */
    public int getSkillPercentage(Player entityPlayer, Skill skill) {
        int i1 = 0;
        if (skill == this.hunter) {
            i1 = 5;
        } else if (skill == this.miner) {
            i1 = 5;
        } else if (skill == this.fisher) {
            i1 = 4;
        } else if (skill == this.survivor) {
            i1 = 2;
        } else if (skill == this.gunSmith) {
            i1 = 3;
        } else if (skill == this.farmer) {
            i1 = 4;
        }
        return this.getSkillPoints(skill, entityPlayer) * i1;
    }

    public void createSkillBase(Player entityPlayer) {
        CompoundTag data = entityPlayer.getPersistentData();
        for (Skill skill : this.getSkillZpList()) {
            if (!data.contains(skill.nbtKey())) {
                data.putInt(skill.nbtKey(), 0);
            }
        }
    }

    public boolean isMaxSkill(Skill skill, Player entityPlayer) {
        return this.getSkillPoints(skill, entityPlayer) == this.max;
    }

    public Skill findSkillById(int id) {
        return this.getSkillZpList().get(id);
    }

    public int getSkillPoints(Skill skill, Player entityPlayer) {
        if (!entityPlayer.isCreative() && ZpConfig.skillsSystemProgression) {
            CompoundTag data = entityPlayer.getPersistentData();
            return !data.contains(skill.nbtKey()) ? this.min : data.getInt(skill.nbtKey());
        }
        return this.max;
    }

    public float getSkillBonus(Skill skill, Player entityPlayer, float bonus) {
        return this.getSkillPoints(skill, entityPlayer) * bonus;
    }

    public boolean checkSkill(Player entityPlayer, Skill skill, int lvl) {
        return this.getSkillPoints(skill, entityPlayer) >= lvl;
    }

    public void addSkillPoints(Skill skill, Player entityPlayer, int points) {
        CompoundTag data = entityPlayer.getPersistentData();
        int i1 = Mth.clamp(data.getInt(skill.nbtKey()) + points, this.min, this.max);
        if (this.getSkillPoints(skill, entityPlayer) != i1) {
            if (!entityPlayer.level().isClientSide) {
                if (entityPlayer instanceof ServerPlayer serverPlayer) {
                    SkillMessages.sendAddSkillPoints(serverPlayer, skill.id(), points);
                    AchievementManager.instance.triggerAchievement(AchievementManager.instance.study, entityPlayer);
                }
            } else {
                MutableComponent badge = Component.literal("[")
                        .append(Component.translatable(skill.translationKey()))
                        .append("]")
                        .withStyle(ChatFormatting.LIGHT_PURPLE);
                Component message = Component.translatable("skill.zp.chat_message", badge,
                        Component.literal(String.valueOf(i1)), Component.literal(String.valueOf(this.max)));
                DistExecutor.unsafeRunWhenOn(Dist.CLIENT,
                        () -> () -> ru.bouh.zombieplague2.client.ZpNotificationManager.instance.setNotificationMessage(entityPlayer, message));
                DistExecutor.unsafeRunWhenOn(Dist.CLIENT,
                        () -> () -> ru.bouh.zombieplague2.client.ZpNotificationManager.instance.triggerNotification(skill, i1));
            }
            data.putInt(skill.nbtKey(), i1);
        }
        boolean flag = true;
        for (Skill skill1 : this.getSkillZpList()) {
            if (!this.isMaxSkill(skill1, entityPlayer)) {
                flag = false;
                break;
            }
        }
        if (flag) {
            AchievementManager.instance.triggerAchievement(AchievementManager.instance.skillMaster, entityPlayer);
        }
    }

    /** 1.7.10 PlayerManager.sendAchievementData: flags + full persistent data + every skill progress. */
    public void sendSkillData(ServerPlayer player) {
        SkillMessages.sendAchSkillData(player, player.getId(), player.getPersistentData(),
                ZpConfig.skillsSystemCrafts, ZpConfig.skillsSystemProgression, ZpConfig.achievementsSystem);
        for (Skill skill : this.getSkillZpList()) {
            SkillMessages.sendProgress(player, player.getId(), skill.id(),
                    ru.bouh.zombieplague2.player.PlayerMiscData.getPlayerData(player).getSkillProgressProfiler().getProgress(skill));
        }
    }

    public List<Skill> getSkillZpList() {
        return this.skillZpList;
    }
}
