package ru.bouh.zombieplague2.blocks;

import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import ru.bouh.zombieplague2.fun.rockets.EntityC300Rocket;
import ru.bouh.zombieplague2.fun.rockets.base.EntityDetectableRocketZp;
import ru.bouh.zombieplague2.registry.ZpBlockEntities;
import ru.bouh.zombieplague2.registry.ZpSounds;

/**
 * 1.7.10 TileC300Block (S-300 air defense system): every 6 ticks scans for enemy rockets
 * (EntityDetectableRocketZp in a 100 / 256 / 100 box, class in EntityC300Rocket.rockets, not
 * detected yet, other owner), launches an EntityC300Rocket at the block (y + 3) with speed 2.5,
 * plays zombieplague2:rpg_s and removes the block after 4 usages. updateEntity is overridden
 * without super, so the base owner sync packet of TileTacticalBlock does not run.
 */
public class ZpC300BlockEntity extends ZpTacticalBlockEntity {
    private int ticks;

    public ZpC300BlockEntity(BlockPos pos, BlockState state) {
        super(ZpBlockEntities.C300.get(), pos, state);
    }

    @Override
    public void tick(Level level, BlockPos pos, BlockState state) {
        if (!level.isClientSide && this.ticks++ >= 5) {
            List<EntityDetectableRocketZp> list = level.getEntitiesOfClass(EntityDetectableRocketZp.class,
                    new AABB(pos.getX() - 100.0, pos.getY() - 256.0, pos.getZ() - 100.0,
                            pos.getX() + 100.0, pos.getY() + 256.0, pos.getZ() + 100.0));
            for (EntityDetectableRocketZp rocketDetectable : list) {
                if (EntityC300Rocket.rockets.contains(rocketDetectable.getClass())
                        && !rocketDetectable.getOwner().equals(this.owner)
                        && rocketDetectable.canBeDetected() && !rocketDetectable.isRemoved()) {
                    EntityC300Rocket interceptor = EntityC300Rocket.create(level, pos.getX() + 0.5, pos.getY() + 3.0, pos.getZ() + 0.5);
                    rocketDetectable.setDetected(interceptor);
                    interceptor.rocketToDestroy = rocketDetectable;
                    level.playSound(null, interceptor.getX(), interceptor.getY(), interceptor.getZ(), ZpSounds.RPG_S.get(),
                            SoundSource.NEUTRAL, 5.0F, level.random.nextFloat() * 0.2F + 1.0F);
                    interceptor.shoot(0.0, pos.getY() + 2.0, 0.0, 2.5F, 1.0F);
                    level.addFreshEntity(interceptor);
                    interceptor.setOwner(this.owner);
                    this.usages++;
                }
            }
            if (this.usages >= 4) {
                level.destroyBlock(pos, false);
            }
            this.ticks = 0;
        }
    }
}
