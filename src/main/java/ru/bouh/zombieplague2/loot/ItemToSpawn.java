package ru.bouh.zombieplague2.loot;

import java.util.Random;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import ru.bouh.zombieplague2.items.gun.base.AGunBase;
import ru.bouh.zombieplague2.items.gun.modules.base.EnumModule;

/**
 * Port of 1.7.10 ru.BouH_.tiles.loot_spawn.ItemToSpawn: one weighted loot entry with optional
 * stack-size chance steps and durability steps. 1.20.1 has no item metadata, so 1.7.10 entries
 * with an IntRange (subtypes like fish) are ported as an Item[] variant list picked uniformly.
 * Guns get a random amount of loaded ammo and default fire mode / empty module slots.
 */
public class ItemToSpawn {
    private static final Random RAND = new Random();

    private final Item item;
    private final Item[] variants;
    private final float maxDurability;
    private final float minDurability;
    private final int spawnChance;
    private final float eachStackSizeChanceSpawnStep;
    private final float eachDurabilityStep;
    private final int maxStackSize;
    private final IntRange metaRange;

    public ItemToSpawn(Item item, IntRange metaRange, float minDurability, float maxDurability, float eachDurabilityStep, int spawnRange) {
        this(item, metaRange, minDurability, maxDurability, eachDurabilityStep, 1, 0.0F, spawnRange);
    }

    public ItemToSpawn(Item item, IntRange metaRange, int maxStackSize, float eachStackSizeChanceSpawnStep, int spawnRange) {
        this(item, metaRange, 0.0F, 0.0F, 0.0F, maxStackSize, eachStackSizeChanceSpawnStep, spawnRange);
    }

    public ItemToSpawn(Item item, int maxStackSize, float eachStackSizeChanceSpawnStep, int spawnChance) {
        this(item, null, 0.0F, 0.0F, 0.0F, maxStackSize, eachStackSizeChanceSpawnStep, spawnChance);
    }

    public ItemToSpawn(Item item, int maxStackSize, int spawnChance) {
        this(item, null, 0.0F, 0.0F, 0.0F, maxStackSize, 0.0F, spawnChance);
    }

    public ItemToSpawn(Item item, IntRange metaRange, int maxStackSize, int spawnChance) {
        this(item, metaRange, 0.0F, 0.0F, 0.0F, maxStackSize, 0.0F, spawnChance);
    }

    public ItemToSpawn(Item item, float maxDurability, float eachDurabilityStep, int spawnChance) {
        this(item, null, 0.0F, maxDurability, eachDurabilityStep, 1, 0.0F, spawnChance);
    }

    public ItemToSpawn(Item item, float minDurability, float maxDurability, float eachDurabilityStep, int spawnChance) {
        this(item, null, minDurability, maxDurability, eachDurabilityStep, 1, 0.0F, spawnChance);
    }

    public ItemToSpawn(Item item, float minDurability, float maxDurability, float eachDurabilityStep, int maxStackSize,
                       float eachStackSizeChanceSpawnStep, int spawnChance) {
        this(item, null, minDurability, maxDurability, eachDurabilityStep, maxStackSize, eachStackSizeChanceSpawnStep, spawnChance);
    }

    public ItemToSpawn(Item item, IntRange metaRange, float minDurability, float maxDurability, float eachDurabilityStep,
                       int maxStackSize, float eachStackSizeChanceSpawnStep, int spawnChance) {
        this.item = item;
        this.variants = null;
        this.metaRange = metaRange;
        this.minDurability = minDurability;
        this.maxDurability = maxDurability;
        this.maxStackSize = maxStackSize;
        this.spawnChance = spawnChance;
        this.eachStackSizeChanceSpawnStep = eachStackSizeChanceSpawnStep;
        this.eachDurabilityStep = eachDurabilityStep;
    }

