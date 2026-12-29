package ru.bouh.zombieplague2.blocks;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import ru.bouh.zombieplague2.registry.ZpBlockEntities;

/**
 * 1.7.10 TileBlockWithDamage: counts how many mobs have walked over the hurdle/wire.
 * The counter is used by {@link DamageTrapBlock} to decide when the trap breaks or degrades.
 */
public class ZpDamageTrapBlockEntity extends BlockEntity {
    private int damage;

    public ZpDamageTrapBlockEntity(BlockPos pos, BlockState state) {
        super(ZpBlockEntities.DAMAGE_TRAP.get(), pos, state);
    }

    public int getDamage() {
        return this.damage;
    }

    public void addDamage() {
        this.damage++;
        this.setChanged();
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        tag.putInt("damage", this.damage);
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        this.damage = tag.getInt("damage");
    }
}
