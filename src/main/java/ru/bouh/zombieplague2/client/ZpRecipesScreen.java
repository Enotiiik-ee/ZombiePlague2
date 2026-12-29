package ru.bouh.zombieplague2.client;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import ru.bouh.zombieplague2.recipe_master.RecipeMaster;

/**
 * 1.7.10 ru.BouH_.recipe_master.gui.GuiContainerRecipes: recipe browser opened from the pause
 * menu button, the survival inventory recipes icon and the skills screen "Special Recipes"
 * button (special = true shows only skill-gated recipes). This port keeps the layout simple:
 * sorted result list with previous/next buttons, page buttons when a result has several
 * variants, the 3x3 / shapeless / furnace ingredient display and the Done button.
 */
@OnlyIn(Dist.CLIENT)
public class ZpRecipesScreen extends Screen {
    private final Screen parent;
    private final boolean special;
    private final List<ItemStack> keys = new ArrayList<>();
    private int index;
    private int page;

    public ZpRecipesScreen(Screen parent, boolean special) {
        super(Component.translatable(special ? "recipes.zp.menuTitle.special" : "recipes.zp.menuTitle"));
        this.parent = parent;
        this.special = special;
    }

    @Override
    protected void init() {
        RecipeMaster.instance.formIfNeeded(this.minecraft != null ? this.minecraft.level : null);
        this.keys.clear();
        for (ItemStack stack : RecipeMaster.instance.getListMap().keySet()) {
            if (!this.special || RecipeMaster.instance.isSpecial(stack)) {
                this.keys.add(stack);
            }
        }
        this.keys.sort(Comparator.comparing(s -> s.getHoverName().getString()));
        this.index = Mth.clamp(this.index, 0, Math.max(0, this.keys.size() - 1));
        this.rebuildButtons();
    }

    private void rebuildButtons() {
        this.clearWidgets();
        int cx = this.width / 2;
        int last = Math.max(0, this.keys.size() - 1);
        this.addRenderableWidget(Button.builder(Component.literal("<<"), b -> {
            this.index = Math.max(0, this.index - 9);
            this.page = 0;
            this.rebuildButtons();
        }).bounds(cx - 150, this.height / 2 - 60, 24, 20).build());
        this.addRenderableWidget(Button.builder(Component.literal("<"), b -> {
            this.index = Math.max(0, this.index - 1);
            this.page = 0;
            this.rebuildButtons();
        }).bounds(cx - 150, this.height / 2 - 36, 24, 20).build());
        this.addRenderableWidget(Button.builder(Component.literal(">"), b -> {
            this.index = Math.min(last, this.index + 1);
            this.page = 0;
            this.rebuildButtons();
        }).bounds(cx - 150, this.height / 2 - 12, 24, 20).build());
        this.addRenderableWidget(Button.builder(Component.literal(">>"), b -> {
            this.index = Math.min(last, this.index + 9);
            this.page = 0;
            this.rebuildButtons();
        }).bounds(cx - 150, this.height / 2 + 12, 24, 20).build());
        int pages = this.pages();
        if (pages > 1) {
            this.addRenderableWidget(Button.builder(Component.literal("P<"), b -> {
                this.page = Math.max(0, this.page - 1);
                this.rebuildButtons();
            }).bounds(cx - 50, this.height / 2 + 70, 40, 20).build());
            this.addRenderableWidget(Button.builder(Component.literal("P>"), b -> {
                this.page = Math.min(pages - 1, this.page + 1);
                this.rebuildButtons();
            }).bounds(cx + 10, this.height / 2 + 70, 40, 20).build());
        }
        this.addRenderableWidget(Button.builder(Component.translatable("gui.done"), b -> this.onClose())
                .bounds(cx - 50, this.height - 28, 100, 20).build());
    }

    private int pages() {
        if (this.keys.isEmpty()) {
            return 0;
        }
        RecipeMaster.RecipeInfo info = RecipeMaster.instance.getListMap().get(this.keys.get(this.index));
        return info == null ? 0 : info.getPages();
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTicks) {
        this.renderBackground(graphics);
        super.render(graphics, mouseX, mouseY, partialTicks);
        int cx = this.width / 2;
        int cy = this.height / 2;
        graphics.drawCenteredString(this.font, this.getTitle(), cx, 16, 0xFFFFFF);
        if (this.keys.isEmpty()) {
            graphics.drawCenteredString(this.font, Component.literal("-"), cx, cy, 0xAAAAAA);
            return;
        }
        ItemStack result = this.keys.get(this.index);
        RecipeMaster.RecipeInfo info = RecipeMaster.instance.getListMap().get(result);
        if (info == null || info.getPages() == 0) {
            return;
        }
        int page = Math.min(this.page, info.getPages() - 1);
        RecipeMaster.ARecipeContainer container = info.getiRecipeContainerList().get(page);
        graphics.renderItem(result, cx - 8, cy - 64);
        graphics.renderItemDecorations(this.font, result, cx - 8, cy - 64);
        ArrayList<ItemStack> items = container.getArrayList();
        if (container instanceof RecipeMaster.CommonRecipeContainer shaped) {
            int w = shaped.getWidth();
            int h = shaped.getHeight();
            int ox = cx - 36 - (3 - w) * 9;
            int oy = cy - 34;
            for (int r = 0; r < h; r++) {
                for (int c = 0; c < w; c++) {
                    int k = r * w + c;
                    if (k < items.size() && !items.get(k).isEmpty()) {
                        int x = ox + c * 18;
                        int y = oy + r * 18;
                        graphics.renderItem(items.get(k), x, y);
                        graphics.renderItemDecorations(this.font, items.get(k), x, y);
                    }
                }
            }
        } else if (container instanceof RecipeMaster.FurnaceRecipeContainer) {
            if (!items.isEmpty() && !items.get(0).isEmpty()) {
                graphics.renderItem(items.get(0), cx - 54, cy - 10);
                graphics.renderItemDecorations(this.font, items.get(0), cx - 54, cy - 10);
            }
            graphics.drawString(this.font, "->", cx - 20, cy - 4, 0xFFFFFF, false);
            graphics.renderItem(result, cx + 12, cy - 10);
            graphics.renderItemDecorations(this.font, result, cx + 12, cy - 10);
        } else {
            for (int k = 0; k < Math.min(items.size(), 9); k++) {
                ItemStack stack = items.get(k);
                if (stack.isEmpty()) {
                    continue;
                }
                int x = cx - 36 + (k % 3) * 18;
                int y = cy - 36 + (k / 3) * 18;
                graphics.renderItem(stack, x, y);
                graphics.renderItemDecorations(this.font, stack, x, y);
            }
        }
        graphics.drawString(this.font, (this.index + 1) + "/" + this.keys.size() + "  ["
                + (page + 1) + "/" + info.getPages() + "]", cx + 56, cy - 64, 0xFFFFFF, false);
    }

    @Override
    public void onClose() {
        this.minecraft.setScreen(this.parent);
    }
}
