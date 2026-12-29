package ru.bouh.zombieplague2.loot;

import java.util.HashSet;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import ru.bouh.zombieplague2.registry.ZpBlockEntities;
import ru.bouh.zombieplague2.registry.ZpItems;

/**
 * 1.7.10 ru.BouH_.tiles.TileLootSafe: locked loot case (tier_x_safe). It does not reloot on
 * opening; the blocks opens it when the player uses it with a lockpick (or in creative):
 * lock_open sound, lockpick consumed, "lockpick" achievement, reloadChest(2), one extra item
 * from lootSpawnManager and isClosed = false. Without a lockpick it only plays lock_fail.
 */
public class ZpLootSafeBlockEntity extends ZpLootCaseBlockEntity {
    private static final Set<ItemToSpawn> lootList = new HashSet<>();
    /** 1.7.10 new LootSpawnManager(lootList): the 6 skill books (16 each) + chemicals2 (5). */
    public static final LootSpawnManager lootSpawnManager = new LootSpawnManager(lootList, 100);
    private boolean isClosed = true;

    public ZpLootSafeBlockEntity(BlockPos pos, BlockState state) {
        this(ZpBlockEntities.LOOT_SAFE.get(), pos, state);
    }

    public ZpLootSafeBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    protected void onOpen() {
        // 1.7.10 TileLootSafe: no auto reloot on opening
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        tag.putBoolean("isClosed", this.isClosed);
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        if (tag.contains("isClosed")) {
            this.isClosed = tag.getBoolean("isClosed");
        }
    }

    public boolean isClosed() {
        return this.isClosed;
    }

    public void setClosed(boolean closed) {
        this.isClosed = closed;
        this.setChanged();
    }

    static {
        lootList.add(new ItemToSpawn(ZpItems.BOOK_MINER.get(), 1, 16));
        lootList.add(new ItemToSpawn(ZpItems.BOOK_GUNSMITH.get(), 1, 16));
        lootList.add(new ItemToSpawn(ZpItems.BOOK_HUNTER.get(), 1, 16));
        lootList.add(new ItemToSpawn(ZpItems.BOOK_FARMER.get(), 1, 16));
        lootList.add(new ItemToSpawn(ZpItems.BOOK_FISHER.get(), 1, 16));
        lootList.add(new ItemToSpawn(ZpItems.BOOK_SURVIVOR.get(), 1, 16));
        lootList.add(new ItemToSpawn(ZpItems.CHEMICALS2.get(), 1.0F, 1.0F, 1.0F, 5));
    }
}
