package ru.bouh.zombieplague2.moving;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.shapes.VoxelShape;
import ru.bouh.zombieplague2.player.PlayerMiscData;
import ru.bouh.zombieplague2.registry.ZpEffects;
import ru.bouh.zombieplague2.utils.EntityUtils;

/**
 * 1.7.10 ru.BouH_.moving.MovingUtils: forceSneak / forceLie (crawling under low ceilings),
 * isSwimming / canSwim and the block collision scan. blockInAABB uses the level's block
 * collisions for the given box (1.7.10 iterated the blocks and added their collision boxes).
 */
public final class MovingUtils {
    private MovingUtils() {
    }

    /** 1.7.10 MovingUtils.forceSneak: a block sits where the standing head would be (1.5..1.8). */
    public static boolean forceSneak(Player player) {
        AABB box = player.getBoundingBox();
        double y = box.minY;
        AABB check = new AABB(box.minX, y + 1.5D, box.minZ, box.maxX, y + 1.8D, box.maxZ);
        return !player.isPassenger() && blockInAABB(player, check);
    }

    /** 1.7.10 MovingUtils.forceLie: a block sits between 0.8 and 1.5 above the feet. */
    public static boolean forceLie(Player player) {
        AABB box = player.getBoundingBox();
        double y = box.minY;
        AABB check = new AABB(box.minX, y + 0.8D, box.minZ, box.maxX, y + 1.5D, box.maxZ);
        return !player.isPassenger() && blockInAABB(player, check);
    }

    public static boolean isSwimming(Player player) {
        return canSwim(player) && PlayerMiscData.getPlayerData(player).isLying();
    }

    /** 1.7.10: no broken leg (potion id 27), hurtTime == 0 and fully in water. */
    public static boolean canSwim(Player player) {
        return !player.hasEffect(ZpEffects.BROKEN_LEG.get()) && player.hurtTime == 0
                && EntityUtils.isFullyInWater(player);
    }

    /** 1.7.10 MovingUtils.blockInAABB: any block collision shape intersecting the box. */
    public static boolean blockInAABB(LivingEntity entity, AABB box) {
        for (VoxelShape shape : entity.level().getBlockCollisions(entity, box)) {
            if (!shape.isEmpty()) {
                return true;
            }
        }
        return false;
    }
}
