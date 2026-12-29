package ru.bouh.zombieplague2.entity.projectile;

import javax.annotation.Nullable;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import ru.bouh.zombieplague2.registry.ZpEntities;
import ru.bouh.zombieplague2.registry.ZpItems;

/**
 * 1.7.10 EntityTrapGrenade (ItemsZp.trap_grenade, "Ловушка"): thrown like a plate, on the first
 * impact drops the trap grenade item back (pickup delay 10 ticks) and disappears.
 */
public class EntityTrapGrenade extends EntityPlate {
    public EntityTrapGrenade(EntityType<? extends EntityTrapGrenade> type, Level level) {
        super(type, level);
    }

    public static EntityTrapGrenade create(Level level, LivingEntity thrower, float speed, float inaccuracy) {
        EntityTrapGrenade trap = new EntityTrapGrenade(ZpEntities.TRAP_GRENADE.get(), level);
        trap.initFromThrower(thrower, speed, inaccuracy);
        return trap;
    }

    @Override
    protected void onImpact(@Nullable Entity entityHit, @Nullable BlockHitResult blockHit) {
        if (!this.level().isClientSide) {
            ItemEntity item = new ItemEntity(this.level(), this.getX(), this.getY(), this.getZ(),
                    new ItemStack(ZpItems.TRAP_GRENADE.get()));
            item.setPickUpDelay(10);
            this.level().addFreshEntity(item);
        }
        this.discard();
    }
}
