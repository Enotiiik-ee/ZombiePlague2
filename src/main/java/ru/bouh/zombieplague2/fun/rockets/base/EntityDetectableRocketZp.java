package ru.bouh.zombieplague2.fun.rockets.base;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;

/**
 * 1.7.10 ru.BouH_.fun.rockets.base.EntityDetectableRocketZp: rocket that can be locked on by
 * anti-air defence rockets (EntityIglaRocket).
 */
public abstract class EntityDetectableRocketZp extends EntityRocketOwnable {
    protected EntityDefenceRocketZp homingRocket;
    private int seekPunishment;

    protected EntityDetectableRocketZp(EntityType<? extends EntityDetectableRocketZp> type, Level level) {
        super(type, level);
    }

    @Override
    public boolean equals(String owner) {
        return false;
    }

    public boolean canBeDetected() {
        return this.homingRocket == null || this.homingRocket.isRemoved();
    }

    public boolean isDetected() {
        return this.homingRocket != null;
    }

    public void setDetected(EntityDefenceRocketZp defenceRocket) {
        defenceRocket.rocketToDestroy = this;
        this.homingRocket = defenceRocket;
    }
}
