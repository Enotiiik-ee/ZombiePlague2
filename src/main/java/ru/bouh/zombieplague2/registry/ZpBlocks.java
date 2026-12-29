package ru.bouh.zombieplague2.registry;

import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.FallingBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import ru.bouh.zombieplague2.ZombiePlague2Mod;
import ru.bouh.zombieplague2.blocks.DamageTrapBlock;
import ru.bouh.zombieplague2.blocks.DestroyedFurnaceBlock;
import ru.bouh.zombieplague2.blocks.FireStoneBlock;
import ru.bouh.zombieplague2.blocks.MineBlock;
import ru.bouh.zombieplague2.blocks.RoadConeBlock;
import ru.bouh.zombieplague2.blocks.TacticalBlock;
import ru.bouh.zombieplague2.blocks.TempStoneBlock;
import ru.bouh.zombieplague2.blocks.TorchLampBlock;
import ru.bouh.zombieplague2.blocks.ZpAcidBlock;
import ru.bouh.zombieplague2.blocks.ZpLavaBlock;
import ru.bouh.zombieplague2.blocks.ZpPortalBlock;
import ru.bouh.zombieplague2.blocks.ZpPumpkinBlock;
import ru.bouh.zombieplague2.blocks.ZpTorchBlock;
import ru.bouh.zombieplague2.blocks.ZpToxicWaterBlock;
import ru.bouh.zombieplague2.blocks.gas.CloudGasBlock;
import ru.bouh.zombieplague2.blocks.gas.GasBlock;
import ru.bouh.zombieplague2.blocks.gas.InstantEffectGasBlock;
import ru.bouh.zombieplague2.blocks.gas.MovementBarrierGasBlock;
import ru.bouh.zombieplague2.damage.ZpDamageTypes;

/**
 * Block registry, batch 1: full-cube blocks from BlocksZp (1.7.10).
 *
 * <p>Properties are translated from the 1.7.10 source:
 * destroy time = 1.7.10 hardness; explosion resistance = 1.7.10 getExplosionResistance()
 * (blockResistance / 5); harvest level 2 (BlockConcrete/BlockConcreteF) = needs_iron_tool tag;
 * PushReaction.BLOCK where 1.7.10 getMobilityFlag() returns 2; unbreakable blocks use hardness -1.
 */
public final class ZpBlocks {
    public static final DeferredRegister<Block> REGISTRY =
            DeferredRegister.create(ForgeRegistries.BLOCKS, ZombiePlague2Mod.MODID);

    private static BlockBehaviour.Properties stone(float destroyTime, float explosionResistance) {
        return BlockBehaviour.Properties.of().mapColor(MapColor.STONE).sound(SoundType.STONE)
                .strength(destroyTime, explosionResistance).requiresCorrectToolForDrops();
    }

    // BlockDecorate(iron, mobility 0): drops nothing (loot table is empty), hardness 1500
    public static final RegistryObject<Block> TITAN = REGISTRY.register("titan", () -> new Block(BlockBehaviour.Properties.of()
            .mapColor(MapColor.METAL).sound(SoundType.METAL).strength(1500.0F, 1500.0F).requiresCorrectToolForDrops()));
    public static final RegistryObject<Block> LAB = REGISTRY.register("lab", () -> new Block(BlockBehaviour.Properties.of()
            .mapColor(MapColor.METAL).sound(SoundType.METAL).strength(1500.0F, 1500.0F).requiresCorrectToolForDrops()));

    // BlockCopper: drops itself, hardness 10
    public static final RegistryObject<Block> COPPER_BLOCK = REGISTRY.register("copper_block", () -> new Block(BlockBehaviour.Properties.of()
            .mapColor(MapColor.METAL).sound(SoundType.METAL).strength(10.0F, 10.0F).requiresCorrectToolForDrops()));

    // BlockOreZp: drops raw item, hardness 3, harvest level 0 (any pickaxe)
    public static final RegistryObject<Block> COPPER_ORE = REGISTRY.register("copper_ore", () -> new Block(stone(3.0F, 3.0F)));
    public static final RegistryObject<Block> TITAN_ORE = REGISTRY.register("titan_ore", () -> new Block(stone(3.0F, 3.0F)));

