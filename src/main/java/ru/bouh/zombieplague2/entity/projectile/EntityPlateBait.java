package ru.bouh.zombieplague2.entity.projectile;

import javax.annotation.Nullable;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import ru.bouh.zombieplague2.registry.ZpEntities;

/**
 * 1.7.10 EntityPlateBait (ItemsZp.plate_meat "Plate with Bait"): behaves as a plate and then
 * drops a piece of rotten flesh (1.7.10 Items.field_151078_bh) with a 10-tick pickup delay.
 */
public class EntityPlateBait extends EntityPlate {
    public EntityPlateBait(EntityType<? extends EntityPlateBait> type, Level level) {
        super(type, level);
    }

    public static EntityPlateBait create(Level level, LivingEntity thrower, float speed, float inaccuracy) {
        EntityPlateBait plate = new EntityPlateBait(ZpEntities.PLATE_BAIT.get(), level);
        plate.initFromThrower(thrower, speed, inaccuracy);
        return plate;
    }

    @Override
    protected void onImpact(@Nullable Entity entityHit, @Nullable BlockHitResult blockHit) {
        super.onImpact(entityHit, blockHit);
        if (!this.level().isClientSide) {
            ItemEntity item = new ItemEntity(this.level(), this.getX(), this.getY(), this.getZ(),
                    new ItemStack(Items.ROTTEN_FLESH));
            item.setPickUpDelay(10);
            this.level().addFreshEntity(item);
        }
    }
}