    /** 1.20.1 replacement for 1.7.10 metadata variants (fish_zp and vanilla fish). */
    public ItemToSpawn(Item[] variants, int maxStackSize, int spawnChance) {
        this.item = variants[0];
        this.variants = variants;
        this.metaRange = null;
        this.minDurability = 0.0F;
        this.maxDurability = 0.0F;
        this.eachDurabilityStep = 0.0F;
        this.maxStackSize = maxStackSize;
        this.spawnChance = spawnChance;
        this.eachStackSizeChanceSpawnStep = 0.0F;
    }

    public ItemStack getItemStack(Item item) {
        if (this.variants != null) {
            return new ItemStack(this.variants[RAND.nextInt(this.variants.length)], this.getCountToSpawn());
        }
        ItemStack stack = new ItemStack(item, this.getCountToSpawn());
        if (stack.isDamageableItem()) {
            stack.setDamageValue(this.getDurabilityToSpawn(stack));
        }
        if (stack.getItem() instanceof AGunBase gun) {
            this.addAmmoInGun(stack, gun);
        }
        return stack;
    }

    private void addAmmoInGun(ItemStack stack, AGunBase gun) {
        int ammo = 0;
        float chance = RAND.nextFloat();
        float f1 = Math.min(gun.getMaxAmmo() / 30.0F, 0.99F);
        for (int maxAmmo = gun.getMaxAmmo(); chance <= f1 && ammo < maxAmmo; f1 *= Math.max(f1, 0.9F)) {
            ammo = Math.min(ammo + 1, maxAmmo);
        }
        if (!stack.hasTag()) {
            CompoundTag root = stack.getOrCreateTag();
            root.put("zombieplague2", new CompoundTag());
            CompoundTag gunTag = root.getCompound("zombieplague2");
            gunTag.putInt(EnumModule.SCOPE.toString(), -1);
            gunTag.putInt(EnumModule.BARREL.toString(), -1);
            gunTag.putInt(EnumModule.UNDERBARREL.toString(), -1);
        }
        CompoundTag gunTag = stack.getOrCreateTag().getCompound("zombieplague2");
        gunTag.putInt("fireMode", gun.getStandardFireMode().getId());
        gunTag.putInt("ammo", ammo);
    }

    private int getCountToSpawn() {
        int count = 1;
        if (this.getMaxStackSize() > 1) {
            float randomFloat = RAND.nextFloat();
            for (float f1 = this.getEachStackSizeChanceSpawnStep();
                 randomFloat <= f1 && count < this.getMaxStackSize();
                 f1 *= this.getEachStackSizeChanceSpawnStep()) {
                count++;
            }
        }
        return count;
    }

    private int getDurabilityToSpawn(ItemStack stack) {
        int durability = stack.getMaxDamage();
        float randomFloat = RAND.nextFloat();
        float f1 = this.getEachDurabilityStep();
        float f2 = this.getMinDurability();
        for (; randomFloat <= f1 && f2 < this.getMaxDurability(); f1 *= this.getEachDurabilityStep()) {
            durability -= 1;
            f2 = Math.min(f2 + 0.1F + RAND.nextFloat() * 0.01F, this.getMaxDurability());
        }
        return (int) (durability * (1.0F - f2));
    }

    public Item getItem() {
        return this.item;
    }

    public float getEachDurabilityStep() {
        return Math.min(this.eachDurabilityStep, 1.0F);
    }

    public float getEachStackSizeChanceSpawnStep() {
        return Math.min(this.eachStackSizeChanceSpawnStep, 1.0F);
    }

    public float getMaxDurability() {
        return this.maxDurability;
    }

    public float getMinDurability() {
        return this.minDurability;
    }

    public int getMaxStackSize() {
        return this.maxStackSize;
    }

    public int getSpawnChance() {
        return this.spawnChance;
    }

    public IntRange getMetaRange() {
        return this.metaRange;
    }

    public static class IntRange {
        private final int start;
        private final int end;

        public IntRange(int start, int end) {
            this.start = start;
            this.end = end;
        }

        public IntRange(int meta) {
            this.start = meta;
            this.end = meta;
        }

        public int getStart() {
            return this.start;
        }

        public int getEnd() {
            return this.end;
        }
    }
}
