package ru.bouh.zombieplague2.entity.projectile;

import javax.annotation.Nullable;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import ru.bouh.zombieplague2.registry.ZpEntities;
import ru.bouh.zombieplague2.utils.ExplosionUtils;

/**
 * 1.7.10 EntityGrenade (ItemsZp.frag_grenade): bounces off blocks and entities for 46 ticks
 * (or explodes on fire), then blows up with scale 3.
 */
public class EntityGrenade extends EntityThrowableZPBase {
    public EntityGrenade(EntityType<? extends EntityGrenade> type, Level level) {
        super(type, level);
    }

    public static EntityGrenade create(Level level, LivingEntity thrower, float speed, float inaccuracy) {
        EntityGrenade grenade = new EntityGrenade(ZpEntities.GRENADE.get(), level);
        grenade.initFromThrower(thrower, speed, inaccuracy);
        return grenade;
    }

    @Override
    public void tick() {
        super.tick();
        if (this.isOnFire() || this.tickCount >= 46) {
            Player player = this.getThrower() instanceof Player p ? p : null;
            ExplosionUtils.makeExplosion(this.level(), player, this, this.getX(), this.getY(), this.getZ(),
                    3.0F, false, false, false);
            this.discard();
        }
    }

    @Override
    protected void onImpact(@Nullable Entity entityHit, @Nullable BlockHitResult blockHit) {
        if (entityHit != null) {
            ThrowableBounce.bounceOnEntity(this);
        } else if (blockHit != null) {
            ThrowableBounce.bounce(this, blockHit);
        }
    }
}
