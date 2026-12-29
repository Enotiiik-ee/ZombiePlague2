package ru.bouh.zombieplague2.items;

import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.Tier;

/**
 * Tool materials of the 1.7.10 mod (EnumHelper.addToolMaterial in ItemsZp):
 * armature: level 0, 32 uses, speed 0.0, damage 0.0, enchantability 5
 * crowbar:  level 0, 162 uses, speed 0.0, damage 1.0, enchantability 14
 */
public enum ZpTiers implements Tier {
    ARMATURE(0, 32, 0.0F, 0.0F, 5),
    CROWBAR(0, 162, 0.0F, 1.0F, 14),
    OXYGEN(0, 250, 0.0F, -1.0F, 5),
    IRON_CLUB(0, 186, 0.0F, 1.5F, 14),
    BONE(0, 10, 0.0F, 0.0F, 14),
    BAT(0, 131, 0.0F, 0.5F, 5),
    LUCILLE(0, 154, 0.0F, 1.5F, 14),
    CLEAVER(0, 120, 0.0F, 2.0F, 14),
    GOLF_CLUB(0, 124, 0.0F, 0.5F, 5),
    HAMMER(0, 81, 0.0F, 0.5F, 5),
    KATANA(0, 300, 0.0F, 3.0F, 22),
    STEEL(2, 450, 6.0F, 2.0F, 14),
    TITAN(3, 1125, 8.0F, 3.0F, 10),
    COPPER(1, 82, 5.0F, 1.5F, 15),
    MACHETE(0, 350, 0.0F, 2.5F, 22),
    PIPE(0, 96, 0.0F, 0.0F, 5),
    POLICE_CLUB(0, 144, 0.0F, 1.0F, 14),
    SCREWDRIVER(0, 61, 0.0F, 1.0F, 5),
    HATCHET(2, 200, 3.0F, 3.0F, 14),
    SLEDGEHAMMER(2, 200, 3.0F, 4.0F, 14),
    RIPPER(0, 250, 0.0F, 4.5F, 14),
    INFERNO(0, 182, 0.0F, 2.0F, 14),
    MJOLNIR(2, 226, 2.0F, 5.0F, 14),
    FESTIVE(3, 625, 8.0F, 3.0F, 10);

    private final int level;
    private final int uses;
    private final float speed;
    private final float attackDamageBonus;
    private final int enchantmentValue;

    ZpTiers(int level, int uses, float speed, float attackDamageBonus, int enchantmentValue) {
        this.level = level;
        this.uses = uses;
        this.speed = speed;
        this.attackDamageBonus = attackDamageBonus;
        this.enchantmentValue = enchantmentValue;
    }

    @Override
    public int getUses() {
        return this.uses;
    }

    @Override
    public float getSpeed() {
        return this.speed;
    }

    @Override
    public float getAttackDamageBonus() {
        return this.attackDamageBonus;
    }

    @Override
    public int getLevel() {
        return this.level;
    }

    @Override
    public int getEnchantmentValue() {
        return this.enchantmentValue;
    }

    @Override
    public Ingredient getRepairIngredient() {
        return switch (this) {
            case STEEL, KATANA, MACHETE -> Ingredient.of(ru.bouh.zombieplague2.registry.ZpItems.STEEL_INGOT.get());
            case TITAN -> Ingredient.of(ru.bouh.zombieplague2.registry.ZpItems.TITAN_INGOT.get());
            case COPPER -> Ingredient.of(ru.bouh.zombieplague2.registry.ZpItems.COPPER_INGOT.get());
            case HATCHET, SLEDGEHAMMER -> Ingredient.of(net.minecraft.world.item.Items.IRON_INGOT);
            default -> Ingredient.EMPTY;
        };
    }
}
