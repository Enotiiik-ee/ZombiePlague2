package ru.bouh.zombieplague2.recipes;

import net.minecraft.core.RegistryAccess;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.CustomRecipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.level.Level;
import ru.bouh.zombieplague2.items.gun.base.AGunBase;

/**
 * 1.7.10 ru.BouH_.zpm_recipes.WeaponRepairRecipe (RepairShapelessRecipe): shapeless gun + its
 * repair tool (AGunBase.repairItem(); a tool with durability repairs proportionally: setDamage
 * max(0, damage - maxDamage * 0.7 * (1 - toolDamage / toolMaxDamage))), the gun keeps its NBT
 * and is unjammed. 1.7.10 registered one copy per gun; the port matches any AGunBase whose
 * repairItem() equals the tool item.
 */
public class WeaponRepairRecipe extends CustomRecipe {
    public WeaponRepairRecipe(ResourceLocation id, CraftingBookCategory category) {
        super(id, category);
    }

    private static ItemStack findGun(CraftingContainer inv) {
        ItemStack gun = null;
        int count = 0;
        for (int i = 0; i < inv.getContainerSize(); i++) {
            ItemStack s = inv.getItem(i);
            if (s.isEmpty()) {
                continue;
            }
            count++;
            if (s.getItem() instanceof AGunBase) {
                gun = s;
            }
        }
        return count == 2 ? gun : null;
    }

    private static ItemStack findTool(CraftingContainer inv) {
        int count = 0;
        ItemStack tool = null;
        for (int i = 0; i < inv.getContainerSize(); i++) {
            ItemStack s = inv.getItem(i);
            if (s.isEmpty()) {
                continue;
            }
            count++;
            if (!(s.getItem() instanceof AGunBase)) {
                if (tool != null) {
                    return null;
                }
                tool = s;
            }
        }
        return count == 2 ? tool : null;
    }

    @Override
    public boolean matches(CraftingContainer inv, Level level) {
        ItemStack gun = findGun(inv);
        ItemStack tool = findTool(inv);
        if (gun == null || tool == null) {
            return false;
        }
        return tool.is(((AGunBase) gun.getItem()).repairItem());
    }

    @Override
    public ItemStack assemble(CraftingContainer inv, RegistryAccess access) {
        ItemStack gun = findGun(inv);
        ItemStack tool = findTool(inv);
        if (gun == null || tool == null) {
            return ItemStack.EMPTY;
        }
        ItemStack out = gun.copy();
        float toRepair = 1.0F;
        if (tool.getMaxDamage() > 0) {
            toRepair = 1.0F - (float) tool.getDamageValue() / tool.getMaxDamage();
        }
        out.setDamageValue(Math.max((int) (gun.getDamageValue() - gun.getMaxDamage() * 0.7F * toRepair), 0));
        AGunBase.getGunTag(out).putBoolean("isJammed", false);
        return out;
    }

    @Override
    public boolean canCraftInDimensions(int width, int height) {
        return width * height >= 2;
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return ZpRecipes.WEAPON_REPAIR.get();
    }
}
