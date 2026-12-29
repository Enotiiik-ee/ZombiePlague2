package ru.bouh.zombieplague2.items.gun.modules;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import ru.bouh.zombieplague2.ZombiePlague2Mod;
import ru.bouh.zombieplague2.items.gun.modules.base.EnumModule;
import ru.bouh.zombieplague2.items.gun.modules.base.ItemModule;

/**
 * 1.7.10 ItemScope: an optic module. fov < 0 means a red-dot style sight
 * ("null" crosshair texture in the original), fov > 0 an actual scope.
 */
public class ItemScope extends ItemModule {
    private final float fov;
    private final ResourceLocation resourceLocation;

    public ItemScope(int id, String name, String textureName, float fov) {
        super(name, id, EnumModule.SCOPE);
        this.fov = fov;
        // 1.20.1 resource paths must be lowercase (1.7.10 names like acogCross, poCross)
        this.resourceLocation = new ResourceLocation(ZombiePlague2Mod.MODID,
                "textures/gui/" + textureName.toLowerCase(java.util.Locale.ROOT) + ".png");
    }

    public ResourceLocation getScopeGuiLocation() {
        return resourceLocation;
    }

    public float getFov() {
        return fov;
    }

    @Override
    public float getModifiedInaccuracy(Player player, boolean inZoom) {
        return inZoom ? inaccuracyModifier : 0.0F;
    }
}
