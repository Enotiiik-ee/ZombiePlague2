package ru.bouh.zombieplague2.utils;

import net.minecraft.core.BlockPos;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.ArmorMaterials;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import ru.bouh.zombieplague2.registry.ZpArmorMaterials;
import ru.bouh.zombieplague2.registry.ZpItems;

/**
 * 1.7.10 ru.BouH_.utils.EntityUtils.isInArmor: a null item means "slot is ignored".
 */
public final class EntityUtils {
    private EntityUtils() {
    }

    public static boolean isInArmor(LivingEntity entity, Item helmet, Item chestPlate, Item leggings, Item boots) {
        return check(entity, EquipmentSlot.HEAD, helmet)
                && check(entity, EquipmentSlot.CHEST, chestPlate)
                && check(entity, EquipmentSlot.LEGS, leggings)
                && check(entity, EquipmentSlot.FEET, boots);
    }

    private static boolean check(LivingEntity entity, EquipmentSlot slot, Item expected) {
        if (expected == null) {
            return true;
        }
        ItemStack stack = entity.getItemBySlot(slot);
        return !stack.isEmpty() && stack.is(expected);
    }

    /** Full radiation suit (rad_helmet, rad_chestplate, rad_leggings, rad_boots). */
    public static boolean isInRadSuit(LivingEntity entity) {
        return isInArmor(entity, ZpItems.RAD_HELMET.get(), ZpItems.RAD_CHESTPLATE.get(),
                ZpItems.RAD_LEGGINGS.get(), ZpItems.RAD_BOOTS.get());
    }

    /** Full industrial costume (indcostume_helmet, indcostume_chestplate, indcostume_leggings, indcostume_boots). */
    public static boolean isInIndCostume(LivingEntity entity) {
        return isInArmor(entity, ZpItems.INDCOSTUME_HELMET.get(), ZpItems.INDCOSTUME_CHESTPLATE.get(),
                ZpItems.INDCOSTUME_LEGGINGS.get(), ZpItems.INDCOSTUME_BOOTS.get());
    }

    /**
     * 1.7.10 EntityUtils.isFullyInMaterial(entity, Material.water): the block at the feet and
     * the block at the top of the bounding box (maxY - 0.1) are both water.
     */
    public static boolean isFullyInWater(Entity entity) {
        Level level = entity.level();
        int x = Mth.floor(entity.getX());
        int z = Mth.floor(entity.getZ());
        BlockPos bottom = new BlockPos(x, Mth.floor(entity.getBoundingBox().minY), z);
        BlockPos top = new BlockPos(x, Mth.floor(entity.getBoundingBox().maxY - 0.1D), z);
        return level.getFluidState(bottom).is(FluidTags.WATER) && level.getFluidState(top).is(FluidTags.WATER);
    }

    /**
     * 1.7.10 EntityUtils.armorCalculations: damage multiplied by (1 - sum of per-piece protection).
     * Protection depends on the 1.7.10 ArmorMaterial (port: ArmorMaterial of the piece); materials
     * without a listed factor fall back to defensePoints / 20 * 0.8.
     */
    public static float armorCalculations(float dmg, Entity ent) {
        float i = 1.0F;
        if (ent instanceof LivingEntity living) {
            for (EquipmentSlot slot : new EquipmentSlot[]{EquipmentSlot.FEET, EquipmentSlot.LEGS, EquipmentSlot.CHEST, EquipmentSlot.HEAD}) {
                ItemStack equipment = living.getItemBySlot(slot);
                if (!equipment.isEmpty() && equipment.getItem() instanceof ArmorItem armor) {
                    float prot = materialProtection(armor.getMaterial());
                    if (prot < 0.0F) {
                        prot = armor.getDefense() / 20.0F * 0.8F;
                    }
                    i -= prot;
                }
            }
        }
        return dmg * i;
    }

    /** 1.7.10 EntityUtils.armorCalculationsId: id is the 1.7.10 equipment slot (1 boots, 2 legs, 3 chest, 4 head). */
    public static float armorCalculationsId(float dmg, Entity ent, int id) {
        float i = 1.0F;
        if (ent instanceof LivingEntity living) {
            EquipmentSlot slot = switch (id) {
                case 1 -> EquipmentSlot.FEET;
                case 2 -> EquipmentSlot.LEGS;
                case 3 -> EquipmentSlot.CHEST;
                case 4 -> EquipmentSlot.HEAD;
                default -> null;
            };
            if (slot != null) {
                ItemStack equipment = living.getItemBySlot(slot);
                if (!equipment.isEmpty() && equipment.getItem() instanceof ArmorItem armor) {
                    float prot = materialProtection(armor.getMaterial());
                    if (prot < 0.0F) {
                        prot = armor.getDefense() / 20.0F * 0.8F;
                    }
                    i -= prot;
                }
            }
        }
        return dmg * i;
    }

    private static float materialProtection(ArmorMaterial armorMaterial) {
        float i = 0.0F;
        if (armorMaterial == ArmorMaterials.IRON) {
            i += 0.1F;
        } else if (armorMaterial == ArmorMaterials.DIAMOND) {
            i += 0.12F;
        } else if (armorMaterial == ArmorMaterials.GOLD) {
            i += 0.025F;
        } else if (armorMaterial == ArmorMaterials.CHAIN) {
            i += 0.06F;
        } else if (armorMaterial == ZpArmorMaterials.STEEL) {
            i += 0.15F;
        } else if (armorMaterial == ZpArmorMaterials.TITAN || armorMaterial == ZpArmorMaterials.KEVLAR) {
            i += 0.2F;
        } else if (armorMaterial == ArmorMaterials.LEATHER || armorMaterial == ZpArmorMaterials.CLOTH
                || armorMaterial == ZpArmorMaterials.SPECIAL_COSTUME || armorMaterial == ZpArmorMaterials.SPECIAL_COSTUME2
                || armorMaterial == ZpArmorMaterials.SPECIAL_COSTUME3) {
            i += 0.02F;
        } else {
            i = -1.0F;
        }
        return i;
    }
}
