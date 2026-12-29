package ru.bouh.zombieplague2.fun.rockets.base;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import ru.bouh.zombieplague2.entity.projectile.EntityRocketZPBase;

/** 1.7.10 ru.BouH_.fun.rockets.base.EntityDefenceRocketZp: interceptor rocket base (igla). */
public abstract class EntityDefenceRocketZp extends EntityRocketOwnable {
    public EntityRocketZPBase rocketToDestroy;
    public int seekPunishment;

    protected EntityDefenceRocketZp(EntityType<? extends EntityDefenceRocketZp> type, Level level) {
        super(type, level);
    }

    public abstract int getFinalPunishment();

    public void punishSeek() {
        this.seekPunishment = this.getFinalPunishment();
    }
}
