package ru.bouh.zombieplague2.entity.zombie;

import java.util.List;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.animal.IronGolem;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import ru.bouh.zombieplague2.gameplay.ZpGameRules;

/**
 * Port of AISpecialFindTarget: players/villagers/golems are noticed within 28 blocks by sight,
 * or within 12 blocks through walls when zombiesSeekXRay is enabled; animals within 8/4 blocks.
 */
public class ZpFindTargetGoal extends Goal {
    private final AZombieBase mob;
    private int cooldown;

    public ZpFindTargetGoal(AZombieBase mob) {
        this.mob = mob;
    }

    @Override
    public boolean canUse() {
        LivingEntity current = this.mob.getTarget();
        if (current != null && !this.isValid(current)) {
            // 1.7.10 AITargetZp.func_75296_a: a creative/spectator player is never a valid target.
            this.mob.setTarget(null);
            current = null;
        }
        if (current != null && current.isAlive() && this.mob.distanceToSqr(current) < 48.0 * 48.0) {
            return true;
        }
        if (this.cooldown > 0) {
            this.cooldown--;
            return false;
        }
        this.cooldown = 10;
        LivingEntity found = this.findTarget();
        if (found != null) {
            this.mob.setTarget(found);
            return true;
        }
        return false;
    }

    @Override
    public boolean canContinueToUse() {
        LivingEntity target = this.mob.getTarget();
        return target != null && target.isAlive() && this.isValid(target);
    }

    @Override
    public void stop() {
        this.mob.setTarget(null);
    }

    private LivingEntity findTarget() {
        boolean xray = this.mob.level().getGameRules().getBoolean(ZpGameRules.ZOMBIES_SEEK_XRAY);
        AABB box = this.mob.getBoundingBox().inflate(28.0D);
        List<LivingEntity> candidates = this.mob.level().getEntitiesOfClass(LivingEntity.class, box,
                e -> e != this.mob && e.isAlive() && this.isValid(e));
        LivingEntity best = null;
        double bestDist = Double.MAX_VALUE;
        for (LivingEntity e : candidates) {
            double distSq = this.mob.distanceToSqr(e);
            boolean animal = e instanceof Animal;
            double maxDist = animal ? 8.0D : 28.0D;
            if (distSq > maxDist * maxDist) {
                continue;
            }
            boolean sight = this.mob.getSensing().hasLineOfSight(e);
            if (!sight) {
                double xrayDist = animal ? 4.0D : 12.0D;
                if (!xray || distSq > xrayDist * xrayDist) {
                    continue;
                }
            }
            if (distSq < bestDist) {
                bestDist = distSq;
                best = e;
            }
        }
        return best;
    }

    private boolean isValid(LivingEntity e) {
        if (e instanceof Player p) {
            return !p.isCreative() && !p.isSpectator();
        }
        return e instanceof Villager || e instanceof IronGolem || e instanceof Animal;
    }
}
