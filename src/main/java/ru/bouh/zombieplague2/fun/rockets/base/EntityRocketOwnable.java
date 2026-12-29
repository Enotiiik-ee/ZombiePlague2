package ru.bouh.zombieplague2.fun.rockets.base;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import ru.bouh.zombieplague2.entity.projectile.EntityRocketZPBase;

/**
 * 1.7.10 ru.BouH_.fun.rockets.base.EntityRocketOwnable: rocket with an owner name.
 * Note: the 1.7.10 PacketRocketOwner sync packet is not sent; the owner is only read by equals().
 */
public abstract class EntityRocketOwnable extends EntityRocketZPBase implements IOwner {
    private String owner = "";

    protected EntityRocketOwnable(EntityType<? extends EntityRocketOwnable> type, Level level) {
        super(type, level);
    }

    @Override
    public String getOwner() {
        return this.owner;
    }

    @Override
    public void setOwner(String owner) {
        this.owner = owner;
    }

    @Override
    public boolean equals(String owner) {
        return !owner.isEmpty() && !this.getOwner().isEmpty() && this.getOwner().equals(owner);
    }
}