    // BlockConcrete extends BlockStone: getHarvestLevel() = 2 (needs iron tool), piston cannot move
    public static final RegistryObject<Block> CONCRETE = REGISTRY.register("concrete", () -> new Block(stone(150.0F, 10.2F)
            .pushReaction(PushReaction.BLOCK)));
    public static final RegistryObject<Block> CONCRETE2 = REGISTRY.register("concrete2", () -> new Block(stone(300.0F, 12.0F)
            .pushReaction(PushReaction.BLOCK)));
    // concrete3: setBlockUnbreakable(), texture concrete2 (registered name stays concrete3)
    public static final RegistryObject<Block> CONCRETE3 = REGISTRY.register("concrete3", () -> new Block(stone(-1.0F, 900.0F)
            .pushReaction(PushReaction.BLOCK)));
    public static final RegistryObject<Block> CONCRETE_GREEN = REGISTRY.register("concrete_green", () -> new Block(stone(200.0F, 11.1F)
            .pushReaction(PushReaction.BLOCK)));

    // BlockConcreteF: top/bottom texture concrete, sides concrete_f; drops cobblestone
    public static final RegistryObject<Block> CONCRETE_F = REGISTRY.register("concrete_f", () -> new Block(stone(100.0F, 6.0F)
            .pushReaction(PushReaction.BLOCK)));
    public static final RegistryObject<Block> CONCRETE_F2 = REGISTRY.register("concrete_f2", () -> new Block(stone(-1.0F, 900.0F)
            .pushReaction(PushReaction.BLOCK)));

    // BlockStone: hardness 8, resistance 5 -> 8 (after setHardness bump)
    public static final RegistryObject<Block> FORTIFIED_COBBLE = REGISTRY.register("fortified_cobble", () -> new Block(stone(8.0F, 8.0F)));
    public static final RegistryObject<Block> ROAD = REGISTRY.register("road", () -> new Block(stone(2.0F, 6.0F)));
    public static final RegistryObject<Block> ROAD2 = REGISTRY.register("road2", () -> new Block(stone(2.0F, 6.0F)));

    // BlockFalling (sand material, gravity)
    public static final RegistryObject<Block> SANDBAG = REGISTRY.register("sandbag", () -> new FallingBlock(BlockBehaviour.Properties.of()
            .mapColor(MapColor.SAND).sound(SoundType.SAND).strength(5.0F, 5.0F)));

    // BlockDebrisand / BlockFrozenDirt (ground material -> gravel sound, no tool requirement)
    public static final RegistryObject<Block> DEBRISAND = REGISTRY.register("debrisand", () -> new Block(BlockBehaviour.Properties.of()
            .mapColor(MapColor.DIRT).sound(SoundType.GRAVEL).strength(2.5F, 2.5F)));
    public static final RegistryObject<Block> FROZEN_DIRT = REGISTRY.register("frozen_dirt", () -> new Block(BlockBehaviour.Properties.of()
            .mapColor(MapColor.DIRT).sound(SoundType.GRAVEL).strength(2.5F, 2.5F)));

    // BlockArmor: hardness 100, resistance 50
    public static final RegistryObject<Block> ARMOR = REGISTRY.register("armor", () -> new Block(BlockBehaviour.Properties.of()
            .mapColor(MapColor.METAL).sound(SoundType.METAL).strength(100.0F, 30.0F).requiresCorrectToolForDrops()));
    public static final RegistryObject<Block> ARMOR2 = REGISTRY.register("armor2", () -> new Block(BlockBehaviour.Properties.of()
            .mapColor(MapColor.METAL).sound(SoundType.METAL).strength(100.0F, 30.0F).requiresCorrectToolForDrops()));

    // BlockArmorGlass: glass material, hardness 8.5, resistance 1.0, drops nothing, not a full occluder
    public static final RegistryObject<Block> ARMORED_GLASS = REGISTRY.register("armored_glass", () -> new Block(BlockBehaviour.Properties.of()
            .mapColor(MapColor.NONE).sound(SoundType.GLASS).strength(8.5F, 0.6F).noOcclusion().isValidSpawn((s, l, p, e) -> false)));

