package ru.bouh.zombieplague2.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.PauseScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.network.chat.Component;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ScreenEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import ru.bouh.zombieplague2.ZombiePlague2Mod;

/**
 * 1.7.10 RenderManager.onGui + GuiInGameMenuZp:
 * - survival inventory (InventoryScreen) -> ZpInventoryScreen (PlayerGui with the skill icon);
 * - pause menu gets the left-side buttons Achievements and Skills, enabled by the flags sent in
 *   PacketAchSkillData (the Recipes button needs the unported RecipeMaster screen and is omitted).
 */
@Mod.EventBusSubscriber(modid = ZombiePlague2Mod.MODID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class ZpClientScreens {
    private ZpClientScreens() {
    }

    @SubscribeEvent
    public static void onScreenOpening(ScreenEvent.Opening event) {
        if (event.getNewScreen() != null
                && event.getNewScreen().getClass() == InventoryScreen.class
                && Minecraft.getInstance().player != null) {
            event.setNewScreen(new ZpInventoryScreen(Minecraft.getInstance().player));
        }
    }

    @SubscribeEvent
    public static void onScreenInit(ScreenEvent.Init.Post event) {
        if (!(event.getScreen() instanceof PauseScreen pause)) {
            return;
        }
        // 1.7.10 GuiInGameMenuZp: each button opens its screen with the pause menu as the parent,
        // so closing the child returns to the pause menu.
        Button achievements = Button.builder(
                        Component.translatable("achievement.zp.menuTitle"),
                        button -> Minecraft.getInstance().setScreen(new ZpAchievementsScreen(pause)))
                .bounds(4, 4, 98, 20).build();
        achievements.active = ZpClientSkillState.achievementsEnabled;
        event.addListener(achievements);
        Button skills = Button.builder(
                        Component.translatable("skill.zp.menuTitle"),
                        button -> Minecraft.getInstance().setScreen(new ZpSkillsScreen(pause)))
                .bounds(4, 26, 98, 20).build();
        skills.active = ZpClientSkillState.skillsProgression;
        event.addListener(skills);
        Button recipes = Button.builder(
                        Component.translatable("recipes.zp.menuTitle"),
                        button -> Minecraft.getInstance().setScreen(new ZpRecipesScreen(pause, false)))
                .bounds(4, 48, 98, 20).build();
        event.addListener(recipes);
        Button zpmOptions = Button.builder(
                        Component.translatable("zpm.options.title"),
                        button -> Minecraft.getInstance().setScreen(new ZpSettingsScreens.Menu(pause)))
                .bounds(4, 70, 98, 20).build();
        event.addListener(zpmOptions);
    }
}
