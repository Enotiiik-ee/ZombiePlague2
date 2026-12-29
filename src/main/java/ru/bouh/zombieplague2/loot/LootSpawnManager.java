package ru.bouh.zombieplague2.loot;

import java.util.Set;
import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;

/**
 * Port of 1.7.10 ru.BouH_.tiles.loot_spawn.LootSpawnManager.
 * The 1.7.10 list-of-100 check is replaced by a weighted roll over the sum of spawn chances so
 * tables that lost entries (items not ported yet) still produce loot proportionally.
 */
public class LootSpawnManager {
    private final Set<ItemToSpawn> lootSet;
    private final int maxItemSpawnTimes;
    private final int minItemSpawnTimes;
    private final float eachTimeSpawnStep;
    private final int spawnChance;

    public LootSpawnManager(Set<ItemToSpawn> lootSet, int minItemSpawnTimes, int maxItemSpawnTimes,
                            float eachTimeSpawnStep, int spawnChance) {
        this.lootSet = lootSet;
        this.maxItemSpawnTimes = maxItemSpawnTimes;
        this.minItemSpawnTimes = minItemSpawnTimes;
        this.eachTimeSpawnStep = eachTimeSpawnStep;
        this.spawnChance = spawnChance;
    }

    public LootSpawnManager(Set<ItemToSpawn> lootSet, int minItemSpawnTimes, int maxItemSpawnTimes, float eachTimeSpawnStep) {
        this(lootSet, minItemSpawnTimes, maxItemSpawnTimes, eachTimeSpawnStep, 100);
    }

    public LootSpawnManager(Set<ItemToSpawn> lootSet, int minItemSpawnTimes, int spawnChance) {
        this(lootSet, minItemSpawnTimes, 1, 0.0F, spawnChance);
    }

    public LootSpawnManager(Set<ItemToSpawn> lootSet, int spawnChance) {
        this(lootSet, 1, 1, 0.0F, spawnChance);
    }

    public LootSpawnManager(Set<ItemToSpawn> lootSet) {
        this(lootSet, 1, 1, 0.0F, 0);
    }

    public ItemStack getRandomItemStack() {
        int total = 0;
        for (ItemToSpawn lsp : this.lootSet) {
            if (lsp.getSpawnChance() > 0) {
                total += lsp.getSpawnChance();
            }
        }
        if (total <= 0) {
            return null;
        }
        int roll = java.util.concurrent.ThreadLocalRandom.current().nextInt(total);
        for (ItemToSpawn lsp : this.lootSet) {
            if (lsp.getSpawnChance() <= 0) {
                continue;
            }
            roll -= lsp.getSpawnChance();
            if (roll < 0) {
                return lsp.getItemStack(lsp.getItem());
            }
        }
        return null;
    }

    public void spawnRandomItem(Container tile) {
        for (int i = 0; i < this.getSpawnTimes(); i++) {
            ItemStack stack = this.getRandomItemStack();
            if (stack != null) {
                tile.setItem(this.getRandomFreeSlot(tile), stack);
            }
        }
        tile.setChanged();
    }

    private int getRandomFreeSlot(Container tile) {
        int attempts = 128;
        int i = java.util.concurrent.ThreadLocalRandom.current().nextInt(Math.max(1, tile.getContainerSize()));
        while (!tile.getItem(i).isEmpty()) {
            i = java.util.concurrent.ThreadLocalRandom.current().nextInt(Math.max(1, tile.getContainerSize()));
            if (attempts-- <= 0) {
                break;
            }
        }
        return i;
    }

    public int getSpawnTimes() {
        int i = this.minItemSpawnTimes;
        if (this.maxItemSpawnTimes > 1) {
            float randomFloat = java.util.concurrent.ThreadLocalRandom.current().nextFloat();
            for (float f1 = this.eachTimeSpawnStep; randomFloat <= f1 && i < this.maxItemSpawnTimes;
                 f1 *= 0.75F * this.eachTimeSpawnStep) {
                i++;
            }
        }
        return i;
    }

    public int getSpawnChance() {
        return this.spawnChance;
    }

    public Set<ItemToSpawn> getLootSet() {
        return this.lootSet;
    }
}