    // BlockUran: hardness 12.5, setLightLevel(0.7) -> light 10, drops itself
    public static final RegistryObject<Block> URANIUM = REGISTRY.register("uranium", () -> new Block(BlockBehaviour.Properties.of()
            .mapColor(MapColor.METAL).sound(SoundType.STONE).strength(12.5F, 12.5F).lightLevel(s -> 10).requiresCorrectToolForDrops()));

    // ---- Batch 2: stairs, slabs, decorations, destroyed blocks ----

    // BlockConcreteStairs(concrete, 0): drops cobblestone, hardness 200, resistance 19 -> 11.4,
    // harvest level 2, mobility flag 2 (piston cannot move); texture concrete2
    public static final RegistryObject<Block> CONCRETE_STAIRS = REGISTRY.register("concrete_stairs", () -> new StairBlock(
            CONCRETE.get().defaultBlockState(), BlockBehaviour.Properties.copy(CONCRETE.get()).strength(200.0F, 11.4F)));

    // BlockRoadSlab / road2Slab (BlockSlab(false, rock)): hardness 2, resistance 2 -> 6, drops itself
    public static final RegistryObject<Block> ROAD_SLAB = REGISTRY.register("road_slab", () -> new SlabBlock(BlockBehaviour.Properties.of()
            .mapColor(MapColor.STONE).sound(SoundType.STONE).strength(2.0F, 6.0F).requiresCorrectToolForDrops()));
    public static final RegistryObject<Block> ROAD2_SLAB = REGISTRY.register("road2_slab", () -> new SlabBlock(BlockBehaviour.Properties.of()
            .mapColor(MapColor.STONE).sound(SoundType.STONE).strength(2.0F, 6.0F).requiresCorrectToolForDrops()));

    // BlockRoadCone (Material.circuits): hardness 0.1, resistance 10 -> 2.0, no tool, drops itself
    public static final RegistryObject<Block> CONE = REGISTRY.register("cone", () -> new RoadConeBlock(BlockBehaviour.Properties.of()
            .mapColor(MapColor.NONE).sound(SoundType.STONE).strength(0.1F, 2.0F).noOcclusion()
            .isValidSpawn((s, l, p, e) -> false)));

    // BlockDestroyedWorkBench (Material.wood): hardness 2.5, resistance 12.5 -> 2.5, drops nothing
    public static final RegistryObject<Block> WORKBENCH_DESTROYED = REGISTRY.register("workbench_destroyed", () -> new Block(BlockBehaviour.Properties.of()
            .mapColor(MapColor.WOOD).sound(SoundType.WOOD).strength(2.5F, 2.5F)));

    // BlockDestroyedFurnace (Material.rock): hardness 3.5, resistance 17.5 -> 3.5, facing block, drops nothing
    public static final RegistryObject<Block> FURNACE_DESTROYED = REGISTRY.register("furnace_destroyed", () -> new DestroyedFurnaceBlock(BlockBehaviour.Properties.of()
            .mapColor(MapColor.STONE).sound(SoundType.STONE).strength(3.5F, 3.5F).requiresCorrectToolForDrops()));

    // BlockLamp (BlockGlass): hardness 0.3, resistance 10 -> 2.0, light 15 (on) / 0 (off), drops by loot table
    public static final RegistryObject<Block> BLOCK_LAMP = REGISTRY.register("block_lamp", () -> new Block(BlockBehaviour.Properties.of()
            .mapColor(MapColor.NONE).sound(SoundType.GLASS).strength(0.3F, 2.0F).lightLevel(s -> 15).noOcclusion()
            .isValidSpawn((s, l, p, e) -> false)));
    public static final RegistryObject<Block> BLOCK_LAMP_OFF = REGISTRY.register("block_lamp_off", () -> new Block(BlockBehaviour.Properties.of()
            .mapColor(MapColor.NONE).sound(SoundType.GLASS).strength(0.3F, 2.0F).noOcclusion()
            .isValidSpawn((s, l, p, e) -> false)));

