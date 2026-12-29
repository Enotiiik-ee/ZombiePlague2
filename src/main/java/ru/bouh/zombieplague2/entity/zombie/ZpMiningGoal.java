package ru.bouh.zombieplague2.entity.zombie;

import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.level.block.state.BlockState;
import ru.bouh.zombieplague2.gameplay.ZpGameRules;
import ru.bouh.zombieplague2.network.ParticleMessages;

/**
 * Port of AIMining: a chasing zombie slowly breaks blocks that stand between it and its target
 * (hardness compared with the kind's mining strength; unbreakable blocks and liquids are skipped).
 */
public class ZpMiningGoal extends Goal {
    private final AZombieBase mob;
    private BlockPos targetPos;
    private int progress;
    private int crackCooldown;

    public ZpMiningGoal(AZombieBase mob) {
        this.mob = mob;
    }

    @Override
    public boolean canUse() {
        if (!this.mob.canMine || !ZpGameRules.zombiesCanMine(this.mob.level())) {
            return false;
        }
        LivingEntity target = this.mob.getTarget();
        return target != null && target.isAlive() && this.mob.distanceToSqr(target) > 3.0D;
    }

    @Override
    public boolean canContinueToUse() {
        return this.canUse();
    }

    @Override
    public void stop() {
        this.targetPos = null;
        this.progress = 0;
    }

    @Override
    public void tick() {
        LivingEntity target = this.mob.getTarget();
        if (target == null) {
            return;
        }
        BlockPos best = this.findBlock(target);
        if (best == null) {
            this.targetPos = null;
            this.progress = 0;
            return;
        }
        if (!best.equals(this.targetPos)) {
            this.targetPos = best;
            this.progress = 0;
        }
        BlockState state = this.mob.level().getBlockState(best);
        float hardness = state.getDestroySpeed(this.mob.level(), best);
        if (hardness < 0.0F) {
            return;
        }
        int needed = Math.max(6, (int) (hardness * 20.0F / Math.max(1.0F, this.mob.getMiningStrength())));
        this.progress++;
        if (this.crackCooldown-- <= 0) {
            this.crackCooldown = 5;
            ParticleMessages.sendZombieBlockCrack(this.mob.level(), best.getX(), best.getY(), best.getZ());
        }
        if (this.progress >= needed) {
            this.mob.level().destroyBlock(best, true);
            this.targetPos = null;
            this.progress = 0;
        }
    }

    private BlockPos findBlock(LivingEntity target) {
        // Only the block directly in front of the zombie (its facing side); never blocks at the
        // target's position far away from the zombie.
        net.minecraft.core.Direction facing = this.mob.getDirection();
        BlockPos base = this.mob.blockPosition().relative(facing);
        int by = base.getY();
        java.util.List<BlockPos> candidates = new java.util.ArrayList<>(3);
        candidates.add(new BlockPos(base.getX(), by, base.getZ()));
        candidates.add(new BlockPos(base.getX(), by + 1, base.getZ()));
        if (target.getY() >= this.mob.getY() + 1.5D) {
            candidates.add(new BlockPos(base.getX(), by + 2, base.getZ()));
        }
        for (BlockPos pos : candidates) {
            BlockState state = this.mob.level().getBlockState(pos);
            if (state.isAir() || state.liquid() || state.getCollisionShape(this.mob.level(), pos).isEmpty()) {
                continue;
            }
            float hardness = state.getDestroySpeed(this.mob.level(), pos);
            if (hardness < 0.0F || hardness > this.mob.getMiningStrength()) {
                continue;
            }
            return pos;
        }
        return null;
    }
}
