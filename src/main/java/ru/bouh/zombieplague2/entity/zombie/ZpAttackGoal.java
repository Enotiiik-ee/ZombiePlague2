package ru.bouh.zombieplague2.entity.zombie;

import java.util.EnumSet;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;

/** Port of AIAttack: chase the target and melee it when within reach. */
public class ZpAttackGoal extends Goal {
    private final AZombieBase mob;
    private int attackCooldown;
    private int repathCooldown;

    public ZpAttackGoal(AZombieBase mob) {
        this.mob = mob;
        this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
    }

    @Override
    public boolean canUse() {
        LivingEntity target = this.mob.getTarget();
        return target != null && target.isAlive() && AZombieBase.isTargetAllowed(target);
    }

    @Override
    public boolean canContinueToUse() {
        return this.canUse();
    }

    @Override
    public void stop() {
        this.mob.getNavigation().stop();
    }

    @Override
    public void tick() {
        LivingEntity target = this.mob.getTarget();
        if (target == null) {
            return;
        }
        this.mob.getLookControl().setLookAt(target, 30.0F, 30.0F);
        if (this.attackCooldown > 0) {
            this.attackCooldown--;
        }
        if (this.repathCooldown-- <= 0) {
            this.repathCooldown = 10;
            this.mob.getNavigation().moveTo(target, 1.0D);
        }
        // User request: melee reach 2.5 blocks (eye position to the target's hitbox).
        double reachSq = target.getBoundingBox().distanceToSqr(this.mob.getEyePosition());
        if (reachSq <= 6.25D && this.attackCooldown <= 0) {
            this.attackCooldown = 20;
            this.mob.swing(InteractionHand.MAIN_HAND);
            this.mob.doHurtTarget(target);
        }
    }
}