    // BlockTempStone (Material.iron): hardness 0.1, resistance 10 -> 2.0, ticks randomly, drops nothing
    public static final RegistryObject<Block> TEMP_STONE = REGISTRY.register("temp_stone", () -> new TempStoneBlock(BlockBehaviour.Properties.of()
            .mapColor(MapColor.STONE).sound(SoundType.STONE).strength(0.1F, 2.0F).randomTicks().requiresCorrectToolForDrops()));

    // ---- Batch 3: fire source stone, empty shelves (3 variants of BlockShelf meta 0..2) ----

    // BlockFirestone (Material.rock): hardness 2.0 -> resistance 10 -> 2.0, isFireSource always true, drops cobblestone
    public static final RegistryObject<Block> FIRE_STONE = REGISTRY.register("fire_stone", () -> new FireStoneBlock(BlockBehaviour.Properties.of()
            .mapColor(MapColor.STONE).sound(SoundType.STONE).strength(2.0F, 2.0F).requiresCorrectToolForDrops()));

    // BlockShelf (Material.wood): hardness 1.5 -> resistance 10 -> 2.0, no tool requirement,
    // drops: 5% tabletop item, otherwise paper (TileShelf meta 0..2 -> separate blocks in 1.20.1)
    public static final RegistryObject<Block> EMPTY_BOOKSHELF = REGISTRY.register("empty_bookshelf", () -> new Block(BlockBehaviour.Properties.of()
            .mapColor(MapColor.WOOD).sound(SoundType.WOOD).strength(1.5F, 2.0F)));
    public static final RegistryObject<Block> EMPTY_BOOKSHELF2 = REGISTRY.register("empty_bookshelf2", () -> new Block(BlockBehaviour.Properties.of()
            .mapColor(MapColor.WOOD).sound(SoundType.WOOD).strength(1.5F, 2.0F)));
    public static final RegistryObject<Block> EMPTY_BOOKSHELF3 = REGISTRY.register("empty_bookshelf3", () -> new Block(BlockBehaviour.Properties.of()
            .mapColor(MapColor.WOOD).sound(SoundType.WOOD).strength(1.5F, 2.0F)));

    // ---- Batch 4: scrap (harvested only with crowbar or wrench, see CrowbarItem/WrenchItem) ----

    // BlockScrap (Material.iron): hardness 15, resistance 10 -> 6.0; drops: 0..3 scrap_material + 50% armature
    public static final RegistryObject<Block> SCRAP = REGISTRY.register("scrap", () -> new Block(BlockBehaviour.Properties.of()
            .mapColor(MapColor.METAL).sound(SoundType.METAL).strength(15.0F, 6.0F).requiresCorrectToolForDrops()));

    // ---- Batch 5: torches (BlockTorchBase + TileTorch; 1.7.10 meta 1..5 -> FACING state) ----

    private static BlockBehaviour.Properties torch(int light) {
        // 1.7.10 BlockTorch: hardness 0, wooden sound, default resistance 10 -> 2.0 explosion resistance
        return BlockBehaviour.Properties.of().mapColor(MapColor.NONE).sound(SoundType.WOOD).strength(0.0F, 2.0F)
                .lightLevel(s -> light).noCollission().noOcclusion().isValidSpawn((s, l, p, e) -> false);
    }

    // BlocksZp light: torch1 1.0 -> 15, torch2 0.9 -> 13, torch3 0.8 -> 12, torch4 0.7 -> 10, torch5 0.0 -> 0
    public static final RegistryObject<Block> TORCH1 = REGISTRY.register("torch1", () -> new ZpTorchBlock(1, torch(15)));
    public static final RegistryObject<Block> TORCH2 = REGISTRY.register("torch2", () -> new ZpTorchBlock(2, torch(13)));
    public static final RegistryObject<Block> TORCH3 = REGISTRY.register("torch3", () -> new ZpTorchBlock(3, torch(12)));
    public static final RegistryObject<Block> TORCH4 = REGISTRY.register("torch4", () -> new ZpTorchBlock(4, torch(10)));
    public static final RegistryObject<Block> TORCH5 = REGISTRY.register("torch5", () -> new ZpTorchBlock(5, torch(0)));

    // ---- Batch 6: wall lamps (BlockTorchLamp), wooden stakes and barbed wire (TileBlockWithDamage) ----

