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
import ru.bouh.zombieplague2.registry.ZpItems;

/**
 * 1.7.10 ru.BouH_.zpm_recipes.LubricantGunRecipe (LubricantShapelessRecipe): shapeless gun +
 * lubricant, output is the gun with reserveShots = (int) min(maxAmmo * 3.0F, 100.0F) and its
 * NBT kept. The lubricant is consumed.
 */
public class LubricantGunRecipe extends CustomRecipe {
    public LubricantGunRecipe(ResourceLocation id, CraftingBookCategory category) {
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

    private static ItemStack findLubricant(CraftingContainer inv) {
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
        ItemStack lubricant = findLubricant(inv);
        return gun != null && lubricant != null && lubricant.is(ZpItems.LUBRICANT.get());
    }

    @Override
    public ItemStack assemble(CraftingContainer inv, RegistryAccess access) {
        ItemStack gun = findGun(inv);
        ItemStack lubricant = findLubricant(inv);
        if (gun == null || lubricant == null || !lubricant.is(ZpItems.LUBRICANT.get())) {
            return ItemStack.EMPTY;
        }
        ItemStack out = gun.copy();
        AGunBase gunBase = (AGunBase) out.getItem();
        AGunBase.getGunTag(out).putInt("reserveShots", (int) Math.min(gunBase.getMaxAmmo() * 3.0F, 100.0F));
        return out;
    }

    @Override
    public boolean canCraftInDimensions(int width, int height) {
        return width * height >= 2;
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return ZpRecipes.LUBRICANT_GUN.get();
    }
}
