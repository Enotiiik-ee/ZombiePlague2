package ru.bouh.zombieplague2.client;

import java.util.List;
import java.util.Optional;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import ru.bouh.zombieplague2.options.ZpSettings;

/**
 * 1.7.10 ru.BouH_.gameplay.client.ItemChecker + TraceUtils.getMouseOver:
 * ray-traces the block and the item entities under the crosshair and selects the nearest
 * item entity that has been on the ground for more than 20 ticks. The selected item is sent
 * with the F key (PickUpMsg.PickUp).
 */
@OnlyIn(Dist.CLIENT)
public final class ZpItemPicker {
    public static int selectionTicks;
    public static ItemEntity selectedItem;

    private ZpItemPicker() {
    }

    /** 1.7.10 ItemChecker.updateItemPickingUp, called every client tick. */
    public static void updateItemPickingUp() {
        if (ZpSettings.pickUp_F) {
            ItemEntity entityItem = getMouseOver(1.0F, 2.0, 2.5F);
            if (entityItem != null) {
                if (entityItem.tickCount > 20) {
                    selectedItem = entityItem;
                    selectionTicks = 20;
                }
            } else if (selectionTicks > 0) {
                selectionTicks--;
            } else {
                selectedItem = null;
            }
        } else {
            selectedItem = null;
            selectionTicks = 0;
        }
    }

    /** 1.7.10 TraceUtils.getMouseOver for ItemEntity (look 1.0F, distance 2.0, expand 2.5F). */
    private static ItemEntity getMouseOver(float look, double distance, float expand) {
        Minecraft mc = Minecraft.getInstance();
        Player player = mc.player;
        if (player == null || mc.level == null) {
            return null;
        }
        Vec3 positionVec = player.getEyePosition(look);
        Vec3 lookVec = player.getViewVector(look);
        Vec3 posDistVec = positionVec.add(lookVec.scale(distance));
        BlockHitResult rayTrace = mc.level.clip(new ClipContext(positionVec, posDistVec,
                ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, player));
        boolean blockHit = rayTrace.getType() != HitResult.Type.MISS;
        double distanceToVec3 = distance;
        if (blockHit) {
            distanceToVec3 = rayTrace.getLocation().distanceTo(positionVec);
        }
        double vecInsideDist = distanceToVec3;
        ItemEntity pointedEntity = null;
        List<ItemEntity> entities = mc.level.getEntitiesOfClass(ItemEntity.class,
                new AABB(positionVec, posDistVec).inflate(expand), e -> true);
        for (ItemEntity entity : entities) {
            // 1.7.10 Entity.getCollisionBorderSize() default is 0.1F.
            double borderSize = 0.1F * expand;
            AABB expEntityBox = entity.getBoundingBox().inflate(borderSize, borderSize, borderSize);
            Optional<Vec3> calculateInterceptPos = expEntityBox.clip(positionVec, posDistVec);
            if (expEntityBox.contains(positionVec)) {
                if (0.0 < vecInsideDist || vecInsideDist == 0.0) {
                    pointedEntity = entity;
                    vecInsideDist = 0.0;
                }
            } else if (calculateInterceptPos.isPresent()) {
                double calcInterceptPosDist = positionVec.distanceTo(calculateInterceptPos.get());
                if (calcInterceptPosDist < vecInsideDist || vecInsideDist == 0.0) {
                    pointedEntity = entity;
                    vecInsideDist = calcInterceptPosDist;
                }
            }
        }
        if (pointedEntity != null && (vecInsideDist < distanceToVec3 || !blockHit)) {
            return pointedEntity;
        }
        return null;
    }
}
