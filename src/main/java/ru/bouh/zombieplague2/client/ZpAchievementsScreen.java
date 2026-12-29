package ru.bouh.zombieplague2.client;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import ru.bouh.zombieplague2.achievements.AchievementManager;
import ru.bouh.zombieplague2.achievements.AchievementZp;
import ru.bouh.zombieplague2.achievements.TierEnum;

/**
 * 1.7.10 ru.BouH_.achievements.gui.GuiAchievementsZp: scrollable list of the 31 achievements with
 * tier colours, completed mark, secret masking (*** + grey description + emerald icon) and
 * locked icons. Notes: locked icons are drawn with the normal item icon (the 1.7.10 black
 * silhouette renderIconBlack is approximated); the Done button closed to GuiInGameMenuZp, the
 * port has no custom pause screen yet so it closes the screen.
 */
@OnlyIn(Dist.CLIENT)
public class ZpAchievementsScreen extends Screen {
    private static final int ROW_HEIGHT = 48;
    private static final int LIST_TOP = 32;
    private final Screen parent;
    private final List<AchievementZp> achievementList = new ArrayList<>();
    private int scroll;

    public ZpAchievementsScreen(Screen parent) {
        super(Component.translatable("achievement.zp.menuTitle"));
        this.parent = parent;
        this.achievementList.addAll(AchievementManager.instance.getAchievementZpList());
    }

    @Override
    public void onClose() {
        // 1.7.10 GuiAchievementsZp: closes back to the screen it was opened from.
        this.minecraft.setScreen(this.parent);
    }

    @Override
    protected void init() {
        this.addRenderableWidget(Button.builder(Component.translatable("gui.done"), button -> this.onClose())
                .bounds(this.width / 2 - 100, this.height - 38, 200, 20).build());
    }

    private int contentHeight() {
        return this.achievementList.size() * ROW_HEIGHT;
    }

    private int viewHeight() {
        return Math.max(1, this.height - 64 - LIST_TOP);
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
        int listBottom = this.height - 64;
        graphics.enableScissor(0, LIST_TOP, this.width, listBottom);
        LocalPlayer player = Minecraft.getInstance().player;
        for (int i = 0; i < this.achievementList.size(); i++) {
            int rowY = LIST_TOP - this.scroll + i * ROW_HEIGHT;
            if (rowY + ROW_HEIGHT < LIST_TOP || rowY > listBottom) {
                continue;
            }
            this.renderRow(graphics, player, i, rowY);
        }
        graphics.disableScissor();
        graphics.drawCenteredString(this.font, Component.translatable("achievement.zp.menuTitle"),
                this.width / 2, 16, 16777215);
        int done = AchievementManager.instance.calcAchievements(player);
        String progress = Component.translatable("achievement.zp.percent").getString() + " "
                + done + "/" + AchievementManager.instance.getAchievementZpList().size();
        graphics.drawString(this.font, progress,
                this.width / 2 - this.font.width(progress) / 2, this.height - 56, 14613187, true);
        super.render(graphics, mouseX, mouseY, partialTicks);
    }

    private void renderRow(GuiGraphics graphics, LocalPlayer player, int index, int rowY) {
        AchievementZp achievement = this.achievementList.get(index);
        if (index != this.achievementList.size() - 1) {
            graphics.fill(this.width / 2 - 98, rowY + 41, this.width / 2 + 98, rowY + 42, 0xFFE6E6E6);
        }
        if (player == null) {
            return;
        }
        boolean done = AchievementManager.instance.isAchievementActivated(achievement, player);
        boolean secret = !done && achievement.getLvlEnum() == TierEnum.LVL_SECRET;
        Component name = secret ? Component.literal("***").withStyle(ChatFormatting.GRAY)
                : Component.translatable(achievement.getUnlocalizedName());
        if (done) {
            name = name.copy().append(Component.literal(" [")
                    .append(Component.translatable("achievement.zp.completed")).append("]")
                    .withStyle(ChatFormatting.GREEN));
        }
        graphics.drawString(this.font, name, this.width / 2 - 116, rowY,
                achievement.getLvlEnum().getColorCode(), true);
        Component description = secret ? Component.translatable("achievement.zp.secret")
                : Component.translatable(achievement.getUnlocalizedDescription());
        graphics.drawString(this.font, description, this.width / 2 - 90, rowY + 18,
                secret ? 5855577 : (!done ? 10066329 : 16777215), true);
        graphics.blit(ZpNotificationHud.COMPONENT, this.width / 2 - 118, rowY + 10, 26, 202, 26, 26);
        ItemStack stack = new ItemStack(secret ? Items.EMERALD : (achievement.getLogo() == null ? Items.BARRIER : achievement.getLogo()));
        graphics.renderItem(stack, this.width / 2 - 113, rowY + 15);
    }
}
