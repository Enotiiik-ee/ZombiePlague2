package ru.bouh.zombieplague2.items.gun.tracer;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

/**
 * 1.7.10 TracerHit (extends MovingObjectPosition): either a block hit (blockX/Y/Z + side, hitVec)
 * or an entity hit (entity + hitVec). The 1.7.10 fields used by callers:
 * field_72311_b/c/d = blockX/Y/Z, field_72310_e = sideHit, field_72307_f = hitVec,
 * field_72308_g = entityHit.
 */
public class TracerHit {
    public final int blockX;
    public final int blockY;
    public final int blockZ;
    public final int side;
    public final Vec3 hitVec;
    public final Entity entity;
    public float distance;

    public TracerHit(int blockX, int blockY, int blockZ, int side, Vec3 hitVec) {
        this.blockX = blockX;
        this.blockY = blockY;
        this.blockZ = blockZ;
        this.side = side;
        this.hitVec = hitVec;
        this.entity = null;
    }

    public TracerHit(Entity entity, Vec3 hitVec) {
        this.blockX = 0;
        this.blockY = 0;
        this.blockZ = 0;
        this.side = -1;
        this.hitVec = hitVec;
        this.entity = entity;
    }
}
