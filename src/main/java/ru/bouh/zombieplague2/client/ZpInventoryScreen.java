package ru.bouh.zombieplague2.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import ru.bouh.zombieplague2.utils.SoundUtils;

/**
 * 1.7.10 ru.BouH_.inventory.PlayerGui: the survival inventory with icon buttons in the top-right
 * corner. The skills icon (c_sel_3 / c_sel_4) opens the skills screen. The recipes icon
 * (c_sel_1 / c_sel_2) is drawn as in 1.7.10 but its screen (GuiContainerRecipes) is not ported
 * yet (RecipeMaster is missing), so clicking it does nothing for now.
 * <p>1.20.1 layout: the 1.7.10 spots (leftPos+85/109, topPos+64) now collide with the vanilla
 * offhand slot (77,62) and the recipe-book button (leftPos+104, topPos+61), so the icons are
 * moved to the free band to the right of the recipe button / below the craft grid
 * (leftPos+126/150, topPos+56).
 */
@OnlyIn(Dist.CLIENT)
public class ZpInventoryScreen extends InventoryScreen {
    private static final ResourceLocation T1 = new ResourceLocation("zombieplague2", "textures/gui/c_sel_1.png");
    private static final ResourceLocation T2 = new ResourceLocation("zombieplague2", "textures/gui/c_sel_2.png");
    private static final ResourceLocation T3 = new ResourceLocation("zombieplague2", "textures/gui/c_sel_3.png");
    private static final ResourceLocation T4 = new ResourceLocation("zombieplague2", "textures/gui/c_sel_4.png");
    private boolean selectedRecipes;
    private boolean selectedSkills;

    public ZpInventoryScreen(Player player) {
        super(player);
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTicks) {
        super.render(graphics, mouseX, mouseY, partialTicks);
        int x = this.leftPos + 126;
        int y = this.topPos + 56;
        int x2 = x + 24;
        this.selectedRecipes = mouseX >= x && mouseX <= x + 16 && mouseY >= y && mouseY <= y + 16;
        this.selectedSkills = mouseX >= x2 && mouseX <= x2 + 16 && mouseY >= y && mouseY <= y + 16;
        graphics.blit(this.selectedRecipes ? T2 : T1, x, y, 0, 0, 16, 16, 16, 16);
        graphics.blit(this.selectedSkills ? T4 : T3, x2, y, 0, 0, 16, 16, 16, 16);
        if (this.selectedRecipes) {
            graphics.drawString(this.font, Component.translatable("recipes.zp.menuTitle"),
                    mouseX, mouseY + 14, 65280, false);
        }
        if (this.selectedSkills) {
            graphics.drawString(this.font, Component.translatable("skill.zp.menuTitle"),
                    mouseX, mouseY + 14, 16711680, false);
        }
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        boolean result = super.mouseClicked(mouseX, mouseY, button);
        if (button == 0) {
            if (this.selectedRecipes) {
                Minecraft.getInstance().setScreen(new ZpRecipesScreen(this, false));
                SoundUtils.playMonoSound("zombieplague2:select");
                return true;
            }
            if (this.selectedSkills) {
                Minecraft.getInstance().setScreen(new ZpSkillsScreen(this));
                SoundUtils.playMonoSound("zombieplague2:select");
                return true;
            }
        }
        return result;
    }
}
