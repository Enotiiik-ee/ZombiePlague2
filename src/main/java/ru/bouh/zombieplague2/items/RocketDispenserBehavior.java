package ru.bouh.zombieplague2.items;

import net.minecraft.core.BlockPos;
import net.minecraft.core.BlockSource;
import net.minecraft.core.Direction;
import net.minecraft.core.dispenser.DispenseItemBehavior;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.DispenserBlock;
import ru.bouh.zombieplague2.fun.rockets.base.EntityRocketOwnable;
import ru.bouh.zombieplague2.registry.ZpSounds;

/**
 * 1.7.10 ru.BouH_.fun.projectiles.Projectile*Rocket (BehaviorProjectileDispense): a dispenser
 * launches the rocket item along its facing with a random cone, speed 2.2, plays rpg_s and
 * copies the owner from the item's "zombieplague2" tag.
 */
public class RocketDispenserBehavior implements DispenseItemBehavior {
    @FunctionalInterface
    public interface Factory {
        EntityRocketOwnable create(net.minecraft.world.level.Level level, double x, double y, double z);
    }

    private final Factory factory;

    public RocketDispenserBehavior(Factory factory) {
        this.factory = factory;
    }

    @Override
    public ItemStack dispense(BlockSource source, ItemStack stack) {
        ServerLevel level = source.getLevel();
        double x = source.x();
        double y = source.y();
        double z = source.z();
        Direction facing = source.getBlockState().getValue(DispenserBlock.FACING);
        EntityRocketOwnable rocket = this.factory.create(level, x, y, z);
        level.playSound(null, x, y, z, ZpSounds.RPG_S.get(),
                net.minecraft.sounds.SoundSource.NEUTRAL, 5.0F, level.random.nextFloat() * 0.2F + 1.0F);
        rocket.shoot(
                facing.getStepX() + (level.random.nextFloat() - level.random.nextFloat()) * 0.5F,
                facing.getStepY() + 0.1F + level.random.nextFloat() * 0.1F,
                facing.getStepZ() + (level.random.nextFloat() - level.random.nextFloat()) * 0.5F,
                2.2F, 0.0F);
        level.addFreshEntity(rocket);
        if (stack.hasTag() && stack.getTag().contains("zombieplague2")) {
            rocket.setOwner(stack.getTag().getCompound("zombieplague2").getString("owner"));
        }
        stack.shrink(1);
        return stack;
    }
}
