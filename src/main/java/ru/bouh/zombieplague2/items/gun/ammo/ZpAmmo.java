package ru.bouh.zombieplague2.items.gun.ammo;

import java.util.HashMap;
import java.util.Map;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import ru.bouh.zombieplague2.items.gun.Shell;
import ru.bouh.zombieplague2.items.gun.ammo.fun.ASodaAmmo;
import ru.bouh.zombieplague2.registry.ZpItems;

/**
 * 1.7.10 ItemsZp ammo block (init): per-ammo AAmmo descriptor with the exact Shell and volume.
 * Shell values and volumes are transcribed from ItemsZp 1272..1298; null shell = no ejected casing.
 */
public final class ZpAmmo {
    private static final Map<Item, AAmmo> BY_ITEM = new HashMap<>();
    private static boolean initialized;

    private ZpAmmo() {
    }

    public static AAmmo get(Item item) {
        if (!initialized) {
            init();
        }
        return BY_ITEM.get(item);
    }

    private static void init() {
        register(new ACommonAmmo(ZpItems.SCARE_AMMO.get(), new Shell(1.0F, 0.8F, 0.4F, 0.26F), 8.0F));
        register(new ACommonAmmo(ZpItems.CARAMEL_AMMO.get(), new Shell(1.0F, 1.0F, 1.0F, 0.26F), 8.0F));
        register(new ACommonAmmo(ZpItems.AMMO_9MM.get(), new Shell(1.0F, 0.9F, 0.5F, 0.26F), 4.0F));
        register(new ACustomAmmo(ZpItems.AMMO_CUSTOM.get(), new Shell(0.8F, 0.8F, 0.8F, 0.25F), 4.0F));
        register(new ACustomAmmo(ZpItems.AMMO_CUSTOM2.get(), new Shell(0.8F, 0.8F, 0.8F, 0.28F), 8.0F));
        register(new ACommonAmmo(ZpItems.AMMO_22LR.get(), new Shell(1.0F, 0.9F, 0.5F, 0.235F), 3.0F));
        register(new ACommonAmmo(ZpItems.AMMO_5_45X39.get(), new Shell(0.7F, 0.7F, 0.2F, 0.3F), 8.0F));
        register(new ACommonAmmo(ZpItems.AMMO_5_56X45.get(), new Shell(1.0F, 0.9F, 0.5F, 0.3F), 8.0F));
        register(new ACommonAmmo(ZpItems.AMMO_12.get(), new Shell(0.8F, 0.2F, 0.2F, 0.35F), 16.0F));
        register(new ACommonAmmo(ZpItems.AMMO_ROCKET.get(), null, 12.0F));
        register(new ACommonAmmo(ZpItems.JAVELIN_AMMO.get(), null, 12.0F));
        register(new ACommonAmmo(ZpItems.IGLA_AMMO.get(), null, 12.0F));
        register(new ACommonAmmo(ZpItems.AMMO_FLARE.get(), null, 2.0F));
        register(new AGaussAmmo(ZpItems.AMMO_GAUSS.get(), null, 3.0F));
        register(new ACommonAmmo(ZpItems.AMMO_GRENADE40MM.get(), null, 12.0F));
        register(new ACommonAmmo(Items.ARROW, null, 1.5F));
        register(new ACommonAmmo(ZpItems.AMMO_WOG25.get(), null, 12.0F));
        register(new ACommonAmmo(ZpItems.AMMO_7_62X25.get(), new Shell(0.7F, 0.7F, 0.2F, 0.26F), 8.0F));
        register(new ACommonAmmo(ZpItems.AMMO_7_62X39.get(), new Shell(0.8F, 0.8F, 0.8F, 0.3F), 8.0F));
        register(new ACommonAmmo(ZpItems.AMMO_7_62X54R.get(), new Shell(0.6F, 0.4F, 0.2F, 0.3F), 12.0F));
        register(new ACommonAmmo(ZpItems.AMMO_9X39.get(), new Shell(0.8F, 0.8F, 0.8F, 0.3F), 12.0F));
        register(new ACommonAmmo(ZpItems.AMMO_45ACP.get(), new Shell(1.0F, 0.9F, 0.5F, 0.28F), 5.0F));
        register(new ACommonAmmo(ZpItems.AMMO_5_7X28.get(), new Shell(0.8F, 0.8F, 0.8F, 0.25F), 6.0F));
        register(new ACommonAmmo(ZpItems.AMMO_308WIN.get(), new Shell(1.0F, 0.9F, 0.5F, 0.35F), 16.0F));
        register(new ACommonAmmo(ZpItems.AMMO_357M.get(), new Shell(1.0F, 0.9F, 0.5F, 0.3F), 12.0F));
        register(new ACommonAmmo(ZpItems.AMMO_50BMG.get(), new Shell(1.0F, 0.9F, 0.5F, 0.4F), 32.0F));
        register(new ASodaAmmo(ZpItems.BURN.get(), null, 32.0F));
        initialized = true;
    }

    private static void register(AAmmo ammo) {
        BY_ITEM.put(ammo.getItem(), ammo);
    }
}
