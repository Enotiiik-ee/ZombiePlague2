package ru.bouh.zombieplague2.registry;

import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.crafting.Ingredient;

/**
 * Armour materials of 1.7.10 (ItemsZp, EnumHelper.addArmorMaterial(name, durability, defense, enchantability)):
 * special_costume 14, {2,3,3,2}, 12 (rad_* set); special_costume2 16, {2,3,3,2}, 12 (indcostume_* set);
 * special_costume3 12, {2,3,3,2}, 12 (aqualung_* set); rotten_mat 1, {1,1,1,1}, 1 (rotten_*);
 * steel 22, {2,6,5,2}, 6 (steel_* and pnv); titan 38, {3,8,6,3}, 9 (juggernaut_*);
 * cloth_forest_mat 8, {1,3,2,1}, 15 (forest, winter and sand camo sets, dynamike, balaclava);
 * kevlar_mat 10, {3,4,2,1}, 12 (kevlar_vest, kevlar_helmet).
 *
 * <p>1.7.10 defense array order is {helmet, chestplate, leggings, boots}; durability multipliers are the
 * vanilla maxDamageArray {11, 16, 15, 13}. 1.7.10 had no toughness / knockback resistance / repair item
 * and no per-material equip sound (generic vanilla sound is used).
 * Layer textures are chosen per item by {@link ru.bouh.zombieplague2.items.ZpArmorItem#getArmorTexture}.
 */
public enum ZpArmorMaterials implements ArmorMaterial {
    SPECIAL_COSTUME("zombieplague2:rad", 14, 2, 3, 3, 2, 12),
    SPECIAL_COSTUME2("zombieplague2:indcostume", 16, 2, 3, 3, 2, 12),
    SPECIAL_COSTUME3("zombieplague2:aqualung", 12, 2, 3, 3, 2, 12),
    ROTTEN("zombieplague2:rotten", 1, 1, 1, 1, 1, 1),
    STEEL("zombieplague2:steel", 22, 2, 6, 5, 2, 6),
    TITAN("zombieplague2:titan", 38, 3, 8, 6, 3, 9),
    CLOTH("zombieplague2:cloth", 8, 1, 3, 2, 1, 15),
    KEVLAR("zombieplague2:kevlar", 10, 3, 4, 2, 1, 12);

    private final String name;
    private final int durabilityMultiplier;
    private final int helmetDefense;
    private final int chestplateDefense;
    private final int leggingsDefense;
    private final int bootsDefense;
    private final int enchantmentValue;

    ZpArmorMaterials(String name, int durabilityMultiplier, int helmetDefense, int chestplateDefense,
                     int leggingsDefense, int bootsDefense, int enchantmentValue) {
        this.name = name;
        this.durabilityMultiplier = durabilityMultiplier;
        this.helmetDefense = helmetDefense;
        this.chestplateDefense = chestplateDefense;
        this.leggingsDefense = leggingsDefense;
        this.bootsDefense = bootsDefense;
        this.enchantmentValue = enchantmentValue;
    }

    @Override
    public int getDurabilityForType(ArmorItem.Type type) {
        // 1.7.10 ArmorMaterial.maxDamageArray = {11, 16, 15, 13} for {helmet, chestplate, leggings, boots}
        int base = switch (type) {
            case HELMET -> 11;
            case CHESTPLATE -> 16;
            case LEGGINGS -> 15;
            case BOOTS -> 13;
        };
        return base * this.durabilityMultiplier;
    }

    @Override
    public int getDefenseForType(ArmorItem.Type type) {
        return switch (type) {
            case HELMET -> this.helmetDefense;
            case CHESTPLATE -> this.chestplateDefense;
            case LEGGINGS -> this.leggingsDefense;
            case BOOTS -> this.bootsDefense;
        };
    }

    @Override
    public int getEnchantmentValue() {
        return this.enchantmentValue;
    }

    @Override
    public SoundEvent getEquipSound() {
        return SoundEvents.ARMOR_EQUIP_GENERIC;
    }

    @Override
    public Ingredient getRepairIngredient() {
        // 1.7.10 EnumHelper.addArmorMaterial defines no repair item
        return Ingredient.EMPTY;
    }

    @Override
    public String getName() {
        return this.name;
    }

    @Override
    public float getToughness() {
        // 1.7.10 has no toughness
        return 0.0F;
    }

    @Override
    public float getKnockbackResistance() {
        return 0.0F;
    }
}
