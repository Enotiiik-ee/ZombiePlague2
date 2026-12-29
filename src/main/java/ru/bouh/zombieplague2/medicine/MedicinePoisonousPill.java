package ru.bouh.zombieplague2.medicine;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.Level;

/**
 * 1.7.10 MedicinePoisonousPill: pill with durability 4 and stack 1 (ItemsZp: stack 1, func_77656_e(4)).
 * EAT animation; on finish returns the same item with damage + 1 (1.7.10 getContainerItem(stack)
 * returned the item with meta + 1; 1.20.1 craftRemainder is a fixed Item, so the meta-dependent
 * crafting remainder is left to PoisonousFoodRecipe in stage G).
 * onUpdate tags the stack with zombieplague2.poisonous = 1 (byte).
 */
public class MedicinePoisonousPill extends MedicineZp {
    public MedicinePoisonousPill(Properties properties) {
        super(properties);
    }

    public static Properties pillProps() {
        return new Item.Properties().durability(4).food(food());
    }

    @Override
    public UseAnim getUseAnimation(ItemStack stack) {
        return UseAnim.EAT;
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity livingEntity) {
        ItemStack result = new ItemStack(this);
        result.setDamageValue(stack.getDamageValue() + 1);
        return result;
    }

    @Override
    public void inventoryTick(ItemStack stack, Level level, Entity entity, int slotId, boolean isSelected) {
        if (!stack.hasTag()) {
            CompoundTag tag = new CompoundTag();
            tag.putByte("poisonous", (byte) 1);
            stack.getOrCreateTag().put("zombieplague2", tag);
        }
    }
}
