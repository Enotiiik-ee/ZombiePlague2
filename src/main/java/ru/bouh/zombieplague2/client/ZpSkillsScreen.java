package ru.bouh.zombieplague2.client;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import ru.bouh.zombieplague2.player.PlayerMiscData;
import ru.bouh.zombieplague2.player.skills.Skill;
import ru.bouh.zombieplague2.player.skills.SkillManager;

/**
 * 1.7.10 ru.BouH_.skills.gui.GuiSkillsZp: scrollable list of the six skills with their level,
 * per-level bonus description and the two progress bars (level fill + current progress).
 * Notes: the reference "Special Recipes" button (GuiContainerRecipes) is not ported yet
 * (RecipeMaster is missing); the Done button closes back to the screen this screen was opened
 * from (inventory icon / pause menu), as the 1.7.10 parent chain did.
 */
@OnlyIn(Dist.CLIENT)
public class ZpSkillsScreen extends Screen {
    private static final int ROW_HEIGHT = 48;
    private static final int LIST_TOP = 32;
    private final Screen parent;
    private final List<Skill> skillList = new ArrayList<>();
    private int scroll;

    public ZpSkillsScreen(Screen parent) {
        super(Component.translatable("skill.zp.menuTitle"));
        this.parent = parent;
        this.skillList.addAll(SkillManager.instance.getSkillZpList());
    }

    @Override
    public void onClose() {
        // 1.7.10 GuiSkillsZp: closes back to the screen it was opened from.
        this.minecraft.setScreen(this.parent);
    }

    @Override
    protected void init() {
        this.addRenderableWidget(Button.builder(
                        Component.translatable("recipes.zp.menuTitle.special"),
                        button -> Minecraft.getInstance().setScreen(new ZpRecipesScreen(this, true)))
                .bounds(this.width / 2 - 100, this.height - 50, 200, 20).build());
        this.addRenderableWidget(Button.builder(Component.translatable("gui.done"), button -> this.onClose())
                .bounds(this.width / 2 - 100, this.height - 28, 200, 20).build());
    }

    private int contentHeight() {
        return this.skillList.size() * ROW_HEIGHT;
    }

    private int viewHeight() {
        return Math.max(1, this.height - 52 - LIST_TOP);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double delta) {
        int maxScroll = Math.max(0, this.contentHeight() - this.viewHeight());
        this.scroll = Mth.clamp(this.scroll - (int) Math.round(delta * ROW_HEIGHT), 0, maxScroll);
        return true;
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTicks) {
        this.renderBackground(graphics);
        int listBottom = this.height - 52;
        graphics.enableScissor(0, LIST_TOP, this.width, listBottom);
        LocalPlayer player = Minecraft.getInstance().player;
        for (int i = 0; i < this.skillList.size(); i++) {
            int rowY = LIST_TOP - this.scroll + i * ROW_HEIGHT;
            if (rowY + ROW_HEIGHT < LIST_TOP || rowY > listBottom) {
                continue;
            }
            this.renderRow(graphics, player, i, rowY);
        }
        graphics.disableScissor();
        graphics.drawCenteredString(this.font, Component.translatable("skill.zp.menuTitle"),
                this.width / 2, 16, 16777215);
        super.render(graphics, mouseX, mouseY, partialTicks);
    }

    private void renderRow(GuiGraphics graphics, LocalPlayer player, int index, int rowY) {
        Skill skill = this.skillList.get(index);
        if (index != this.skillList.size() - 1) {
            // 1.7.10 drawBorders at (width/2 + 98, y + 41): 1 px line, colour 0.9F grey.
            graphics.fill(this.width / 2 - 98, rowY + 41, this.width / 2 + 98, rowY + 42, 0xFFE6E6E6);
        }
        if (player == null) {
            return;
        }
        int points = SkillManager.instance.getSkillPoints(skill, player);
        boolean max = SkillManager.instance.isMaxSkill(skill, player);
        graphics.drawString(this.font, Component.translatable(skill.translationKey()),
                this.width / 2 - 116, rowY, max ? 11167223 : 11665305, true);
        graphics.drawString(this.font, points + "/" + SkillManager.instance.max,
                this.width / 2 - 86, rowY + 12, 16777215, true);
        int percentage = SkillManager.instance.getSkillPercentage(player, skill);
        if (percentage != 0) {
            graphics.drawString(this.font,
                    Component.translatable(skill.descriptionKey()).getString() + " +" + percentage + "%",
                    this.width / 2 - 86, rowY + 28, 65280, true);
        }
        float f1 = (float) points / SkillManager.instance.max;
        float f0 = PlayerMiscData.getPlayerData(player).getSkillProgressProfiler().getProgress(skill);
        float f2 = max ? 1.0F : f0;
        int barX = this.width / 2 - 86;
        graphics.blit(ZpNotificationHud.COMPONENT, barX, rowY + 22, 0, 0, 100, 3);
        graphics.blit(ZpNotificationHud.COMPONENT, barX, rowY + 22, 0, 3, (int) (100.0F * f1), 3);
        graphics.blit(ZpNotificationHud.COMPONENT, barX, rowY + 25, 0, 6, 100, 1);
        if (f2 < 0.0F) {
            graphics.blit(ZpNotificationHud.COMPONENT, barX, rowY + 25, 0, 8, (int) (100.0F * Math.abs(f2)), 1);
        } else {
            graphics.blit(ZpNotificationHud.COMPONENT, barX, rowY + 25, 0, 7, (int) (100.0F * f2), 1);
        }
        graphics.blit(ZpNotificationHud.COMPONENT, this.width / 2 - 118, rowY + 10, 26, 202, 26, 26);
        if (skill.getLogo() != null) {
            graphics.renderItem(new ItemStack(skill.getLogo()), this.width / 2 - 113, rowY + 15);
        }
    }
}
