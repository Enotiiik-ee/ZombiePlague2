package ru.bouh.zombieplague2.items;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.ItemStack;

import javax.annotation.Nullable;

/**
 * 1.7.10 items.armor.ItemArmor / ItemArmorCamo.
 *
 * <p>In 1.7.10 the armour layer texture was derived from the item name prefix:
 * "item.&lt;prefix&gt;_&lt;piece&gt;" -&gt; textures/armor/&lt;prefix&gt;_&lt;renderId&gt;.png
 * (renderId 1 for helmet/chestplate/boots, 2 for leggings). In 1.20.1 the layer is built from the
 * ArmorMaterial name, but several 1.7.10 sets share one material (cloth: forest, winter, sand,
 * dynamike, balaclava; steel: steel_* and pnv), so the texture is chosen per item through Forge's
 * Item#getArmorTexture hook (used by ForgeHooksClient.getArmorTexture when non-null).
 * Textures are stored as textures/models/armor/&lt;prefix&gt;_layer_1.png / _layer_2.png.
 */
public class ZpArmorItem extends ArmorItem {
    private final String texturePrefix;
    @Nullable
    private final CamoType camoType;

    public ZpArmorItem(ArmorMaterial material, ArmorItem.Type type, String texturePrefix,
                       @Nullable CamoType camoType, Properties properties) {
        super(material, type, properties);
        this.texturePrefix = texturePrefix;
        this.camoType = camoType;
    }

    /** 1.7.10 ItemArmorCamo.getCamoType (null for plain ItemArmor). */
    @Nullable
    public CamoType getCamoType() {
        return this.camoType;
    }

    @Override
    @Nullable
    public String getArmorTexture(ItemStack stack, Entity entity, EquipmentSlot slot, @Nullable String type) {
        int layer = slot == EquipmentSlot.LEGS ? 2 : 1;
        return "zombieplague2:textures/models/armor/" + this.texturePrefix + "_layer_" + layer + ".png";
    }
}
