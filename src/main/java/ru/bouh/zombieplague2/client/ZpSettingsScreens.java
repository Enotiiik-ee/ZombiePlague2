package ru.bouh.zombieplague2.client;

import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.OptionsScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import ru.bouh.zombieplague2.options.ZpSettings;

/**
 * 1.7.10 options GUI of the mod: GuiMenuOptionsZp (menu: vanilla options, ZPM settings,
 * crosshair settings, Done), GuiOptionsZp (14 yes/no toggles + Optimization screen + Done),
 * GuiCrosshairOptionsZp (dot, length, distance, dynamic strength, R/G/B colour sliders,
 * crossEffect + live preview), GuiOptimizationOptionsZp (fancy grass/leaves, low particles,
 * chest/entity/item render distance sliders). Every change is written to optionsZpm.txt at once
 * (reference saved on screen close). Settings are toggled / slide directly on the ZpSettings
 * static fields. "options.title" opens the vanilla 1.20.1 OptionsScreen (1.7.10 GuiOptionsNew).
 */
@OnlyIn(Dist.CLIENT)
public final class ZpSettingsScreens {
    private ZpSettingsScreens() {
    }

    private static Component yesNo(boolean value) {
        return Component.translatable(value ? "gui.yes" : "gui.no");
    }

    private static Button toggle(int x, int y, int w, int h, String key, BooleanSupplier get, Consumer<Boolean> set) {
        Button button = Button.builder(Component.empty(), b -> {
                    boolean next = !get.getAsBoolean();
                    set.accept(next);
                    b.setMessage(Component.translatable(key).append(": ").append(yesNo(next)));
                    ZpSettings.save(Minecraft.getInstance().gameDirectory);
                })
                .bounds(x, y, w, h).build();
        button.setMessage(Component.translatable(key).append(": ").append(yesNo(get.getAsBoolean())));
        return button;
    }

    private static class ZpSlider extends AbstractSliderButton {
        private final String key;
        private final double min;
        private final double max;
        private final double step;
        private final Consumer<Double> setter;
        private final float displayCast;
        private double current;

        ZpSlider(int x, int y, int w, String key, double value, double min, double max, double step,
                 Consumer<Double> setter, float displayCast) {
            super(x, y, w, 20, Component.empty(), Mth.clamp((value - min) / (max - min), 0.0, 1.0));
            this.key = key;
            this.min = min;
            this.max = max;
            this.step = step;
            this.setter = setter;
            this.displayCast = displayCast;
            this.current = value;
            this.updateMessage();
        }

        @Override
        protected void updateMessage() {
            this.setMessage(Component.translatable(this.key).append(": ")
                    .append(Component.literal(String.format("%.2f", this.current * this.displayCast))));
        }

        @Override
        protected void applyValue() {
            double value = this.min + (this.max - this.min) * this.value;
            if (this.step > 0.0) {
                value = Math.round(value / this.step) * this.step;
            }
            value = Mth.clamp(value, this.min, this.max);
            this.current = value;
            this.setter.accept(value);
            this.updateMessage();
            ZpSettings.save(Minecraft.getInstance().gameDirectory);
        }
    }

    /** 1.7.10 GuiMenuOptionsZp. */
    public static class Menu extends Screen {
        private final Screen parent;

        public Menu(Screen parent) {
            super(Component.translatable("zpm.options.title"));
            this.parent = parent;
        }

        @Override
        protected void init() {
            int x = this.width / 2 - 75;
            int y = this.height / 6;
            this.addRenderableWidget(Button.builder(Component.translatable("options.title"), b ->
                            this.minecraft.setScreen(new OptionsScreen(this, this.minecraft.options)))
                    .bounds(x, y + 16, 150, 20).build());
            this.addRenderableWidget(Button.builder(Component.translatable("zpm.options.title"), b ->
                            this.minecraft.setScreen(new Options(this)))
                    .bounds(x, y + 40, 150, 20).build());
            this.addRenderableWidget(Button.builder(Component.translatable("zpm.options.crossSettings"), b ->
                            this.minecraft.setScreen(new Crosshair(this)))
                    .bounds(x, y + 64, 150, 20).build());
            this.addRenderableWidget(Button.builder(Component.translatable("gui.done"), b -> this.onClose())
                    .bounds(this.width / 2 - 100, y + 160, 200, 20).build());
        }

