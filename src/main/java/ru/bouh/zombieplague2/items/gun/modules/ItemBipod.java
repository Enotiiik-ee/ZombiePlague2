package ru.bouh.zombieplague2.items.gun.modules;

import net.minecraft.world.entity.player.Player;
import ru.bouh.zombieplague2.items.gun.modules.base.EnumModule;
import ru.bouh.zombieplague2.items.gun.modules.base.ItemModule;
import ru.bouh.zombieplague2.player.PlayerMiscData;

/**
 * 1.7.10 ItemBipod: under-barrel module whose modifiers only apply while the player is lying
 * (prone). In 1.7.10 it also registers a second icon "mod/bipod_active" for the gun render;
 * the active state is decided by GunItemRender (stage E render part).
 */
public class ItemBipod extends ItemModule {

    public ItemBipod(int id, String name) {
        super(name, id, EnumModule.UNDERBARREL);
    }

    @Override
    public float getModifiedVerticalRecoil(Player player, boolean inZoom) {
        return PlayerMiscData.getPlayerData(player).isLying() ? this.recoilVerticalModifier : 0.0F;
    }

    @Override
    public float getModifiedHorizontalRecoil(Player player, boolean inZoom) {
        return PlayerMiscData.getPlayerData(player).isLying() ? this.recoilHorizontalModifier : 0.0F;
    }

    @Override
    public float getModifiedInaccuracy(Player player, boolean inZoom) {
        return PlayerMiscData.getPlayerData(player).isLying() ? this.inaccuracyModifier : 0.0F;
    }

    @Override
    public float getModifiedStability(Player player, boolean inZoom) {
        return PlayerMiscData.getPlayerData(player).isLying() ? this.stabilityModifier : 0.0F;
    }
}
