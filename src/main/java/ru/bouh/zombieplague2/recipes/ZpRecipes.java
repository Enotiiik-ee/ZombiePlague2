package ru.bouh.zombieplague2.recipes;

import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.SimpleCraftingRecipeSerializer;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import ru.bouh.zombieplague2.ZombiePlague2Mod;

/** Recipe serializers of the custom 1.7.10 crafting recipes (stage G). */
public final class ZpRecipes {
    public static final DeferredRegister<RecipeSerializer<?>> REGISTRY =
            DeferredRegister.create(ForgeRegistries.RECIPE_SERIALIZERS, ZombiePlague2Mod.MODID);
    public static final RegistryObject<RecipeSerializer<?>> WEAPON_REPAIR =
            REGISTRY.register("weapon_repair", () -> new SimpleCraftingRecipeSerializer<>(WeaponRepairRecipe::new));
    public static final RegistryObject<RecipeSerializer<?>> LUBRICANT_GUN =
            REGISTRY.register("lubricant_gun", () -> new SimpleCraftingRecipeSerializer<>(LubricantGunRecipe::new));

    private ZpRecipes() {
    }
}