        @Override
        public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTicks) {
            this.renderBackground(graphics);
            super.render(graphics, mouseX, mouseY, partialTicks);
            graphics.drawCenteredString(this.font, Component.translatable("options.title"),
                    this.width / 2, 15, 0xFFFFFF);
        }

        @Override
        public void onClose() {
            this.minecraft.setScreen(this.parent);
        }
    }

    /** 1.7.10 GuiOptionsZp. */
    public static class Options extends Screen {
        private final Screen parent;

        public Options(Screen parent) {
            super(Component.translatable("zpm.options.title"));
            this.parent = parent;
        }

        @Override
        protected void init() {
            int cx = this.width / 2;
            int y = this.height / 6;
            int[][] names = {{-155, 0}, {5, 0}, {-155, 1}, {5, 1}, {-155, 2}, {5, 2}, {-155, 3}, {5, 3},
                    {-155, 4}, {5, 4}, {-155, 5}, {5, 5}, {-155, 6}, {5, 6}};
            String[] keys = {"zpm.options.pickUp_F", "zpm.options.showPing", "zpm.options.fastFly", "zpm.options.fancyDrop",
                    "zpm.options.autoReload", "zpm.options.scaleCross", "zpm.options.strafes", "zpm.options.redScreen",
                    "zpm.options.progressBar", "zpm.options.selector", "zpm.options.notificationHud",
                    "zpm.options.notificationChat", "zpm.options.ambientVolume", "zpm.options.musicVolume"};
            BooleanSupplier[] getters = {() -> ZpSettings.pickUp_F, () -> ZpSettings.showPing, () -> ZpSettings.fastFly,
                    () -> ZpSettings.fancyDrop, () -> ZpSettings.autoReload, () -> ZpSettings.scaleCross, () -> ZpSettings.strafes,
                    () -> ZpSettings.redScreen, () -> ZpSettings.progressBar, () -> ZpSettings.selector,
                    () -> ZpSettings.notificationHud, () -> ZpSettings.notificationChat, () -> ZpSettings.ambientVolume,
                    () -> ZpSettings.musicVolume};
            Consumer<Boolean>[] setters = makeOptionsSetters();
            for (int i = 0; i < keys.length; i++) {
                this.addRenderableWidget(toggle(cx + names[i][0], y + names[i][1] * 24 - 8, 150, 20, keys[i], getters[i], setters[i]));
            }
            this.addRenderableWidget(Button.builder(Component.translatable("zpm.options.optimization.title"), b ->
                            this.minecraft.setScreen(new Optimization(this)))
                    .bounds(cx - 100, y + 168, 200, 20).build());
            this.addRenderableWidget(Button.builder(Component.translatable("gui.done"), b ->
                            this.minecraft.setScreen(this.parent))
                    .bounds(cx - 100, y + 190, 200, 20).build());
        }

        @SuppressWarnings("unchecked")
        private static Consumer<Boolean>[] makeOptionsSetters() {
            return new Consumer[]{
                    (Consumer<Boolean>) v -> ZpSettings.pickUp_F = v,
                    (Consumer<Boolean>) v -> ZpSettings.showPing = v,
                    (Consumer<Boolean>) v -> ZpSettings.fastFly = v,
                    (Consumer<Boolean>) v -> ZpSettings.fancyDrop = v,
                    (Consumer<Boolean>) v -> ZpSettings.autoReload = v,
                    (Consumer<Boolean>) v -> ZpSettings.scaleCross = v,
                    (Consumer<Boolean>) v -> ZpSettings.strafes = v,
                    (Consumer<Boolean>) v -> ZpSettings.redScreen = v,
                    (Consumer<Boolean>) v -> ZpSettings.progressBar = v,
                    (Consumer<Boolean>) v -> ZpSettings.selector = v,
                    (Consumer<Boolean>) v -> ZpSettings.notificationHud = v,
                    (Consumer<Boolean>) v -> ZpSettings.notificationChat = v,
                    (Consumer<Boolean>) v -> ZpSettings.ambientVolume = v,
                    (Consumer<Boolean>) v -> ZpSettings.musicVolume = v
            };
        }

        @Override
        public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTicks) {
            this.renderBackground(graphics);
            super.render(graphics, mouseX, mouseY, partialTicks);
            graphics.drawCenteredString(this.font, Component.translatable("zpm.options.title"),
                    this.width / 2, 15, 0xFFFFFF);
        }
    }

    /** 1.7.10 GuiCrosshairOptionsZp. */
    public static class Crosshair extends Screen {
        private final Screen parent;
        private int backgroundTimer;

        public Crosshair(Screen parent) {
            super(Component.translatable("zpm.options.title"));
            this.parent = parent;
        }

        @Override
        protected void init() {
            int cx = this.width / 2;
            int y = this.height / 6;
            this.addRenderableWidget(toggle(cx - 232, y + 16, 150, 20, "zpm.options.dot",
                    () -> ZpSettings.dot, v -> ZpSettings.dot = v));
            this.addRenderableWidget(new ZpSlider(cx - 232, y + 40, 150, "zpm.options.length",
                    ZpSettings.length, 0.0, 16.0, 1.0, v -> ZpSettings.length = v.floatValue(), 1.0F));
            this.addRenderableWidget(new ZpSlider(cx - 232, y + 64, 150, "zpm.options.distance",
                    ZpSettings.distance, 0.0, 20.0, 1.0, v -> ZpSettings.distance = v.floatValue(), 1.0F));
            this.addRenderableWidget(new ZpSlider(cx - 232, y + 88, 150, "zpm.options.dynamicStr",
                    ZpSettings.dynamicStr, 0.0, 3.0, 0.1, v -> ZpSettings.dynamicStr = v.floatValue(), 1.0F));
            this.addRenderableWidget(new ZpSlider(cx + 83, y + 16, 150, "zpm.options.crossRed",
                    ZpSettings.crossRed, 0.0, 1.0, 0.01, v -> ZpSettings.crossRed = v.floatValue(), 255.0F));
            this.addRenderableWidget(new ZpSlider(cx + 83, y + 40, 150, "zpm.options.crossGreen",
                    ZpSettings.crossGreen, 0.0, 1.0, 0.01, v -> ZpSettings.crossGreen = v.floatValue(), 255.0F));
            this.addRenderableWidget(new ZpSlider(cx + 83, y + 64, 150, "zpm.options.crossBlue",
                    ZpSettings.crossBlue, 0.0, 1.0, 0.01, v -> ZpSettings.crossBlue = v.floatValue(), 255.0F));
            this.addRenderableWidget(toggle(cx + 83, y + 88, 150, 20, "zpm.options.crossEffect",
                    () -> ZpSettings.crossEffect, v -> ZpSettings.crossEffect = v));
            this.addRenderableWidget(Button.builder(Component.translatable("gui.done"), b ->
                            this.minecraft.setScreen(this.parent))
                    .bounds(cx - 100, y + 190, 200, 20).build());
        }

        @Override
        public void tick() {
            this.backgroundTimer++;
        }

        private void drawTesting(GuiGraphics graphics) {
            float inaccuracyConst = Math.max((float) Math.sin(this.backgroundTimer * 0.15F) * 10.0F, 0.0F) * ZpSettings.dynamicStr;
            int color = 0xFF000000
                    | ((int) (ZpSettings.crossRed * 255.0F) << 16)
                    | ((int) (ZpSettings.crossGreen * 255.0F) << 8)
                    | (int) (ZpSettings.crossBlue * 255.0F);
            double cx = this.width / 2.0 + 85.0 - 85.0;
            double cy = this.height / 6.0 + 74.0;
            double l = ZpSettings.length;
            double d = ZpSettings.distance;
            if (ZpSettings.dot) {
                graphics.fill((int) cx, (int) cy, (int) cx + 1, (int) cy + 1, color);
            }
            drawLine(graphics, cx - l - d - inaccuracyConst, cy, cx - d - inaccuracyConst, cy + 1.0, color);
            drawLine(graphics, cx + 1.0 + d + inaccuracyConst, cy, cx + 1.0 + d + l + inaccuracyConst, cy + 1.0, color);
            drawLine(graphics, cx, cy - l - d - inaccuracyConst, cx + 1.0, cy - d - inaccuracyConst, color);
            drawLine(graphics, cx, cy + 1.0 + d + inaccuracyConst, cx + 1.0, cy + 1.0 + d + l + inaccuracyConst, color);
        }

        private static void drawLine(GuiGraphics graphics, double x, double y, double w, double h, int color) {
            int x1 = (int) Math.round(Math.min(x, w));
            int y1 = (int) Math.round(Math.min(y, h));
            int x2 = (int) Math.round(Math.max(x, w));
            int y2 = (int) Math.round(Math.max(y, h));
            if (x2 > x1 && y2 > y1) {
                graphics.fill(x1, y1, x2, y2, color);
            }
        }

        @Override
        public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTicks) {
            this.renderBackground(graphics);
            int x = this.width / 2 - 80;
            int y = this.height / 6 - 6;
            graphics.fill(x, y, x + 161, y + 160, 0xFF000000);
            graphics.fill(x + 1, y + 1, x + 160, y + 159, 0xFF2D2D2D);
            this.drawTesting(graphics);
            super.render(graphics, mouseX, mouseY, partialTicks);
            graphics.drawCenteredString(this.font, Component.translatable("zpm.options.title"),
                    this.width / 2, 15, 0xFFFFFF);
        }
    }

    /** 1.7.10 GuiOptimizationOptionsZp. */
    public static class Optimization extends Screen {
        private final Screen parent;

        public Optimization(Screen parent) {
            super(Component.translatable("zpm.options.optimization.title"));
            this.parent = parent;
        }

        @Override
        protected void init() {
            int cx = this.width / 2;
            int y = this.height / 6;
            this.addRenderableWidget(toggle(cx - 155, y - 8, 150, 20, "zpm.options.fancyGrass",
                    () -> ZpSettings.fancyGrass, v -> {
                        ZpSettings.fancyGrass = v;
                        reloadChunks();
                    }));
            this.addRenderableWidget(toggle(cx + 5, y - 8, 150, 20, "zpm.options.fancyLeaf",
                    () -> ZpSettings.fancyLeaf, v -> {
                        ZpSettings.fancyLeaf = v;
                        reloadChunks();
                    }));
            this.addRenderableWidget(toggle(cx - 155, y + 16, 150, 20, "zpm.options.lowParticles",
                    () -> ZpSettings.lowParticles, v -> ZpSettings.lowParticles = v));
            this.addRenderableWidget(new ZpSlider(cx - 128, y + 40, 256, "zpm.options.chestDistance",
                    ZpSettings.chestDistance, 0.0, 256.0, 1.0, v -> ZpSettings.chestDistance = v.floatValue(), 1.0F));
            this.addRenderableWidget(new ZpSlider(cx - 128, y + 64, 256, "zpm.options.entDistance",
                    ZpSettings.entDistance, 0.0, 256.0, 1.0, v -> ZpSettings.entDistance = v.floatValue(), 1.0F));
            this.addRenderableWidget(new ZpSlider(cx - 128, y + 88, 256, "zpm.options.itemDistance",
                    ZpSettings.itemDistance, 0.0, 256.0, 1.0, v -> ZpSettings.itemDistance = v.floatValue(), 1.0F));
            this.addRenderableWidget(Button.builder(Component.translatable("zpm.options.title"), b ->
                            this.minecraft.setScreen(this.parent))
                    .bounds(cx - 100, y + 168, 200, 20).build());
            this.addRenderableWidget(Button.builder(Component.translatable("gui.done"), b ->
                            this.minecraft.setScreen(this.parent))
                    .bounds(cx - 100, y + 190, 200, 20).build());
        }

        private static void reloadChunks() {
            Minecraft mc = Minecraft.getInstance();
            if (mc.levelRenderer != null) {
                mc.levelRenderer.allChanged();
            }
        }

        @Override
        public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTicks) {
            this.renderBackground(graphics);
            super.render(graphics, mouseX, mouseY, partialTicks);
            graphics.drawCenteredString(this.font, Component.translatable("zpm.options.optimization.title"),
                    this.width / 2, 15, 0xFFFFFF);
        }
    }
}
