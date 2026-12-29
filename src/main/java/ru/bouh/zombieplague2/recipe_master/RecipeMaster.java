package ru.bouh.zombieplague2.recipe_master;

import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.core.NonNullList;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.AbstractCookingRecipe;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.ShapedRecipe;
import net.minecraft.world.item.crafting.ShapelessRecipe;
import net.minecraft.world.level.Level;
import ru.bouh.zombieplague2.config.ZpConfig;
import ru.bouh.zombieplague2.player.skills.Skill;
import ru.bouh.zombieplague2.player.skills.SkillManager;

/**
 * 1.7.10 ru.BouH_.recipe_master.RecipeMaster: a map of recipe results to their ingredient
 * containers (shaped, shapeless, furnace) that feeds the recipe screen, plus the "special"
 * recipes gated by skills (SpecialRecipePair).
 *
 * <p>1.20.1 rewrite: the map is built from the server-synced RecipeManager (both sides have the
 * same recipes after login) instead of the 1.7.10 CraftingManager list, so formIfNeeded(level)
 * can be called lazily whenever the recipe screen or the gating logic asks. The three container
 * classes and RecipeInfo are nested here to keep the package small. Special recipe registration
 * (CommonProxy special recipes of 1.7.10) and the crafting grid hook (ContainerPlayerNew /
 * ContainerWorkbenchNew) are not wired yet, so isRecipeOpened always returns true.
 */
public final class RecipeMaster {
    public static final RecipeMaster instance = new RecipeMaster();

    private final Map<ItemStack, RecipeInfo> listMap = new LinkedHashMap<>();
    private final Map<ItemStack, SpecialRecipePair> specialMap = new LinkedHashMap<>();
    private RecipeManager formedFrom;

    private RecipeMaster() {
    }

    /** Builds the map from the level's RecipeManager once (or when the manager instance changes). */
    public void formIfNeeded(Level level) {
        if (level == null) {
            return;
        }
        RecipeManager manager = level.getRecipeManager();
        if (this.formedFrom == manager) {
            return;
        }
        this.formedFrom = manager;
        this.listMap.clear();
        var access = level.registryAccess();
        for (CraftingRecipe recipe : manager.getAllRecipesFor(net.minecraft.world.item.crafting.RecipeType.CRAFTING)) {
            ItemStack result = recipe.getResultItem(access);
            if (result.isEmpty()) {
                continue;
            }
            ARecipeContainer container = null;
            if (recipe instanceof ShapedRecipe shaped) {
                container = new CommonRecipeContainer(firstItems(shaped.getIngredients()), result.getCount(),
                        shaped.getWidth(), shaped.getHeight());
            } else if (recipe instanceof ShapelessRecipe shapeless) {
                container = new ShapelessRecipeContainer(firstItems(shapeless.getIngredients()), result.getCount());
            } else if (recipe.getId() != null && !recipe.isSpecial()) {
                // 1.20.1 custom crafting recipes that are neither shaped nor shapeless
                container = new ShapelessRecipeContainer(firstItems(recipe.getIngredients()), result.getCount());
            }
            if (container != null) {
                this.addToListMap(result.copy(), container);
            }
        }
        for (AbstractCookingRecipe recipe : manager.getAllRecipesFor(net.minecraft.world.item.crafting.RecipeType.SMELTING)) {
            ItemStack result = recipe.getResultItem(access);
            if (result.isEmpty()) {
                continue;
            }
            ArrayList<ItemStack> items = firstItems(recipe.getIngredients());
            this.addToListMap(result.copy(), new FurnaceRecipeContainer(items, result.getCount()));
        }
    }

    private static ArrayList<ItemStack> firstItems(NonNullList<Ingredient> ingredients) {
        ArrayList<ItemStack> list = new ArrayList<>();
        for (Ingredient ingredient : ingredients) {
            ItemStack[] stacks = ingredient.getItems();
            list.add(stacks.length == 0 ? ItemStack.EMPTY : stacks[0].copy());
        }
        return list;
    }

    private static ArrayList<ItemStack> firstItems(List<Ingredient> ingredients) {
        ArrayList<ItemStack> list = new ArrayList<>();
        for (Ingredient ingredient : ingredients) {
            ItemStack[] stacks = ingredient.getItems();
            list.add(stacks.length == 0 ? ItemStack.EMPTY : stacks[0].copy());
        }
        return list;
    }

    private void addToListMap(ItemStack result, ARecipeContainer container) {
        ItemStack existing = this.checkItemInCollection(result, this.listMap.keySet());
        if (existing == null) {
            this.listMap.put(result, new RecipeInfo(container));
        } else if (!this.specialMap.containsKey(result)) {
            this.listMap.get(existing).getiRecipeContainerList().add(container);
        } else {
            ItemStack match = this.findMatchSpecialRecipe(result, this.specialMap.get(result));
            if (match != null) {
                this.listMap.get(match).getiRecipeContainerList().add(container);
            } else {
                this.listMap.put(result, new RecipeInfo(container));
            }
        }
    }

