package ru.bouh.zombieplague2.items.gun.ammo;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import ru.bouh.zombieplague2.items.gun.Shell;
import ru.bouh.zombieplague2.items.gun.base.AGunBase;

/**
 * 1.7.10 AAmmo: an ammo type bound to an item, its ejected shell colour/scale and shoot volume.
 * The client-side generateSmoke is ported together with AGunBase (needs its particle helpers).
 */
public abstract class AAmmo {
    private final float volume;
    private final Shell shell;
    private final Item item;

    protected AAmmo(Item item, Shell shell, float volume) {
        this.item = item;
        this.volume = volume;
        this.shell = shell;
    }

    public float getVolume() {
        return Math.min(volume, 16.0F);
    }

    public Shell getShell() {
        return shell;
    }

    public Item getItem() {
        return item;
    }

    /** 1.7.10 AAmmo.generateSmoke: muzzle smoke (client, implemented per ammo type). */
    public void generateSmoke(Player player, ItemStack stack, AGunBase gun, int count) {
    }
}
