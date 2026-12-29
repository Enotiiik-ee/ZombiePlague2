package ru.bouh.zombieplague2.gameplay;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.Wolf;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import ru.bouh.zombieplague2.ZombiePlague2Mod;
import ru.bouh.zombieplague2.achievements.AchievementManager;
import ru.bouh.zombieplague2.damage.ZpDamageTypes;
import ru.bouh.zombieplague2.entity.zombie.AZombieBase;
import ru.bouh.zombieplague2.entity.zombie.ZpZombieKind;
import ru.bouh.zombieplague2.player.PlayerMiscData;
import ru.bouh.zombieplague2.registry.ZpEntities;

/**
 * Port of the 1.7.10 EntityManager.onDeath (lines 1200-1355):
 *  - player death: firstBlood achievement, death counter, secretZombie on the virus, the zombie
 *    attacker heals 12 when the kill was not a projectile, blood source id reset;
 *  - player kills: strongZm for a STRONG zombie, pvz when killing a zombie while holding a potato,
 *    zombie kill counter and firstZombie;
 *  - conversion: a zombie melee kill, the virus or radiation >= 100 turns players and villagers
 *    into a citizen zombie (IsVillager when the virus did it) and wolves into a wolf zombie.
 * Not ported from onDeath: custom red death messages ("player.died.*"), GoodPeople easter eggs,
 * skill progress points (gunSmith/hunter/survivor from kills).
 */
@Mod.EventBusSubscriber(modid = ZombiePlague2Mod.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class ZpDeathEvents {
    private ZpDeathEvents() {
    }

    @SubscribeEvent
    public static void onDeath(LivingDeathEvent event) {
        LivingEntity victim = event.getEntity();
        if (victim.level().isClientSide) {
            return;
        }
        Level level = victim.level();
        DamageSource source = event.getSource();
        Entity attacker = source.getEntity();
        boolean virus = source.is(ZpDamageTypes.VIRUS);
        boolean projectile = source.is(DamageTypeTags.IS_PROJECTILE);

        if (victim instanceof Player player) {
            AchievementManager.instance.triggerAchievement(AchievementManager.instance.firstBlood, player);
            PlayerMiscData misc = PlayerMiscData.getPlayerData(player);
            misc.setPlayerDeaths(misc.getPlayerDeaths() + 1);
            if (virus) {
                AchievementManager.instance.triggerAchievement(AchievementManager.instance.secretZombie, player);
            }
            if (attacker instanceof AZombieBase zombie && !projectile) {
                zombie.heal(12.0F);
            }
            misc.clearBloodInitializedId();
        }

        if (attacker instanceof Player player) {
            PlayerMiscData misc = PlayerMiscData.getPlayerData(player);
            if (victim instanceof AZombieBase zombie) {
                if (zombie.kind == ZpZombieKind.STRONG) {
                    AchievementManager.instance.triggerAchievement(AchievementManager.instance.strongZm, player);
                }
                if (player.getMainHandItem().is(Items.POTATO)) {
                    AchievementManager.instance.triggerAchievement(AchievementManager.instance.pvz, player);
                }
                misc.setZombiesKilled(misc.getZombiesKilled() + 1);
                AchievementManager.instance.triggerAchievement(AchievementManager.instance.firstZombie, player);
            }
        }

        boolean convert = (attacker instanceof AZombieBase && !projectile) || virus
                || victim.getPersistentData().getInt("radiation") >= 100;
        if (convert && level instanceof ServerLevel serverLevel) {
            AZombieBase monster = null;
            if (victim instanceof Player || victim instanceof Villager) {
                monster = ZpEntities.CITIZEN.get().create(serverLevel);
            } else if (victim instanceof Wolf) {
                monster = ZpEntities.WOLF.get().create(serverLevel);
            }
            if (monster != null) {
                monster.moveTo(victim.getX(), victim.getY(), victim.getZ(), victim.getYRot(), victim.getXRot());
                if (virus && !(victim instanceof Wolf)) {
                    monster.setVillager(true);
                }
                serverLevel.addFreshEntity(monster);
            }
        }
    }
}