    // BlockTorchLamp (Material.circuits): hardness 0.3, resistance 10 -> 2.0, light 15 (lamp) / 0 (lamp_off)
    public static final RegistryObject<Block> LAMP = REGISTRY.register("lamp", () -> new TorchLampBlock(BlockBehaviour.Properties.of()
            .mapColor(MapColor.NONE).sound(SoundType.GLASS).strength(0.3F, 2.0F).lightLevel(s -> 15)
            .noCollission().noOcclusion().isValidSpawn((s, l, p, e) -> false)));
    public static final RegistryObject<Block> LAMP_OFF = REGISTRY.register("lamp_off", () -> new TorchLampBlock(BlockBehaviour.Properties.of()
            .mapColor(MapColor.NONE).sound(SoundType.GLASS).strength(0.3F, 2.0F)
            .noCollission().noOcclusion().isValidSpawn((s, l, p, e) -> false)));

    private static BlockBehaviour.Properties trap(float destroyTime, float explosionResistance) {
        // MaterialZp (wire/stakes): setRequiresTool (pickaxe), immovable mobility (pushReaction BLOCK)
        return BlockBehaviour.Properties.of().mapColor(MapColor.METAL).sound(SoundType.METAL)
                .strength(destroyTime, explosionResistance).requiresCorrectToolForDrops()
                .noCollission().noOcclusion().pushReaction(PushReaction.BLOCK);
    }

    // BlockStakes(false/true): hardness 1.25, resistance 0.5 -> 0.3; threshold hardness * 116 = 145; damage 1
    public static final RegistryObject<Block> WOODEN_STAKES = REGISTRY.register("wooden_stakes", () -> new DamageTrapBlock(
            true, 116.0F, false, null, ZpDamageTypes.STAKES, false, trap(1.25F, 0.3F).sound(SoundType.WOOD)));
    public static final RegistryObject<Block> WOODEN_STAKES_STAGE2 = REGISTRY.register("wooden_stakes_stage2", () -> new DamageTrapBlock(
            true, 116.0F, true, ZpBlocks.WOODEN_STAKES, ZpDamageTypes.STAKES, false, trap(1.25F, 0.3F).sound(SoundType.WOOD)));

    // BlockWire: hardness 8, resistance 2 -> 1.2, threshold 8 * 70 = 560, damage 1 or 2 at random
    public static final RegistryObject<Block> WIRE = REGISTRY.register("wire", () -> new DamageTrapBlock(
            false, 70.0F, false, null, ZpDamageTypes.WIRE, true, trap(8.0F, 1.2F)));
    // wire_stage2: hardness 4, resistance 1 -> 0.6, threshold 4 * 70 = 280
    public static final RegistryObject<Block> WIRE_STAGE2 = REGISTRY.register("wire_stage2", () -> new DamageTrapBlock(
            false, 70.0F, true, ZpBlocks.WIRE, ZpDamageTypes.WIRE, true, trap(4.0F, 0.6F)));
    // wire_reinforced: hardness 24, resistance 2 -> 1.2, threshold 24 * 70 = 1680
    public static final RegistryObject<Block> WIRE_REINFORCED = REGISTRY.register("wire_reinforced", () -> new DamageTrapBlock(
            false, 70.0F, true, ZpBlocks.WIRE_REINFORCED, ZpDamageTypes.WIRE, true, trap(24.0F, 1.2F)));
    // wire3: setBlockUnbreakable() + setResistance(1500) -> hardness -1 (inert), resistance 4500 -> 900; texture wire
    public static final RegistryObject<Block> WIRE3 = REGISTRY.register("wire3", () -> new DamageTrapBlock(
            false, 70.0F, true, ZpBlocks.WIRE3, ZpDamageTypes.WIRE, true, trap(-1.0F, 900.0F)));

    // ---- Batch 7: pumpkinNew (BlockPumpkinNew + TilePumpkin) ----

