package ru.bouh.zombieplague2.entity.zombie;

import java.util.EnumSet;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.level.LightLayer;

/**
 * User request: by day the undead hide from the sun — instead of strolling into the light they walk
 * to the nearest shaded spot (sky light 0) so they do not burn. Only runs while a zombie is idle
 * (no target) and standing in daylight.
 */
public class ZpHideFromSunGoal extends Goal {
    private final AZombieBase mob;
    private BlockPos shade;
    private int recalcCooldown;

    public ZpHideFromSunGoal(AZombieBase mob) {
        this.mob = mob;
        this.setFlags(EnumSet.of(Goal.Flag.MOVE));
    }

    @Override
    public boolean canUse() {
        if (!this.mob.level().isDay() || this.mob.getTarget() != null || this.mob.level().isClientSide) {
            return false;
        }
        if (!this.inSun()) {
            return false;
        }
        this.recalcCooldown--;
        if (this.recalcCooldown <= 0 || this.shade == null) {
            this.recalcCooldown = 20;
            this.shade = this.findShade();
        }
        return this.shade != null;
    }

    @Override
    public boolean canContinueToUse() {
        return this.mob.getTarget() == null && this.shade != null && this.inSun();
    }

    @Override
    public void start() {
        this.moveToShade();
    }

    @Override
    public void tick() {
        if (this.mob.getNavigation().isDone()) {
            // Reached (or stuck) the shade: let canUse pick another shaded spot if still sunny.
            this.shade = null;
            return;
        }
        this.recalcCooldown--;
        if (this.recalcCooldown <= 0) {
            this.recalcCooldown = 20;
            BlockPos s = this.findShade();
            if (s != null) {
                this.shade = s;
                this.moveToShade();
            }
        }
    }

    @Override
    public void stop() {
        this.shade = null;
        this.mob.getNavigation().stop();
    }

    private boolean inSun() {
        BlockPos head = this.mob.blockPosition().above();
        return this.mob.level().getBrightness(LightLayer.SKY, head) > 8;
    }

    private void moveToShade() {
        if (this.shade != null) {
            this.mob.getNavigation().moveTo(
                    this.shade.getX() + 0.5D, this.shade.getY(), this.shade.getZ() + 0.5D, 1.1D);
        }
    }

    /** Nearest passable spot (ring by ring) whose head block has no sky light. */
    private BlockPos findShade() {
        BlockPos pos = this.mob.blockPosition();
        BlockPos.MutableBlockPos candidate = new BlockPos.MutableBlockPos();
        for (int r = 1; r <= 4; r++) {
            for (int dx = -r; dx <= r; dx++) {
                for (int dz = -r; dz <= r; dz++) {
                    if (Math.max(Math.abs(dx), Math.abs(dz)) != r) {
                        continue;
                    }
                    candidate.set(pos.getX() + dx, pos.getY(), pos.getZ() + dz);
                    if (this.isShade(candidate)) {
                        return candidate.immutable();
                    }
                }
            }
        }
        return null;
    }

    private boolean isShade(BlockPos p) {
        if (this.mob.level().getBrightness(LightLayer.SKY, p.above()) > 8) {
            return false;
        }
        if (!this.mob.level().getBlockState(p).isAir()
                || !this.mob.level().getBlockState(p.above()).isAir()) {
            return false;
        }
        return this.mob.level().getBlockState(p.below()).isSolidRender(this.mob.level(), p.below());
    }
}
