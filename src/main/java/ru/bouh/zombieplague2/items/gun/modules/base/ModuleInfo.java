package ru.bouh.zombieplague2.items.gun.modules.base;

import javax.annotation.Nullable;

/**
 * 1.7.10 ModuleInfo: a bound module with its in-gui offsets. The offsets are only used by
 * the module selector GUI (client), so they are kept as plain data here.
 */
public class ModuleInfo {
    private final ItemModule mod;
    private final int xOffset;
    private final int yOffset;
    private boolean shouldBeRendered = true;

    public ModuleInfo(@Nullable ItemModule mod, int xOffset, int yOffset) {
        this.mod = mod;
        this.xOffset = xOffset;
        this.yOffset = yOffset;
    }

    @Nullable
    public ItemModule getMod() {
        return mod;
    }

    public void disableRendering() {
        this.shouldBeRendered = false;
    }

    public boolean isShouldBeRendered() {
        return shouldBeRendered;
    }

    public int getXOffset() {
        return xOffset;
    }

    public int getYOffset() {
        return yOffset;
    }
}