    // BlockPumpkinNew: hardness 0.5, resistance 10 -> 2.0, sound wood, light 1.0 -> 15,
    // no creative tab in 1.7.10 (func_149647_a(null)), drops lit_pumpkin (minecraft:jack_o_lantern)
    public static final RegistryObject<Block> PUMPKIN_NEW = REGISTRY.register("pumpkin_new", () -> new ZpPumpkinBlock(
            BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_ORANGE).sound(SoundType.WOOD).strength(0.5F, 2.0F)
                    .lightLevel(s -> 15)));

    // ---- Batch 8: mine (BlockMine: mobs pressure plate that explodes) ----

    // BlockMine (BlockPressurePlate, Material.iron, Sensitivity.mobs): hardness 1.5, resistance 10 -> 2.0,
    // stone sound, metal map colour, pickaxe tool required
    public static final RegistryObject<Block> MINE = REGISTRY.register("mine", () -> new MineBlock(BlockBehaviour.Properties.of()
            .mapColor(MapColor.METAL).sound(SoundType.STONE).strength(1.5F, 2.0F).requiresCorrectToolForDrops()));

    // ---- Batch 9: fluids (FluidsZp): lava_new, acid_block, toxicWater_block, portalZp ----

    private static BlockBehaviour.Properties fluidProps(float destroyTime, float explosionResistance) {
        // fluid blocks of 1.7.10: replaceable, no collision, liquid, no loot (harvested with a bucket)
        return BlockBehaviour.Properties.of().mapColor(MapColor.WATER).replaceable().noCollission()
                .strength(destroyTime, explosionResistance).pushReaction(PushReaction.DESTROY).noLootTable()
                .liquid().sound(SoundType.EMPTY);
    }

    // BlockLavaZp: light 15, setHardness(100) -> explosion resistance 100, active block entity (TileLava)
    public static final RegistryObject<Block> LAVA_NEW = REGISTRY.register("lava_new", () -> new ZpLavaBlock(
            (net.minecraft.world.level.material.FlowingFluid) ZpFluids.NEW_LAVA.get(),
            fluidProps(100.0F, 100.0F).mapColor(MapColor.FIRE).randomTicks().lightLevel(s -> 15)));

    // BlockAcid: setHardness(100) -> resistance 100, quanta per block 12
    public static final RegistryObject<Block> ACID_BLOCK = REGISTRY.register("acid_block", () -> new ZpAcidBlock(
            (net.minecraft.world.level.material.FlowingFluid) ZpFluids.ACID.get(), fluidProps(100.0F, 100.0F)));

    // BlockToxicwater: setHardness(100) -> resistance 100, quanta per block 14
    public static final RegistryObject<Block> TOXICWATER_BLOCK = REGISTRY.register("toxicwater_block", () -> new ZpToxicWaterBlock(
            (net.minecraft.world.level.material.FlowingFluid) ZpFluids.TOXIC_WATER.get(), fluidProps(100.0F, 100.0F)));

    // BlockZPPortal: setHardness(1000) -> resistance 1000, luminosity 8, quanta per block 0 (static fluid)
    public static final RegistryObject<Block> PORTAL_ZP = REGISTRY.register("portal_zp", () -> new ZpPortalBlock(
            (net.minecraft.world.level.material.FlowingFluid) ZpFluids.PORTAL.get(),
            fluidProps(1000.0F, 1000.0F).lightLevel(s -> 8).mapColor(MapColor.COLOR_PURPLE)));

    // ---- Stage A (batch 11): BlocksZp gas, barrier and radiation blocks (BlockGasBase subclasses) ----

    private static BlockBehaviour.Properties gasProps() {
        // 1.7.10 BlockGasBase extends Block(Material.portal): default hardness 5, resistance 10 -> 2.0,
        // mobility flag 2 (piston cannot move), render type -1 (invisible), drops nothing, not replaceable;
        // collision/outline shapes are emptied in GasBlock (except movement_barrier).
        return BlockBehaviour.Properties.of().mapColor(MapColor.NONE).sound(SoundType.STONE)
                .strength(5.0F, 2.0F).pushReaction(PushReaction.BLOCK).noLootTable().noOcclusion()
                .isValidSpawn((s, l, p, e) -> false);
    }

    // BlockRadiation (empty subclass of BlockGasBase; radiation effects are applied by the EntityManager logic)
    public static final RegistryObject<Block> RADIATION1 = REGISTRY.register("radiation1", () -> new GasBlock(gasProps()));
    public static final RegistryObject<Block> RADIATION2 = REGISTRY.register("radiation2", () -> new GasBlock(gasProps()));
    // BlockGas: 2% per tick a coloured cloud (0.3, 0.8, 0.3) drifting up with velocity y +0.1
    public static final RegistryObject<Block> GAS = REGISTRY.register("gas",
            () -> new CloudGasBlock(gasProps(), 0.3F, 0.8F, 0.3F, false));
    // BlockAcidCloud: coloured cloud (0.85, 1.0, 0.85), no drift, 0.1% chance of "random.fizz"
    public static final RegistryObject<Block> ACID_CLOUD = REGISTRY.register("acid_cloud",
            () -> new CloudGasBlock(gasProps(), 0.85F, 1.0F, 0.85F, true));
    // BlockInstantEffect(false, PotionEffect(26, 21600)): zombie plague, applied only if not already active
    public static final RegistryObject<Block> VIRUS = REGISTRY.register("virus", () -> new InstantEffectGasBlock(gasProps(), false,
            new InstantEffectGasBlock.EffectSpec(() -> ZpEffects.ZOMBIE_PLAGUE.get(), 21600, 0)));
    // BlockInstantEffect(true, PotionEffect(17, 1200), PotionEffect(31, 1200)): hunger + dehydration, always refreshed
    public static final RegistryObject<Block> HUNGER = REGISTRY.register("hunger", () -> new InstantEffectGasBlock(gasProps(), true,
            new InstantEffectGasBlock.EffectSpec(() -> MobEffects.HUNGER, 1200, 0),
            new InstantEffectGasBlock.EffectSpec(() -> ZpEffects.DEHYDRATION.get(), 1200, 0)));
    // BlockZombieBarrier / BlockLivingBarrier (empty subclasses; entity removal is done by EntityManager)
    public static final RegistryObject<Block> BARRIER = REGISTRY.register("barrier", () -> new GasBlock(gasProps()));
    public static final RegistryObject<Block> LIVING_BARRIER = REGISTRY.register("living_barrier", () -> new GasBlock(gasProps()));
    // BlockMovementBarrier: full cube collision for everything except creative players
    public static final RegistryObject<Block> MOVEMENT_BARRIER = REGISTRY.register("movement_barrier",
            () -> new MovementBarrierGasBlock(gasProps()));

    // ---- Stage B: BlocksZp fun blocks (BlockC300 / BlockPancir / BlockKalibr: BlockStone + ITileEntityProvider) ----

    private static BlockBehaviour.Properties tacticalProps() {
        // 1.7.10 BlockStone (hardness 1.5, resistance 10) + setHardness(5.0F):
        // setHardness raises blockResistance to hardness * 5 = 25 -> explosion resistance 25 / 5 = 5.0;
        // metal step sound (soundTypeMetal), getItemDropped -> null (nothing drops)
        return BlockBehaviour.Properties.of().mapColor(MapColor.STONE).sound(SoundType.METAL)
                .strength(5.0F, 5.0F).noLootTable();
    }

    // registration order of BlocksZp.register: pancirBlock, c300Block, kalibrBlock
    public static final RegistryObject<Block> PANCIR_BLOCK = REGISTRY.register("pancir_block",
            () -> new TacticalBlock(TacticalBlock.Kind.PANCIR, tacticalProps()));
    public static final RegistryObject<Block> C300_BLOCK = REGISTRY.register("c300_block",
            () -> new TacticalBlock(TacticalBlock.Kind.C300, tacticalProps()));
    public static final RegistryObject<Block> KALIBR_BLOCK = REGISTRY.register("kalibr_block",
            () -> new TacticalBlock(TacticalBlock.Kind.KALIBR, tacticalProps()));

    // 1.7.10 BlocksZp.sand_layer (BlockLayer): hardness 0.1, sand sound, decorations tab, placed by rain
    public static final RegistryObject<Block> SAND_LAYER = REGISTRY.register("sand_layer",
            () -> new ru.bouh.zombieplague2.blocks.SandLayerBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.SAND).sound(SoundType.SAND).strength(0.1F).noOcclusion().dynamicShape()));
    // 1.7.10 BlocksZp.gravel_layer (second BlockLayer): hardness 0.1, gravel sound, decorations tab, drops gravel
    public static final RegistryObject<Block> GRAVEL_LAYER = REGISTRY.register("gravel_layer",
            () -> new ru.bouh.zombieplague2.blocks.GravelLayerBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.STONE).sound(SoundType.GRAVEL).strength(0.1F).noOcclusion().dynamicShape()));

    // ---- 1.7.10 LootCasesZp: 18 loot cases + tier_x_safe (BlockLootCase = BlockChest type 3,
    // unbreakable, resistance 9999, wood sound, no drops). Order and spawn chances follow LootCasesZp. ----
    private static BlockBehaviour.Properties lootCaseProps() {
        return BlockBehaviour.Properties.of().mapColor(MapColor.WOOD).sound(SoundType.WOOD)
                .strength(-1.0F, 9999.0F).noLootTable();
    }

    private static RegistryObject<Block> lootCase(String name, String groupName,
                                                  float chance, boolean addTrash, boolean safe, int tier) {
        return REGISTRY.register(name, () -> new ru.bouh.zombieplague2.blocks.ZpLootCaseBlock(groupName, chance, addTrash, safe, tier, lootCaseProps()));
    }

    public static final RegistryObject<Block> TIER1_CHEST = lootCase("tier1_chest", "Tier1Village", 0.4F, true, false, 1);
    public static final RegistryObject<Block> TIER2_CHEST = lootCase("tier2_chest", "Tier2Village", 0.6F, true, false, 2);
    public static final RegistryObject<Block> TIER3_CHEST = lootCase("tier3_chest", "Tier1City", 0.5F, true, false, 3);
    public static final RegistryObject<Block> TIER4_CHEST = lootCase("tier4_chest", "Tier1Police", 0.6F, true, false, 4);
    public static final RegistryObject<Block> TIER5_CHEST = lootCase("tier5_chest", "Tier1Industry", 0.5F, true, false, 5);
    public static final RegistryObject<Block> TIER6_CHEST = lootCase("tier6_chest", "Tier2Industry", 0.65F, true, false, 6);
    public static final RegistryObject<Block> TIER7_CHEST = lootCase("tier7_chest", "Tier1Military", 0.5F, true, false, 7);
    public static final RegistryObject<Block> TIER8_CHEST = lootCase("tier8_chest", "Tier2Military", 0.65F, true, false, 8);
    public static final RegistryObject<Block> TIER9_CHEST = lootCase("tier9_chest", "Tier3Military", 0.75F, true, false, 9);
    public static final RegistryObject<Block> TIER10_CHEST = lootCase("tier10_chest", "Tier1Medicine", 0.35F, true, false, 10);
    public static final RegistryObject<Block> TIER11_CHEST = lootCase("tier11_chest", "Tier2Medicine", 0.65F, true, false, 11);
    public static final RegistryObject<Block> TIER12_CHEST = lootCase("tier12_chest", "Tier1Food", 0.8F, true, false, 12);
    public static final RegistryObject<Block> TIER13_CHEST = lootCase("tier13_chest", "Tier1Ammo", 0.8F, true, false, 13);
    public static final RegistryObject<Block> TIER14_CHEST = lootCase("tier14_chest", "Tier2Ammo", 0.8F, true, false, 14);
    public static final RegistryObject<Block> TIER15_CHEST = lootCase("tier15_chest", "Tier1Hunting", 0.6F, true, false, 15);
    public static final RegistryObject<Block> TIER16_CHEST = lootCase("tier16_chest", "Tier2Hunting", 0.7F, true, false, 16);
    public static final RegistryObject<Block> TIER17_CHEST = lootCase("tier17_chest", "Tier1MegaCity", 0.6F, true, false, 17);
    public static final RegistryObject<Block> TIER18_CHEST = lootCase("tier18_chest", "Tier1Labs", 0.9F, true, false, 18);
    public static final RegistryObject<Block> TIER_X_SAFE = lootCase("tier_x_safe", "TierXSafe", 1.0F, true, true, 19);

    private ZpBlocks() {
    }
}
