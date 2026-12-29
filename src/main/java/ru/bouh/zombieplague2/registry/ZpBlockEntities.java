package ru.bouh.zombieplague2.registry;

import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import ru.bouh.zombieplague2.ZombiePlague2Mod;
import ru.bouh.zombieplague2.blocks.ZpC300BlockEntity;
import ru.bouh.zombieplague2.blocks.ZpDamageTrapBlockEntity;
import ru.bouh.zombieplague2.blocks.ZpKalibrBlockEntity;
import ru.bouh.zombieplague2.blocks.ZpLavaBlockEntity;
import ru.bouh.zombieplague2.blocks.ZpPancirBlockEntity;
import ru.bouh.zombieplague2.blocks.ZpPumpkinBlockEntity;
import ru.bouh.zombieplague2.blocks.ZpTorchBlockEntity;

/**
 * Block entity types. 1.7.10 TileTorch -> TORCH (torch1..torch4),
 * TileBlockWithDamage -> DAMAGE_TRAP (wooden stakes and wire).
 */
public final class ZpBlockEntities {
    public static final DeferredRegister<BlockEntityType<?>> REGISTRY =
            DeferredRegister.create(ForgeRegistries.BLOCK_ENTITY_TYPES, ZombiePlague2Mod.MODID);

    public static final RegistryObject<BlockEntityType<ZpTorchBlockEntity>> TORCH = REGISTRY.register("torch",
            () -> BlockEntityType.Builder.of(ZpTorchBlockEntity::new,
                    ZpBlocks.TORCH1.get(), ZpBlocks.TORCH2.get(), ZpBlocks.TORCH3.get(), ZpBlocks.TORCH4.get()).build(null));

    public static final RegistryObject<BlockEntityType<ZpDamageTrapBlockEntity>> DAMAGE_TRAP = REGISTRY.register("damage_trap",
            () -> BlockEntityType.Builder.of(ZpDamageTrapBlockEntity::new,
                    ZpBlocks.WOODEN_STAKES.get(), ZpBlocks.WOODEN_STAKES_STAGE2.get(),
                    ZpBlocks.WIRE.get(), ZpBlocks.WIRE_STAGE2.get(), ZpBlocks.WIRE_REINFORCED.get(), ZpBlocks.WIRE3.get()).build(null));

    /** 1.7.10 TilePumpkin */
    public static final RegistryObject<BlockEntityType<ZpPumpkinBlockEntity>> PUMPKIN = REGISTRY.register("pumpkin",
            () -> BlockEntityType.Builder.of(ZpPumpkinBlockEntity::new, ZpBlocks.PUMPKIN_NEW.get()).build(null));

    /** 1.7.10 TileLava (source blocks of lava_new cool down into cobblestone) */
    public static final RegistryObject<BlockEntityType<ZpLavaBlockEntity>> LAVA_NEW = REGISTRY.register("lava_new",
            () -> BlockEntityType.Builder.of(ZpLavaBlockEntity::new, ZpBlocks.LAVA_NEW.get()).build(null));

    /** 1.7.10 TileC300Block (registerTileEntity "c300") */
    public static final RegistryObject<BlockEntityType<ZpC300BlockEntity>> C300 = REGISTRY.register("c300",
            () -> BlockEntityType.Builder.of(ZpC300BlockEntity::new, ZpBlocks.C300_BLOCK.get()).build(null));

    /** 1.7.10 TilePancirBlock (registerTileEntity "pancir") */
    public static final RegistryObject<BlockEntityType<ZpPancirBlockEntity>> PANCIR = REGISTRY.register("pancir",
            () -> BlockEntityType.Builder.of(ZpPancirBlockEntity::new, ZpBlocks.PANCIR_BLOCK.get()).build(null));

    /** 1.7.10 TileKalibrBlock (registerTileEntity "kalibr") */
    public static final RegistryObject<BlockEntityType<ZpKalibrBlockEntity>> KALIBR = REGISTRY.register("kalibr",
            () -> BlockEntityType.Builder.of(ZpKalibrBlockEntity::new, ZpBlocks.KALIBR_BLOCK.get()).build(null));

    /** 1.7.10 TileLootCase (the 18 loot case tiers) */
    public static final RegistryObject<BlockEntityType<ru.bouh.zombieplague2.loot.ZpLootCaseBlockEntity>> LOOT_CASE =
            REGISTRY.register("loot_case", () -> BlockEntityType.Builder.of(
                    ru.bouh.zombieplague2.loot.ZpLootCaseBlockEntity::new,
                    ZpBlocks.TIER1_CHEST.get(), ZpBlocks.TIER2_CHEST.get(), ZpBlocks.TIER3_CHEST.get(),
                    ZpBlocks.TIER4_CHEST.get(), ZpBlocks.TIER5_CHEST.get(), ZpBlocks.TIER6_CHEST.get(),
                    ZpBlocks.TIER7_CHEST.get(), ZpBlocks.TIER8_CHEST.get(), ZpBlocks.TIER9_CHEST.get(),
                    ZpBlocks.TIER10_CHEST.get(), ZpBlocks.TIER11_CHEST.get(), ZpBlocks.TIER12_CHEST.get(),
                    ZpBlocks.TIER13_CHEST.get(), ZpBlocks.TIER14_CHEST.get(), ZpBlocks.TIER15_CHEST.get(),
                    ZpBlocks.TIER16_CHEST.get(), ZpBlocks.TIER17_CHEST.get(), ZpBlocks.TIER18_CHEST.get()).build(null));

    /** 1.7.10 TileLootSafe (tier_x_safe) */
    public static final RegistryObject<BlockEntityType<ru.bouh.zombieplague2.loot.ZpLootSafeBlockEntity>> LOOT_SAFE =
            REGISTRY.register("loot_safe", () -> BlockEntityType.Builder.of(
                    ru.bouh.zombieplague2.loot.ZpLootSafeBlockEntity::new, ZpBlocks.TIER_X_SAFE.get()).build(null));

    private ZpBlockEntities() {
    }
}