    private ItemStack findMatchSpecialRecipe(ItemStack result, SpecialRecipePair pair) {
        for (ItemStack key : this.listMap.keySet()) {
            if (this.checkItems(result, key) && this.specialMap.get(key) != null
                    && this.specialMap.get(key).equalsTo(pair)) {
                return key;
            }
        }
        return null;
    }

    /** 1.7.10 isRecipeOpened: special recipes need the skill level when skills crafts are enabled. */
    public boolean isRecipeOpened(net.minecraft.world.entity.player.Player player, ItemStack result) {
        if (player == null || result == null || !this.specialMap.containsKey(result)) {
            return true;
        }
        if (!ZpConfig.skillsSystemCrafts) {
            return true;
        }
        SpecialRecipePair pair = this.specialMap.get(result);
        return SkillManager.instance.checkSkill(player, pair.getSkillZp(), pair.getLvl());
    }

    /** 1.7.10 checkNewRecipes(skill, lvl): 0, 1 or 2 (2 means "new recipes learned"). */
    public int checkNewRecipes(Skill skill, int lvl) {
        int i = 0;
        for (SpecialRecipePair pair : this.specialMap.values()) {
            if (skill == pair.getSkillZp() && pair.lvl == lvl) {
                if (++i == 2) {
                    return i;
                }
            }
        }
        return i;
    }

    public void addSpecialRecipe(ItemStack result, SpecialRecipePair pair) {
        this.specialMap.put(result, pair);
    }

    public void addSpecialInMap(ItemStack result, SpecialRecipePair pair) {
        this.specialMap.put(result, pair);
    }

    public ItemStack checkItemInCollection(ItemStack stack, Collection<ItemStack> stacks) {
        for (ItemStack other : stacks) {
            if (this.checkItems(stack, other)) {
                return other;
            }
        }
        return null;
    }

    private boolean checkItems(ItemStack a, ItemStack b) {
        return !a.isEmpty() && !b.isEmpty() && a.is(b.getItem());
    }

    public Map<ItemStack, RecipeInfo> getListMap() {
        return this.listMap;
    }

    public Map<ItemStack, SpecialRecipePair> getSpecialMap() {
        return this.specialMap;
    }

    public boolean isSpecial(ItemStack result) {
        return this.specialMap.containsKey(result);
    }

    public enum RecipeType {
        SHAPED, SHAPELESS, FURNACE
    }

    public static class RecipeInfo {
        private final List<ARecipeContainer> containers = new ArrayList<>();

        public RecipeInfo(ARecipeContainer container) {
            this.containers.add(container);
        }

        public List<ARecipeContainer> getiRecipeContainerList() {
            return this.containers;
        }

        public int getPages() {
            return this.containers.size();
        }
    }

    public abstract static class ARecipeContainer {
        private final ArrayList<ItemStack> itemList;
        private final int stackSize;

        protected ARecipeContainer(ArrayList<ItemStack> itemList, int stackSize) {
            this.itemList = itemList;
            this.stackSize = stackSize;
        }

        public int getStackSize() {
            return this.stackSize;
        }

        public abstract RecipeType getType();

        public ArrayList<ItemStack> getArrayList() {
            return this.itemList;
        }
    }

    public static class CommonRecipeContainer extends ARecipeContainer {
        private final int width;
        private final int height;

        public CommonRecipeContainer(ArrayList<ItemStack> itemList, int stackSize, int width, int height) {
            super(itemList, stackSize);
            this.width = width;
            this.height = height;
        }

        public int getWidth() {
            return this.width;
        }

        public int getHeight() {
            return this.height;
        }

        @Override
        public RecipeType getType() {
            return RecipeType.SHAPED;
        }
    }

    public static class ShapelessRecipeContainer extends ARecipeContainer {
        public ShapelessRecipeContainer(ArrayList<ItemStack> itemList, int stackSize) {
            super(itemList, stackSize);
        }

        @Override
        public RecipeType getType() {
            return RecipeType.SHAPELESS;
        }
    }

    public static class FurnaceRecipeContainer extends ARecipeContainer {
        public FurnaceRecipeContainer(ArrayList<ItemStack> itemList, int stackSize) {
            super(itemList, stackSize);
        }

        @Override
        public RecipeType getType() {
            return RecipeType.FURNACE;
        }
    }

    public static class SpecialRecipePair {
        private final Skill skillZp;
        private final int lvl;

        public SpecialRecipePair(Skill skillZp, int lvl) {
            this.skillZp = skillZp;
            this.lvl = lvl;
        }

        public Skill getSkillZp() {
            return this.skillZp;
        }

        public int getLvl() {
            return this.lvl;
        }

        public boolean equalsTo(SpecialRecipePair pair) {
            return pair.lvl == this.lvl && this.skillZp == pair.skillZp;
        }
    }
}
