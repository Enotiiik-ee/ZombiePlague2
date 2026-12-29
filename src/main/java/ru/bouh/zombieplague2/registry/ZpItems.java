package ru.bouh.zombieplague2.registry;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.AxeItem;
import net.minecraft.world.item.HoeItem;
import net.minecraft.world.item.PickaxeItem;
import net.minecraft.world.item.ShovelItem;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.BucketItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import ru.bouh.zombieplague2.ZombiePlague2Mod;
import ru.bouh.zombieplague2.items.CamoType;
import ru.bouh.zombieplague2.items.CraftingToolItem;
import ru.bouh.zombieplague2.items.CrowbarItem;
import ru.bouh.zombieplague2.items.ItemRocket;
import ru.bouh.zombieplague2.items.MatchesItem;
import ru.bouh.zombieplague2.items.MaterialBundleItem;
import ru.bouh.zombieplague2.items.MetalScissorsItem;
import ru.bouh.zombieplague2.items.SpecialMeleeItems;
import ru.bouh.zombieplague2.items.SkillBookItem;
import ru.bouh.zombieplague2.player.skills.Skill;
import ru.bouh.zombieplague2.items.WrenchItem;
import ru.bouh.zombieplague2.food.FoodBeer;
import ru.bouh.zombieplague2.food.FoodCactusBowl;
import ru.bouh.zombieplague2.food.FoodCan;
import ru.bouh.zombieplague2.food.FoodCommon;
import ru.bouh.zombieplague2.food.FoodDrink;
import ru.bouh.zombieplague2.food.FoodDrinkCactus;
import ru.bouh.zombieplague2.food.FoodDrinkGlass;
import ru.bouh.zombieplague2.food.FoodDrinkStimulator;
import ru.bouh.zombieplague2.food.FoodEgg;
import ru.bouh.zombieplague2.food.FoodFish;
import ru.bouh.zombieplague2.food.FoodMemElixir;
import ru.bouh.zombieplague2.food.FoodNuka;
import ru.bouh.zombieplague2.food.FoodRotMass;
import ru.bouh.zombieplague2.food.FoodRottenApple;
import ru.bouh.zombieplague2.food.FoodSoda;
import ru.bouh.zombieplague2.food.FoodVodka;
import ru.bouh.zombieplague2.food.FoodWaterFish;
import ru.bouh.zombieplague2.items.ZpArmorItem;
import ru.bouh.zombieplague2.items.ZpTiers;
import ru.bouh.zombieplague2.medicine.LegacyPotionEffect;
import ru.bouh.zombieplague2.medicine.MedicineAi2;
import ru.bouh.zombieplague2.medicine.MedicineAid;
import ru.bouh.zombieplague2.medicine.MedicineAntidoteSyringe;
import ru.bouh.zombieplague2.medicine.MedicineAntivirusSyringe;
import ru.bouh.zombieplague2.medicine.MedicineBandage;
import ru.bouh.zombieplague2.medicine.MedicineBloodBag;
import ru.bouh.zombieplague2.medicine.MedicineCoke;
import ru.bouh.zombieplague2.medicine.MedicineDeathSyringe;
import ru.bouh.zombieplague2.medicine.MedicinePill;
import ru.bouh.zombieplague2.medicine.MedicinePoisonousPill;
import ru.bouh.zombieplague2.medicine.MedicineSyringe;
import ru.bouh.zombieplague2.medicine.MedicineTire;

import javax.annotation.Nullable;
import java.util.List;

/**
 * Item registry, batch 1: block items for ZpBlocks + the four items used as their drops.
 * Stack sizes from ItemsZp (ConfigZp.newStackSizes defaults to true -> raw ores stack to 16).
 */
public final class ZpItems {
    public static final DeferredRegister<Item> REGISTRY =
            DeferredRegister.create(ForgeRegistries.ITEMS, ZombiePlague2Mod.MODID);

    private static RegistryObject<Item> blockItem(String name, RegistryObject<? extends net.minecraft.world.level.block.Block> block) {
        return REGISTRY.register(name, () -> new BlockItem(block.get(), new Item.Properties()));
    }

    /** Loot case items: rendered through ZpLootCaseItemRenderer with the tier chest texture. */
    private static RegistryObject<Item> lootCaseItem(String name, RegistryObject<? extends net.minecraft.world.level.block.Block> block) {
        return REGISTRY.register(name, () -> new ru.bouh.zombieplague2.items.ZpLootCaseItem(block.get(), new Item.Properties()));
    }

    // BlocksZp batch 1 (creative tab: blocks)
    public static final RegistryObject<Item> TITAN_ITEM = blockItem("titan", ZpBlocks.TITAN);
    public static final RegistryObject<Item> LAB_ITEM = blockItem("lab", ZpBlocks.LAB);
    public static final RegistryObject<Item> COPPER_BLOCK_ITEM = blockItem("copper_block", ZpBlocks.COPPER_BLOCK);
    public static final RegistryObject<Item> COPPER_ORE_ITEM = blockItem("copper_ore", ZpBlocks.COPPER_ORE);
    public static final RegistryObject<Item> TITAN_ORE_ITEM = blockItem("titan_ore", ZpBlocks.TITAN_ORE);
    public static final RegistryObject<Item> CONCRETE_ITEM = blockItem("concrete", ZpBlocks.CONCRETE);
    public static final RegistryObject<Item> CONCRETE2_ITEM = blockItem("concrete2", ZpBlocks.CONCRETE2);
    public static final RegistryObject<Item> CONCRETE3_ITEM = blockItem("concrete3", ZpBlocks.CONCRETE3);
    public static final RegistryObject<Item> CONCRETE_GREEN_ITEM = blockItem("concrete_green", ZpBlocks.CONCRETE_GREEN);
    public static final RegistryObject<Item> CONCRETE_F_ITEM = blockItem("concrete_f", ZpBlocks.CONCRETE_F);
    public static final RegistryObject<Item> CONCRETE_F2_ITEM = blockItem("concrete_f2", ZpBlocks.CONCRETE_F2);
    public static final RegistryObject<Item> FORTIFIED_COBBLE_ITEM = blockItem("fortified_cobble", ZpBlocks.FORTIFIED_COBBLE);
    public static final RegistryObject<Item> ROAD_ITEM = blockItem("road", ZpBlocks.ROAD);
    public static final RegistryObject<Item> ROAD2_ITEM = blockItem("road2", ZpBlocks.ROAD2);
    public static final RegistryObject<Item> SANDBAG_ITEM = blockItem("sandbag", ZpBlocks.SANDBAG);
    public static final RegistryObject<Item> DEBRISAND_ITEM = blockItem("debrisand", ZpBlocks.DEBRISAND);
    public static final RegistryObject<Item> FROZEN_DIRT_ITEM = blockItem("frozen_dirt", ZpBlocks.FROZEN_DIRT);
    public static final RegistryObject<Item> ARMOR_ITEM = blockItem("armor", ZpBlocks.ARMOR);
    public static final RegistryObject<Item> ARMOR2_ITEM = blockItem("armor2", ZpBlocks.ARMOR2);
    public static final RegistryObject<Item> ARMORED_GLASS_ITEM = blockItem("armored_glass", ZpBlocks.ARMORED_GLASS);
    public static final RegistryObject<Item> URANIUM_ITEM = blockItem("uranium", ZpBlocks.URANIUM);

    // BlocksZp batch 2 (stairs/slabs: blocks tab; decorations: decorations tab)
    public static final RegistryObject<Item> CONCRETE_STAIRS_ITEM = blockItem("concrete_stairs", ZpBlocks.CONCRETE_STAIRS);
    public static final RegistryObject<Item> ROAD_SLAB_ITEM = blockItem("road_slab", ZpBlocks.ROAD_SLAB);
    public static final RegistryObject<Item> ROAD2_SLAB_ITEM = blockItem("road2_slab", ZpBlocks.ROAD2_SLAB);
    public static final RegistryObject<Item> CONE_ITEM = blockItem("cone", ZpBlocks.CONE);
    public static final RegistryObject<Item> WORKBENCH_DESTROYED_ITEM = blockItem("workbench_destroyed", ZpBlocks.WORKBENCH_DESTROYED);
    public static final RegistryObject<Item> FURNACE_DESTROYED_ITEM = blockItem("furnace_destroyed", ZpBlocks.FURNACE_DESTROYED);
    public static final RegistryObject<Item> BLOCK_LAMP_ITEM = blockItem("block_lamp", ZpBlocks.BLOCK_LAMP);
    public static final RegistryObject<Item> BLOCK_LAMP_OFF_ITEM = blockItem("block_lamp_off", ZpBlocks.BLOCK_LAMP_OFF);
    public static final RegistryObject<Item> TEMP_STONE_ITEM = blockItem("temp_stone", ZpBlocks.TEMP_STONE);

    // BlocksZp batch 3 (blocks tab)
    public static final RegistryObject<Item> FIRE_STONE_ITEM = blockItem("fire_stone", ZpBlocks.FIRE_STONE);
    public static final RegistryObject<Item> EMPTY_BOOKSHELF_ITEM = blockItem("empty_bookshelf", ZpBlocks.EMPTY_BOOKSHELF);
    public static final RegistryObject<Item> EMPTY_BOOKSHELF2_ITEM = blockItem("empty_bookshelf2", ZpBlocks.EMPTY_BOOKSHELF2);
    public static final RegistryObject<Item> EMPTY_BOOKSHELF3_ITEM = blockItem("empty_bookshelf3", ZpBlocks.EMPTY_BOOKSHELF3);

    // ItemsZp: plain items (creative tab: items)
    public static final RegistryObject<Item> RAW_COPPER = REGISTRY.register("raw_copper", () -> new Item(new Item.Properties().stacksTo(16)));
    public static final RegistryObject<Item> RAW_TITAN = REGISTRY.register("raw_titan", () -> new Item(new Item.Properties().stacksTo(16)));
    public static final RegistryObject<Item> ARMOR_MATERIAL = REGISTRY.register("armor_material", () -> new Item(new Item.Properties().stacksTo(8)));
    public static final RegistryObject<Item> SCRAP_MATERIAL = REGISTRY.register("scrap_material", () -> new Item(new Item.Properties().stacksTo(64)));
    public static final RegistryObject<Item> TABLE = REGISTRY.register("table", () -> new Item(new Item.Properties().stacksTo(6)));

    // BlocksZp batch 4
    public static final RegistryObject<Item> SCRAP_ITEM = blockItem("scrap", ZpBlocks.SCRAP);

    // ItemsZp batch 4: melee (armature 4.0 damage, crowbar 5.0 damage, both swords in 1.7.10) and wrench
    public static final RegistryObject<Item> ARMATURE = REGISTRY.register("armature",
            () -> new SwordItem(ZpTiers.ARMATURE, 3, -2.4F, new Item.Properties()));
    public static final RegistryObject<Item> CROWBAR = REGISTRY.register("crowbar",
            () -> new CrowbarItem(ZpTiers.CROWBAR, 3, -2.4F, new Item.Properties()));
    public static final RegistryObject<Item> WRENCH = REGISTRY.register("wrench",
            () -> new WrenchItem(new Item.Properties().stacksTo(1).durability(48)));

    // BlocksZp batch 5: torches (torch1 is technical, not in a creative tab; torch2..torch5 in decorations)
    public static final RegistryObject<Item> TORCH1_ITEM = blockItem("torch1", ZpBlocks.TORCH1);
    public static final RegistryObject<Item> TORCH2_ITEM = blockItem("torch2", ZpBlocks.TORCH2);
    public static final RegistryObject<Item> TORCH3_ITEM = blockItem("torch3", ZpBlocks.TORCH3);
    public static final RegistryObject<Item> TORCH4_ITEM = blockItem("torch4", ZpBlocks.TORCH4);
    public static final RegistryObject<Item> TORCH5_ITEM = blockItem("torch5", ZpBlocks.TORCH5);

    // BlocksZp batch 6: lamps (decorations), stakes and wire (blocks)
    public static final RegistryObject<Item> LAMP_ITEM = blockItem("lamp", ZpBlocks.LAMP);
    public static final RegistryObject<Item> LAMP_OFF_ITEM = blockItem("lamp_off", ZpBlocks.LAMP_OFF);
    public static final RegistryObject<Item> WOODEN_STAKES_ITEM = blockItem("wooden_stakes", ZpBlocks.WOODEN_STAKES);
    public static final RegistryObject<Item> WOODEN_STAKES_STAGE2_ITEM = blockItem("wooden_stakes_stage2", ZpBlocks.WOODEN_STAKES_STAGE2);
    public static final RegistryObject<Item> WIRE_ITEM = blockItem("wire", ZpBlocks.WIRE);
    public static final RegistryObject<Item> WIRE_STAGE2_ITEM = blockItem("wire_stage2", ZpBlocks.WIRE_STAGE2);
    public static final RegistryObject<Item> WIRE_REINFORCED_ITEM = blockItem("wire_reinforced", ZpBlocks.WIRE_REINFORCED);
    public static final RegistryObject<Item> WIRE3_ITEM = blockItem("wire3", ZpBlocks.WIRE3);

    // BlocksZp batch 7: pumpkinNew (technical block, no creative tab in 1.7.10)
    public static final RegistryObject<Item> PUMPKIN_NEW_ITEM = blockItem("pumpkin_new", ZpBlocks.PUMPKIN_NEW);

    // Batch 8: mine block item + metal scissors (ItemsZp.m_scissors: 16 durability, stack 1, tools tab)
    public static final RegistryObject<Item> MINE_ITEM = blockItem("mine", ZpBlocks.MINE);
    public static final RegistryObject<Item> M_SCISSORS = REGISTRY.register("m_scissors",
            () -> new MetalScissorsItem(new Item.Properties().stacksTo(1).durability(16)));

    // FluidsZp batch 9: 1.7.10 registered items for the fluid blocks as well (portalZp was in admin_blocks)
    public static final RegistryObject<Item> LAVA_NEW_ITEM = blockItem("lava_new", ZpBlocks.LAVA_NEW);
    public static final RegistryObject<Item> ACID_BLOCK_ITEM = blockItem("acid_block", ZpBlocks.ACID_BLOCK);
    public static final RegistryObject<Item> TOXICWATER_BLOCK_ITEM = blockItem("toxicwater_block", ZpBlocks.TOXICWATER_BLOCK);
    public static final RegistryObject<Item> PORTAL_ZP_ITEM = blockItem("portal_zp", ZpBlocks.PORTAL_ZP);

    // ItemsZp batch 10: fluid buckets (1.7.10 ItemFluidBucket(FluidsZp.acidblock / toxicwater_block, ...)):
    // items tab, stack 1, empty bucket as the container item
    public static final RegistryObject<Item> ACID_BUCKET = REGISTRY.register("acid_bucket",
            () -> new BucketItem(ZpFluids.ACID, new Item.Properties().stacksTo(1).craftRemainder(Items.BUCKET)));
    public static final RegistryObject<Item> TOXICWATER_BUCKET = REGISTRY.register("toxicwater_bucket",
            () -> new BucketItem(ZpFluids.TOXIC_WATER, new Item.Properties().stacksTo(1).craftRemainder(Items.BUCKET)));

    // Stage A: BlocksZp gas/barrier/radiation blocks (creative tab: admin_blocks; items are invisible like the blocks)
    public static final RegistryObject<Item> RADIATION1_ITEM = blockItem("radiation1", ZpBlocks.RADIATION1);
    public static final RegistryObject<Item> RADIATION2_ITEM = blockItem("radiation2", ZpBlocks.RADIATION2);
    public static final RegistryObject<Item> GAS_ITEM = blockItem("gas", ZpBlocks.GAS);
    public static final RegistryObject<Item> ACID_CLOUD_ITEM = blockItem("acid_cloud", ZpBlocks.ACID_CLOUD);
    public static final RegistryObject<Item> VIRUS_ITEM = blockItem("virus", ZpBlocks.VIRUS);
    public static final RegistryObject<Item> HUNGER_ITEM = blockItem("hunger", ZpBlocks.HUNGER);
    public static final RegistryObject<Item> BARRIER_ITEM = blockItem("barrier", ZpBlocks.BARRIER);
    public static final RegistryObject<Item> LIVING_BARRIER_ITEM = blockItem("living_barrier", ZpBlocks.LIVING_BARRIER);
    public static final RegistryObject<Item> MOVEMENT_BARRIER_ITEM = blockItem("movement_barrier", ZpBlocks.MOVEMENT_BARRIER);

    // Stage A: ItemsZp armour sets (ItemsZp items.armor.ItemArmor, special_costume_mat / special_costume2_mat, armor tab)
    public static final RegistryObject<Item> RAD_HELMET = REGISTRY.register("rad_helmet",
            () -> new ArmorItem(ZpArmorMaterials.SPECIAL_COSTUME, ArmorItem.Type.HELMET, new Item.Properties()));
    public static final RegistryObject<Item> RAD_CHESTPLATE = REGISTRY.register("rad_chestplate",
            () -> new ArmorItem(ZpArmorMaterials.SPECIAL_COSTUME, ArmorItem.Type.CHESTPLATE, new Item.Properties()));
    public static final RegistryObject<Item> RAD_LEGGINGS = REGISTRY.register("rad_leggings",
            () -> new ArmorItem(ZpArmorMaterials.SPECIAL_COSTUME, ArmorItem.Type.LEGGINGS, new Item.Properties()));
    public static final RegistryObject<Item> RAD_BOOTS = REGISTRY.register("rad_boots",
            () -> new ArmorItem(ZpArmorMaterials.SPECIAL_COSTUME, ArmorItem.Type.BOOTS, new Item.Properties()));
    public static final RegistryObject<Item> INDCOSTUME_HELMET = REGISTRY.register("indcostume_helmet",
            () -> new ArmorItem(ZpArmorMaterials.SPECIAL_COSTUME2, ArmorItem.Type.HELMET, new Item.Properties()));
    public static final RegistryObject<Item> INDCOSTUME_CHESTPLATE = REGISTRY.register("indcostume_chestplate",
            () -> new ArmorItem(ZpArmorMaterials.SPECIAL_COSTUME2, ArmorItem.Type.CHESTPLATE, new Item.Properties()));
    public static final RegistryObject<Item> INDCOSTUME_LEGGINGS = REGISTRY.register("indcostume_leggings",
            () -> new ArmorItem(ZpArmorMaterials.SPECIAL_COSTUME2, ArmorItem.Type.LEGGINGS, new Item.Properties()));
    public static final RegistryObject<Item> INDCOSTUME_BOOTS = REGISTRY.register("indcostume_boots",
            () -> new ArmorItem(ZpArmorMaterials.SPECIAL_COSTUME2, ArmorItem.Type.BOOTS, new Item.Properties()));

    // Stage B: BlocksZp fun blocks (creative tab: fun)
    public static final RegistryObject<Item> PANCIR_BLOCK_ITEM = blockItem("pancir_block", ZpBlocks.PANCIR_BLOCK);
    public static final RegistryObject<Item> C300_BLOCK_ITEM = blockItem("c300_block", ZpBlocks.C300_BLOCK);
    public static final RegistryObject<Item> KALIBR_BLOCK_ITEM = blockItem("kalibr_block", ZpBlocks.KALIBR_BLOCK);

    // Stage B: ItemsZp fun rocket items (ItemRocket, creative tab: fun).
    // 1.7.10 registry names are _pancirRocket (stack 14), _c300Rocket (stack 4), _kalibrRocket (stack 4);
    // 1.20.1 resource locations must be lowercase.
    public static final RegistryObject<Item> PANCIR_ROCKET = REGISTRY.register("_pancirrocket",
            () -> new ItemRocket(new Item.Properties().stacksTo(14)));
    public static final RegistryObject<Item> C300_ROCKET = REGISTRY.register("_c300rocket",
            () -> new ItemRocket(new Item.Properties().stacksTo(4)));
    public static final RegistryObject<Item> KALIBR_ROCKET = REGISTRY.register("_kalibrrocket",
            () -> new ItemRocket(new Item.Properties().stacksTo(4)));
    public static final RegistryObject<Item> SOLNCEPEK_ROCKET = REGISTRY.register("_solncepekrocket",
            () -> new ItemRocket(new Item.Properties().stacksTo(10)));
    public static final RegistryObject<Item> KATYUSHA_ROCKET = REGISTRY.register("_katyusharocket",
            () -> new ItemRocket(new Item.Properties().stacksTo(64)));
    public static final RegistryObject<Item> GRAD_ROCKET = REGISTRY.register("_gradrocket",
            () -> new ItemRocket(new Item.Properties().stacksTo(48)));
    public static final RegistryObject<Item> GERAN2 = REGISTRY.register("_geran2",
            () -> new ItemRocket(new Item.Properties().stacksTo(4)));
    public static final RegistryObject<Item> ISKANDER_ROCKET = REGISTRY.register("_iskanderrocket",
            () -> new ItemRocket(new Item.Properties().stacksTo(1)));
    public static final RegistryObject<Item> R27_ROCKET = REGISTRY.register("_r27rocket",
            () -> new ItemRocket(new Item.Properties().stacksTo(8)));
    public static final RegistryObject<Item> OVOD_ROCKET = REGISTRY.register("_ovodrocket",
            () -> new ItemRocket(new Item.Properties().stacksTo(4)));
    public static final RegistryObject<Item> X101_ROCKET = REGISTRY.register("_x101rocket",
            () -> new ItemRocket(new Item.Properties().stacksTo(2)));
    public static final RegistryObject<Item> URAGAN_ROCKET = REGISTRY.register("_uraganrocket",
            () -> new ItemRocket(new Item.Properties().stacksTo(16)));
    public static final RegistryObject<Item> BASTION_ROCKET = REGISTRY.register("_bastionrocket",
            () -> new ItemRocket(new Item.Properties().stacksTo(1)));
    public static final RegistryObject<Item> KINZHAL_ROCKET = REGISTRY.register("_kinzhalrocket",
            () -> new ItemRocket(new Item.Properties().stacksTo(1)));
    public static final RegistryObject<Item> TRANSMITTER_TACTIC = REGISTRY.register("transmitter_tactic",
            () -> new ru.bouh.zombieplague2.items.ItemTransmitterTactic(new Item.Properties().stacksTo(1)));
    // 1.7.10 ItemsZp.transmitter: max stack 1, max damage 8 (TabsZP.tools)
    public static final RegistryObject<Item> TRANSMITTER = REGISTRY.register("transmitter",
            () -> new ru.bouh.zombieplague2.items.ItemTransmitter(new Item.Properties().stacksTo(1).durability(8)));
    // 1.7.10 BlocksZp.sand_layer item (ItemBlockLayer, decorations tab)
    public static final RegistryObject<Item> SAND_LAYER_ITEM = blockItem("sand_layer", ZpBlocks.SAND_LAYER);
    public static final RegistryObject<Item> GRAVEL_LAYER_ITEM = blockItem("gravel_layer", ZpBlocks.GRAVEL_LAYER);

    // 1.7.10 LootCasesZp items (creative tab: lootCases)
    public static final RegistryObject<Item> TIER1_CHEST_ITEM = lootCaseItem("tier1_chest", ZpBlocks.TIER1_CHEST);
    public static final RegistryObject<Item> TIER2_CHEST_ITEM = lootCaseItem("tier2_chest", ZpBlocks.TIER2_CHEST);
    public static final RegistryObject<Item> TIER3_CHEST_ITEM = lootCaseItem("tier3_chest", ZpBlocks.TIER3_CHEST);
    public static final RegistryObject<Item> TIER4_CHEST_ITEM = lootCaseItem("tier4_chest", ZpBlocks.TIER4_CHEST);
    public static final RegistryObject<Item> TIER5_CHEST_ITEM = lootCaseItem("tier5_chest", ZpBlocks.TIER5_CHEST);
    public static final RegistryObject<Item> TIER6_CHEST_ITEM = lootCaseItem("tier6_chest", ZpBlocks.TIER6_CHEST);
    public static final RegistryObject<Item> TIER7_CHEST_ITEM = lootCaseItem("tier7_chest", ZpBlocks.TIER7_CHEST);
    public static final RegistryObject<Item> TIER8_CHEST_ITEM = lootCaseItem("tier8_chest", ZpBlocks.TIER8_CHEST);
    public static final RegistryObject<Item> TIER9_CHEST_ITEM = lootCaseItem("tier9_chest", ZpBlocks.TIER9_CHEST);
    public static final RegistryObject<Item> TIER10_CHEST_ITEM = lootCaseItem("tier10_chest", ZpBlocks.TIER10_CHEST);
    public static final RegistryObject<Item> TIER11_CHEST_ITEM = lootCaseItem("tier11_chest", ZpBlocks.TIER11_CHEST);
    public static final RegistryObject<Item> TIER12_CHEST_ITEM = lootCaseItem("tier12_chest", ZpBlocks.TIER12_CHEST);
    public static final RegistryObject<Item> TIER13_CHEST_ITEM = lootCaseItem("tier13_chest", ZpBlocks.TIER13_CHEST);
    public static final RegistryObject<Item> TIER14_CHEST_ITEM = lootCaseItem("tier14_chest", ZpBlocks.TIER14_CHEST);
    public static final RegistryObject<Item> TIER15_CHEST_ITEM = lootCaseItem("tier15_chest", ZpBlocks.TIER15_CHEST);
    public static final RegistryObject<Item> TIER16_CHEST_ITEM = lootCaseItem("tier16_chest", ZpBlocks.TIER16_CHEST);
    public static final RegistryObject<Item> TIER17_CHEST_ITEM = lootCaseItem("tier17_chest", ZpBlocks.TIER17_CHEST);
    public static final RegistryObject<Item> TIER18_CHEST_ITEM = lootCaseItem("tier18_chest", ZpBlocks.TIER18_CHEST);
    public static final RegistryObject<Item> TIER_X_SAFE_ITEM = lootCaseItem("tier_x_safe", ZpBlocks.TIER_X_SAFE);

    // ---- Stage D / batch 13: ItemsZp plain items (new Item(), no behaviour beyond stack/durability) ----

    private static RegistryObject<Item> item(String name, int stack) {
        return REGISTRY.register(name, () -> new Item(new Item.Properties().stacksTo(stack)));
    }

    /** 1.7.10 func_77656_e(maxDamage) + func_77625_d(1): .durability() sets stack size 1 as well. */
    private static RegistryObject<Item> durable(String name, int maxDamage) {
        return REGISTRY.register(name, () -> new Item(new Item.Properties().durability(maxDamage)));
    }

    // items tab (ItemsZp init order)
    public static final RegistryObject<Item> CUSTOM_GUNPOWDER = item("custom_gunpowder", 16);
    // ConfigZp.newStackSizes defaults to true -> raw ores stack to 16
    public static final RegistryObject<Item> RAW_IRON = item("raw_iron", 16);
    public static final RegistryObject<Item> RAW_GOLD = item("raw_gold", 16);
    public static final RegistryObject<Item> LUBRICANT = item("lubricant", 1);
    public static final RegistryObject<Item> ELECTRONIC = item("electronic", 16);
    public static final RegistryObject<Item> SOLID_FUEL = item("solid_fuel", 4);
    public static final RegistryObject<Item> BATTERY = item("battery", 16);
    public static final RegistryObject<Item> COPPER_INGOT = item("copper_ingot", 16);
    public static final RegistryObject<Item> BRASS_NUGGET = item("brass_nugget", 64);
    public static final RegistryObject<Item> FISH_BONES = item("fish_bones", 64);
    public static final RegistryObject<Item> COILS = item("coils", 16);
    public static final RegistryObject<Item> BELLOWS = item("bellows", 1);
    public static final RegistryObject<Item> KEVLAR = item("kevlar", 16);
    public static final RegistryObject<Item> FRAME_HELMET = item("frame_helmet", 1);
    public static final RegistryObject<Item> FRAME_CHESTPLATE = item("frame_chestplate", 1);
    public static final RegistryObject<Item> FRAME_LEGGINGS = item("frame_leggings", 1);
    public static final RegistryObject<Item> FRAME_BOOTS = item("frame_boots", 1);
    public static final RegistryObject<Item> UPD_LEATHER = item("upd_leather", 16);
    public static final RegistryObject<Item> TANNING = item("tanning", 3);
    public static final RegistryObject<Item> CHISEL = item("chisel", 6);
    public static final RegistryObject<Item> SHELVES = item("shelves", 6);
    public static final RegistryObject<Item> BOX_PAPER = item("box_paper", 64);
    public static final RegistryObject<Item> CBS = durable("cbs", 180); // 1.7.10 "CBS"
    // 1.7.10 cement has the bucket as container item
    public static final RegistryObject<Item> CEMENT = REGISTRY.register("cement",
            () -> new Item(new Item.Properties().stacksTo(1).craftRemainder(Items.BUCKET)));
    public static final RegistryObject<Item> CHEMRES = item("chemres", 6);
    public static final RegistryObject<Item> BLOOD_MATERIAL = item("blood_material", 1);
    public static final RegistryObject<Item> STEEL_INGOT = item("steel_ingot", 16);
    public static final RegistryObject<Item> CHEMICALS2 = durable("chemicals2", 24);
    public static final RegistryObject<Item> CHEMICALS1 = durable("chemicals1", 9);
    public static final RegistryObject<Item> CHEMICALS1_A = item("chemicals1_a", 16);
    public static final RegistryObject<Item> CHEMICALS1_B = item("chemicals1_b", 16);
    public static final RegistryObject<Item> CHEMICALS1_C = durable("chemicals1_c", 9);
    public static final RegistryObject<Item> CUSTOM_REPAIR = durable("custom_repair", 100);
    public static final RegistryObject<Item> REPAIR = durable("repair", 100);
    public static final RegistryObject<Item> URAN_MATERIAL = item("uran_material", 1);
    public static final RegistryObject<Item> MANYSCRAP = item("manyscrap", 16);
    // 1.7.10 anonymous Item with only a tooltip: GRAY + misc.dispenser ("Используйте раздатчик для запуска")
    public static final RegistryObject<Item> CUSTOM_ROCKET = REGISTRY.register("_customrocket",
            () -> new Item(new Item.Properties().stacksTo(4)) {
                @Override
                public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
                    tooltip.add(Component.translatable("misc.dispenser").withStyle(ChatFormatting.GRAY));
                }
            });

    // tools tab
    public static final RegistryObject<Item> LOCKPICK = item("lockpick", 1);
    public static final RegistryObject<Item> GPS = durable("gps", 120);
    public static final RegistryObject<Item> DOSIMETER = durable("dosimeter", 180);

    // special tab
    public static final RegistryObject<Item> SCARE_PUMPKIN = item("scare_pumpkin", 1);
    public static final RegistryObject<Item> CARAMEL = item("caramel", 1);
    public static final RegistryObject<Item> SCARE_AMMO = item("_scare", 32);
    public static final RegistryObject<Item> CARAMEL_AMMO = item("_caramel", 32);

    // ammo tab
    public static final RegistryObject<Item> AMMO_9MM = item("_9mm", 32);
    public static final RegistryObject<Item> AMMO_CUSTOM = item("_custom", 32);
    public static final RegistryObject<Item> AMMO_CUSTOM2 = item("_custom2", 32);
    public static final RegistryObject<Item> AMMO_22LR = item("_22lr", 32);
    public static final RegistryObject<Item> AMMO_5_45X39 = item("_5_45x39", 32);
    public static final RegistryObject<Item> AMMO_5_56X45 = item("_5_56x45", 32);
    public static final RegistryObject<Item> AMMO_12 = item("_12", 32);
    public static final RegistryObject<Item> AMMO_ROCKET = item("_rocket", 1);
    public static final RegistryObject<Item> AMMO_FLARE = item("_flare", 1);
    public static final RegistryObject<Item> AMMO_GAUSS = item("_gauss", 32);
    public static final RegistryObject<Item> AMMO_GRENADE40MM = item("_grenade40mm", 1);
    public static final RegistryObject<Item> AMMO_WOG25 = item("_wog25", 1);
    public static final RegistryObject<Item> AMMO_7_62X25 = item("_7_62x25", 32);
    public static final RegistryObject<Item> AMMO_7_62X39 = item("_7_62x39", 32);
    public static final RegistryObject<Item> AMMO_7_62X54R = item("_7_62x54r", 32); // 1.7.10 _7_62x54R
    public static final RegistryObject<Item> AMMO_9X39 = item("_9x39", 32);
    public static final RegistryObject<Item> AMMO_45ACP = item("_45acp", 32);
    public static final RegistryObject<Item> AMMO_5_7X28 = item("_5_7x28", 32);
    public static final RegistryObject<Item> AMMO_308WIN = item("_308win", 32);
    public static final RegistryObject<Item> AMMO_357M = item("_357m", 32);
    public static final RegistryObject<Item> AMMO_50BMG = item("_50bmg", 32);

    // fun tab
    public static final RegistryObject<Item> JAVELIN_AMMO = item("_javelin", 1);
    public static final RegistryObject<Item> IGLA_AMMO = item("_igla", 4);

    // ---- Stage D / batch 14: remaining armour sets of ItemsZp (ItemArmor / ItemArmorCamo) ----

    private static RegistryObject<Item> armor(String name, ZpArmorMaterials material, ArmorItem.Type type,
                                              String texturePrefix, @Nullable CamoType camoType) {
        return REGISTRY.register(name, () -> new ZpArmorItem(material, type, texturePrefix, camoType, new Item.Properties()));
    }

    // armour tab
    public static final RegistryObject<Item> GASMASK = armor("gasmask", ZpArmorMaterials.SPECIAL_COSTUME, ArmorItem.Type.HELMET, "gasmask", null);
    public static final RegistryObject<Item> PNV = armor("pnv", ZpArmorMaterials.STEEL, ArmorItem.Type.HELMET, "pnv", null);
    public static final RegistryObject<Item> DYNAMIKE = armor("dynamike", ZpArmorMaterials.CLOTH, ArmorItem.Type.CHESTPLATE, "dynamike", null);
    public static final RegistryObject<Item> KEVLAR_VEST = armor("kevlar_vest", ZpArmorMaterials.KEVLAR, ArmorItem.Type.CHESTPLATE, "kevlar", null);
    public static final RegistryObject<Item> KEVLAR_HELMET = armor("kevlar_helmet", ZpArmorMaterials.KEVLAR, ArmorItem.Type.HELMET, "kevlar", null);
    public static final RegistryObject<Item> STEEL_HELMET = armor("steel_helmet", ZpArmorMaterials.STEEL, ArmorItem.Type.HELMET, "steel", null);
    public static final RegistryObject<Item> STEEL_CHESTPLATE = armor("steel_chestplate", ZpArmorMaterials.STEEL, ArmorItem.Type.CHESTPLATE, "steel", null);
    public static final RegistryObject<Item> STEEL_LEGGINGS = armor("steel_leggings", ZpArmorMaterials.STEEL, ArmorItem.Type.LEGGINGS, "steel", null);
    public static final RegistryObject<Item> STEEL_BOOTS = armor("steel_boots", ZpArmorMaterials.STEEL, ArmorItem.Type.BOOTS, "steel", null);
    public static final RegistryObject<Item> JUGGERNAUT_HELMET = armor("juggernaut_helmet", ZpArmorMaterials.TITAN, ArmorItem.Type.HELMET, "juggernaut", null);
    public static final RegistryObject<Item> JUGGERNAUT_CHESTPLATE = armor("juggernaut_chestplate", ZpArmorMaterials.TITAN, ArmorItem.Type.CHESTPLATE, "juggernaut", null);
    public static final RegistryObject<Item> JUGGERNAUT_LEGGINGS = armor("juggernaut_leggings", ZpArmorMaterials.TITAN, ArmorItem.Type.LEGGINGS, "juggernaut", null);
    public static final RegistryObject<Item> JUGGERNAUT_BOOTS = armor("juggernaut_boots", ZpArmorMaterials.TITAN, ArmorItem.Type.BOOTS, "juggernaut", null);
    public static final RegistryObject<Item> AQUALUNG_HELMET = armor("aqualung_helmet", ZpArmorMaterials.SPECIAL_COSTUME3, ArmorItem.Type.HELMET, "aqualung", null);
    public static final RegistryObject<Item> AQUALUNG_CHESTPLATE = armor("aqualung_chestplate", ZpArmorMaterials.SPECIAL_COSTUME3, ArmorItem.Type.CHESTPLATE, "aqualung", null);
    public static final RegistryObject<Item> AQUALUNG_LEGGINGS = armor("aqualung_leggings", ZpArmorMaterials.SPECIAL_COSTUME3, ArmorItem.Type.LEGGINGS, "aqualung", null);
    public static final RegistryObject<Item> AQUALUNG_BOOTS = armor("aqualung_boots", ZpArmorMaterials.SPECIAL_COSTUME3, ArmorItem.Type.BOOTS, "aqualung", null);

    // camo tab (ItemArmorCamo carries a CamoType; rotten_* was plain ItemArmor in the camo tab)
    public static final RegistryObject<Item> BALACLAVA = armor("balaclava", ZpArmorMaterials.CLOTH, ArmorItem.Type.HELMET, "balaclava", CamoType.UNIVERSAL);
    public static final RegistryObject<Item> FOREST_HELMET = armor("forest_helmet", ZpArmorMaterials.CLOTH, ArmorItem.Type.HELMET, "forest", CamoType.FOREST);
    public static final RegistryObject<Item> FOREST_CHESTPLATE = armor("forest_chestplate", ZpArmorMaterials.CLOTH, ArmorItem.Type.CHESTPLATE, "forest", CamoType.FOREST);
    public static final RegistryObject<Item> FOREST_LEGGINGS = armor("forest_leggings", ZpArmorMaterials.CLOTH, ArmorItem.Type.LEGGINGS, "forest", CamoType.FOREST);
    public static final RegistryObject<Item> FOREST_BOOTS = armor("forest_boots", ZpArmorMaterials.CLOTH, ArmorItem.Type.BOOTS, "forest", CamoType.FOREST);
    public static final RegistryObject<Item> ROTTEN_CHESTPLATE = armor("rotten_chestplate", ZpArmorMaterials.ROTTEN, ArmorItem.Type.CHESTPLATE, "rotten", null);
    public static final RegistryObject<Item> ROTTEN_LEGGINGS = armor("rotten_leggings", ZpArmorMaterials.ROTTEN, ArmorItem.Type.LEGGINGS, "rotten", null);
    public static final RegistryObject<Item> ROTTEN_BOOTS = armor("rotten_boots", ZpArmorMaterials.ROTTEN, ArmorItem.Type.BOOTS, "rotten", null);
    public static final RegistryObject<Item> WINTER_HELMET = armor("winter_helmet", ZpArmorMaterials.CLOTH, ArmorItem.Type.HELMET, "winter", CamoType.WINTER);
    public static final RegistryObject<Item> WINTER_CHESTPLATE = armor("winter_chestplate", ZpArmorMaterials.CLOTH, ArmorItem.Type.CHESTPLATE, "winter", CamoType.WINTER);
    public static final RegistryObject<Item> WINTER_LEGGINGS = armor("winter_leggings", ZpArmorMaterials.CLOTH, ArmorItem.Type.LEGGINGS, "winter", CamoType.WINTER);
    public static final RegistryObject<Item> WINTER_BOOTS = armor("winter_boots", ZpArmorMaterials.CLOTH, ArmorItem.Type.BOOTS, "winter", CamoType.WINTER);
    public static final RegistryObject<Item> SAND_HELMET = armor("sand_helmet", ZpArmorMaterials.CLOTH, ArmorItem.Type.HELMET, "sand", CamoType.SAND);
    public static final RegistryObject<Item> SAND_CHESTPLATE = armor("sand_chestplate", ZpArmorMaterials.CLOTH, ArmorItem.Type.CHESTPLATE, "sand", CamoType.SAND);
    public static final RegistryObject<Item> SAND_LEGGINGS = armor("sand_leggings", ZpArmorMaterials.CLOTH, ArmorItem.Type.LEGGINGS, "sand", CamoType.SAND);
    public static final RegistryObject<Item> SAND_BOOTS = armor("sand_boots", ZpArmorMaterials.CLOTH, ArmorItem.Type.BOOTS, "sand", CamoType.SAND);

    // ---- Stage D / batch 15: ItemsZp medicine items (MedicineZp subclasses; creative tab: medicine) ----

    private static Item.Properties medProps(int stack) {
        // 1.7.10 MedicineZp extends ItemFood(0, 0.0F, false) -> nutrition 0, saturation 0;
        // always edible (1.7.10 canEat allowed eating regardless of hunger via allowEdit).
        return new Item.Properties().stacksTo(stack)
                .food(new FoodProperties.Builder().nutrition(0).saturationMod(0.0F).alwaysEat().build());
    }

    private static Item.Properties medPropsDurable(int maxDamage) {
        return new Item.Properties().durability(maxDamage)
                .food(new FoodProperties.Builder().nutrition(0).saturationMod(0.0F).alwaysEat().build());
    }

    public static final RegistryObject<Item> ADRENALINE = REGISTRY.register("adrenaline",
            () -> new MedicineSyringe(medProps(4), LegacyPotionEffect.of(29, 1200), LegacyPotionEffect.of(3, 1200)));
    public static final RegistryObject<Item> COKE = REGISTRY.register("coke",
            () -> new MedicineCoke(medProps(4)));
    public static final RegistryObject<Item> ANTIHEADACHE = REGISTRY.register("antiheadache",
            () -> new MedicinePill(medProps(4), LegacyPotionEffect.of(9, -1)));
    public static final RegistryObject<Item> ANTIHUNGER = REGISTRY.register("antihunger",
            () -> new MedicinePill(medProps(4), LegacyPotionEffect.of(17, -1), LegacyPotionEffect.of(31, -1)));
    public static final RegistryObject<Item> ANTIPOISON = REGISTRY.register("antipoison",
            () -> new MedicinePill(medProps(4), LegacyPotionEffect.of(19, -1)));
    public static final RegistryObject<Item> POISON = REGISTRY.register("poison",
            () -> new MedicinePoisonousPill(MedicinePoisonousPill.pillProps()));
    public static final RegistryObject<Item> ANTITOXIN = REGISTRY.register("antitoxin",
            () -> new MedicinePill(medProps(4), LegacyPotionEffect.of(9, -1), LegacyPotionEffect.of(17, -1),
                    LegacyPotionEffect.of(19, -1), LegacyPotionEffect.of(31, -1)));
    public static final RegistryObject<Item> GOOD_VISION = REGISTRY.register("good_vision",
            () -> new MedicinePill(medProps(4), LegacyPotionEffect.of(25, 12000)));
    public static final RegistryObject<Item> HEAL = REGISTRY.register("heal",
            () -> new MedicinePill(medProps(4), LegacyPotionEffect.of(10, 300)));
    public static final RegistryObject<Item> ANTIRADIATION_PILL = REGISTRY.register("antiradiation",
            () -> new MedicinePill(medProps(4), LegacyPotionEffect.of(33, 1800)));
    public static final RegistryObject<Item> METH = REGISTRY.register("meth",
            () -> new MedicinePill(medProps(4), LegacyPotionEffect.of(29, 8400), LegacyPotionEffect.of(9, 12000),
                    LegacyPotionEffect.of(31, 1800)));
    public static final RegistryObject<Item> NIGHT_VISION_PILL = REGISTRY.register("night_vision",
            () -> new MedicinePill(medProps(4), LegacyPotionEffect.of(16, 6000)));
    public static final RegistryObject<Item> STEROID = REGISTRY.register("steroid",
            () -> new MedicinePill(medProps(4), LegacyPotionEffect.of(30, 1200), LegacyPotionEffect.of(1, 6000),
                    new LegacyPotionEffect(5, 6000, 1), new LegacyPotionEffect(11, 6000, 1)));
    public static final RegistryObject<Item> ANTIVIRUS_SYRINGE = REGISTRY.register("antivirus_syringe",
            () -> new MedicineAntivirusSyringe(medProps(4)));
    public static final RegistryObject<Item> BANDAGE = REGISTRY.register("bandage",
            () -> new MedicineBandage(medProps(4)));
    public static final RegistryObject<Item> TIRE_PILL = REGISTRY.register("tire",
            () -> new MedicineTire(medProps(4)));
    public static final RegistryObject<Item> MILITARY_BANDAGE = REGISTRY.register("military_bandage",
            () -> new MedicineBandage(medPropsDurable(5)));
    public static final RegistryObject<Item> BLIND_SYRINGE = REGISTRY.register("blind_syringe",
            () -> new MedicineSyringe(medProps(4), LegacyPotionEffect.of(15, 200), LegacyPotionEffect.of(9, 600)));
    public static final RegistryObject<Item> BLOOD_BAG = REGISTRY.register("blood_bag",
            () -> new MedicineBloodBag(medProps(8)));
    public static final RegistryObject<Item> HEROIN = REGISTRY.register("heroin",
            () -> new MedicineSyringe(medProps(4), LegacyPotionEffect.of(29, 6000), new LegacyPotionEffect(11, 3600, 1),
                    LegacyPotionEffect.of(9, 18000), LegacyPotionEffect.of(31, 1800)));
    public static final RegistryObject<Item> MORPHINE = REGISTRY.register("morphine",
            () -> new MedicineSyringe(medProps(4), LegacyPotionEffect.of(27, -1)));
    public static final RegistryObject<Item> DEATH_SYRINGE = REGISTRY.register("death_syringe",
            () -> new MedicineDeathSyringe(medProps(4)));
    public static final RegistryObject<Item> VIRUS_SYRINGE = REGISTRY.register("virus_syringe",
            () -> new MedicineSyringe(medProps(4), LegacyPotionEffect.of(26, 21600)));
    public static final RegistryObject<Item> AI2_KIT = REGISTRY.register("ai2_kit",
            () -> new MedicineAi2(medProps(4)));
    public static final RegistryObject<Item> AID_KIT = REGISTRY.register("aid_kit",
            () -> new MedicineAid(medProps(4)));
    public static final RegistryObject<Item> ANTIDOTE_SYRINGE = REGISTRY.register("antidote_syringe",
            () -> new MedicineAntidoteSyringe(medProps(4)));

    // ---- Stage D / batch 16: ItemsZp food items (FoodZp subclasses; nutrition/saturation from FoodProperties) ----

    private static Item.Properties foodProps(int stack) {
        return new Item.Properties().stacksTo(stack);
    }

    // food tab
    public static final RegistryObject<Item> NUKA_COLA = REGISTRY.register("nuka_cola",
            () -> new FoodNuka(foodProps(16), 12, 1.0F, false));
    public static final RegistryObject<Item> ANANAS = REGISTRY.register("ananas",
            () -> new FoodCan(foodProps(16), 18, 1.5F, false));
    public static final RegistryObject<Item> BANANA = REGISTRY.register("banana",
            () -> new FoodCommon(foodProps(16), 14, 1.0F, false));
    public static final RegistryObject<Item> JAM = REGISTRY.register("jam",
            () -> new FoodCommon(foodProps(16), 15, 0.5F, false));
    public static final RegistryObject<Item> BURGER = REGISTRY.register("burger",
            () -> new FoodCommon(foodProps(16), 20, 1.0F, false));
    public static final RegistryObject<Item> DONUT = REGISTRY.register("donut",
            () -> new FoodCommon(foodProps(16), 12, 0.5F, false));
    public static final RegistryObject<Item> BEER = REGISTRY.register("beer",
            () -> new FoodBeer(foodProps(16), 22, 1.0F, false));
    public static final RegistryObject<Item> BURN = REGISTRY.register("burn",
            () -> new FoodSoda(foodProps(16), 16, 0.5F, false));
    public static final RegistryObject<Item> COLA = REGISTRY.register("cola",
            () -> new FoodSoda(foodProps(16), 16, 0.5F, false));
    public static final RegistryObject<Item> WATER = REGISTRY.register("water",
            () -> new FoodDrink(foodProps(16), 34, 1.5F, false));
    public static final RegistryObject<Item> BOILED_WATER = REGISTRY.register("boiled_water",
            () -> new FoodDrinkGlass(foodProps(1), 34, 2.0F, false));
    public static final RegistryObject<Item> CACTUS_WATER = REGISTRY.register("cactus_water",
            () -> new FoodDrinkCactus(foodProps(1), 20, 1.0F, false));
    public static final RegistryObject<Item> CACTUS_FOOD = REGISTRY.register("cactus_food",
            () -> new FoodCactusBowl(foodProps(1), 20, 1.0F, false));
    public static final RegistryObject<Item> PEPSI = REGISTRY.register("pepsi",
            () -> new FoodSoda(foodProps(16), 16, 0.5F, false));
    // 1.7.10 unlocalized name is "fish" (FoodFish("fish", 18, 1.5F, true, true))
    public static final RegistryObject<Item> FISH_CANNED = REGISTRY.register("fish",
            () -> new FoodFish(foodProps(16), 18, 1.5F, true));
    public static final RegistryObject<Item> ORANGE = REGISTRY.register("orange",
            () -> new FoodCommon(foodProps(16), 14, 1.0F, true));
    public static final RegistryObject<Item> PEA = REGISTRY.register("pea",
            () -> new FoodCan(foodProps(16), 20, 1.5F, false));
    public static final RegistryObject<Item> ROTTEN_APPLE = REGISTRY.register("rotten_apple",
            () -> new FoodRottenApple(foodProps(16), 8, 1.0F, false));
    public static final RegistryObject<Item> BOILED_EGG = REGISTRY.register("boiled_egg",
            () -> new FoodEgg(foodProps(16), 6, 0.05F, false));
    public static final RegistryObject<Item> HOTDOG = REGISTRY.register("hotdog",
            () -> new FoodCommon(foodProps(16), 20, 1.5F, false));
    public static final RegistryObject<Item> SOUP = REGISTRY.register("soup",
            () -> new FoodCan(foodProps(16), 26, 3.0F, true));
    public static final RegistryObject<Item> STEWED_MEAT = REGISTRY.register("stewed_meat",
            () -> new FoodCan(foodProps(16), 30, 1.5F, true));
    public static final RegistryObject<Item> MUTTON_ZP = REGISTRY.register("mutton",
            () -> new FoodCan(foodProps(16), 8, 0.0F, true));
    public static final RegistryObject<Item> COOKED_MUTTON = REGISTRY.register("cooked_mutton",
            () -> new FoodCan(foodProps(16), 30, 1.5F, true));
    public static final RegistryObject<Item> VODKA = REGISTRY.register("vodka",
            () -> new FoodVodka(foodProps(16), 15, 1.5F, false));

    // items tab
    public static final RegistryObject<Item> ROT_MASS = REGISTRY.register("rot_mass",
            () -> new FoodRotMass(foodProps(16), 1, 0.0F, false));

    // medicine tab
    public static final RegistryObject<Item> MEM_ELIXIR = REGISTRY.register("mem_elixir",
            () -> new FoodMemElixir(foodProps(1), 10, 0.5F, false));
    public static final RegistryObject<Item> STIMULATOR = REGISTRY.register("stimulator",
            () -> new FoodDrinkStimulator(foodProps(1), 20, 0.5F, false));

    // Stage D / batch 17: legacy cash_coin metadata 0, 1, 2 maps to individual IDs.
    public static final RegistryObject<Item> CASH_COIN_005 = item("cash_coin_005", 10);
    public static final RegistryObject<Item> CASH_COIN_025 = item("cash_coin_025", 10);
    public static final RegistryObject<Item> CASH_COIN_050 = item("cash_coin_050", 10);
    public static final RegistryObject<Item> BRASS_MATERIAL = REGISTRY.register("brass_material",
            () -> new MaterialBundleItem(new Item.Properties().stacksTo(16), COPPER_INGOT, 1));
    public static final RegistryObject<Item> STEEL_MATERIAL = REGISTRY.register("steel_material",
            () -> new MaterialBundleItem(new Item.Properties().stacksTo(16), () -> Items.COAL, 3));

    // First-person render: client/ZpToolRenderers (port of BinocularsItemRender).
    public static final RegistryObject<Item> BINOCULARS = item("binoculars", 1);
    public static final RegistryObject<Item> ELECTRICIAN_KIT = REGISTRY.register("electrician_kit",
            () -> new CraftingToolItem(new Item.Properties().durability(5), true));
    public static final RegistryObject<Item> AMMO_PRESS = REGISTRY.register("ammo_press",
            () -> new CraftingToolItem(new Item.Properties().durability(16), false));
    public static final RegistryObject<Item> MATCHES = REGISTRY.register("matches",
            () -> new MatchesItem(new Item.Properties().durability(24)));
    public static final RegistryObject<Item> OXYGEN = REGISTRY.register("oxygen",
            () -> new SwordItem(ZpTiers.OXYGEN, 3, -2.4F, new Item.Properties()));
    public static final RegistryObject<Item> IRON_CLUB = REGISTRY.register("iron_club",
            () -> new SwordItem(ZpTiers.IRON_CLUB, 3, -2.4F, new Item.Properties()) {
                @Override
                public boolean isValidRepairItem(ItemStack stack, ItemStack repair) {
                    return repair.is(Items.IRON_INGOT) || super.isValidRepairItem(stack, repair);
                }
            });

    // Legacy fish_zp metadata 0..4; only metadata 0..2 has a cooked variant.
    public static final RegistryObject<Item> CARP = waterFish("carp", false);
    public static final RegistryObject<Item> CATFISH = waterFish("catfish", false);
    public static final RegistryObject<Item> TUNA = waterFish("tuna", false);
    public static final RegistryObject<Item> JELLYFISH = REGISTRY.register("jellyfish", () -> new FoodWaterFish(foodProps(16)));
    public static final RegistryObject<Item> LEECH = REGISTRY.register("leech", () -> new FoodWaterFish(foodProps(16)));
    public static final RegistryObject<Item> CARP_FRIED = waterFish("carp_fried", true);
    public static final RegistryObject<Item> CATFISH_FRIED = waterFish("catfish_fried", true);
    public static final RegistryObject<Item> TUNA_FRIED = waterFish("tuna_fried", true);

    private static RegistryObject<Item> waterFish(String name, boolean cooked) {
        return REGISTRY.register(name, () -> new FoodCommon(foodProps(16), cooked ? 24 : 12,
                cooked ? 1.0F : 0.25F, false));
    }

    public static final RegistryObject<Item> TITAN_INGOT = item("titan_ingot", 16);
    public static final RegistryObject<Item> BONE_KNIFE = sword("bone_knife", ZpTiers.BONE);
    public static final RegistryObject<Item> BAT = sword("bat", ZpTiers.BAT);
    public static final RegistryObject<Item> LUCILLE = sword("lucille", ZpTiers.LUCILLE);
    public static final RegistryObject<Item> CLEAVER = sword("cleaver", ZpTiers.CLEAVER);
    public static final RegistryObject<Item> GOLF_CLUB = sword("golf_club", ZpTiers.GOLF_CLUB);
    public static final RegistryObject<Item> HAMMER = sword("hammer", ZpTiers.HAMMER);
    public static final RegistryObject<Item> KATANA = sword("katana", ZpTiers.KATANA);
    public static final RegistryObject<Item> STEEL_SWORD = sword("steel_sword", ZpTiers.STEEL);
    public static final RegistryObject<Item> TITAN_SWORD = sword("titan_sword", ZpTiers.TITAN);
    public static final RegistryObject<Item> COPPER_SWORD = sword("copper_sword", ZpTiers.COPPER);
    public static final RegistryObject<Item> MACHETE = sword("machete", ZpTiers.MACHETE);
    public static final RegistryObject<Item> PIPE = sword("pipe", ZpTiers.PIPE);
    public static final RegistryObject<Item> POLICE_CLUB = sword("police_club", ZpTiers.POLICE_CLUB);
    public static final RegistryObject<Item> SCREWDRIVER = sword("screwdriver", ZpTiers.SCREWDRIVER);

    private static RegistryObject<Item> sword(String name, ZpTiers tier) {
        return REGISTRY.register(name, () -> new SwordItem(tier, 3, -2.4F, new Item.Properties()));
    }

    public static final RegistryObject<Item> STEEL_HOE = hoe("steel_hoe", ZpTiers.STEEL);
    public static final RegistryObject<Item> STEEL_AXE = axe("steel_axe", ZpTiers.STEEL);
    public static final RegistryObject<Item> STEEL_PICKAXE = pickaxe("steel_pickaxe", ZpTiers.STEEL);
    public static final RegistryObject<Item> STEEL_SHOVEL = shovel("steel_shovel", ZpTiers.STEEL);
    public static final RegistryObject<Item> TITAN_HOE = hoe("titan_hoe", ZpTiers.TITAN);
    public static final RegistryObject<Item> TITAN_AXE = axe("titan_axe", ZpTiers.TITAN);
    public static final RegistryObject<Item> TITAN_PICKAXE = pickaxe("titan_pickaxe", ZpTiers.TITAN);
    public static final RegistryObject<Item> TITAN_SHOVEL = shovel("titan_shovel", ZpTiers.TITAN);
    public static final RegistryObject<Item> COPPER_HOE = hoe("copper_hoe", ZpTiers.COPPER);
    public static final RegistryObject<Item> COPPER_AXE = axe("copper_axe", ZpTiers.COPPER);
    public static final RegistryObject<Item> COPPER_PICKAXE = pickaxe("copper_pickaxe", ZpTiers.COPPER);
    public static final RegistryObject<Item> COPPER_SHOVEL = shovel("copper_shovel", ZpTiers.COPPER);
    public static final RegistryObject<Item> HATCHET = axe("hatchet", ZpTiers.HATCHET);
    public static final RegistryObject<Item> SLEDGEHAMMER = pickaxe("sledgehammer", ZpTiers.SLEDGEHAMMER);
    public static final RegistryObject<Item> STEEL_SPEAR = spear("steel_spear", ZpTiers.STEEL);
    public static final RegistryObject<Item> COPPER_SPEAR = spear("copper_spear", ZpTiers.COPPER);

    private static RegistryObject<Item> hoe(String name, ZpTiers tier) {
        return REGISTRY.register(name, () -> new HoeItem(tier, -(int) tier.getAttackDamageBonus(), -2.0F, new Item.Properties()));
    }

    private static RegistryObject<Item> axe(String name, ZpTiers tier) {
        return REGISTRY.register(name, () -> new AxeItem(tier, 2.0F, -3.0F, new Item.Properties()));
    }

    private static RegistryObject<Item> pickaxe(String name, ZpTiers tier) {
        return REGISTRY.register(name, () -> new PickaxeItem(tier, 1, -2.8F, new Item.Properties()));
    }

    private static RegistryObject<Item> shovel(String name, ZpTiers tier) {
        return REGISTRY.register(name, () -> new ShovelItem(tier, 0.0F, -3.0F, new Item.Properties()));
    }

    // Legacy ItemSpear used half durability. First-person render: client/ZpToolRenderers (SpearRender).
    private static RegistryObject<Item> spear(String name, ZpTiers tier) {
        return REGISTRY.register(name, () -> new SwordItem(tier, 3, -2.4F,
                new Item.Properties().durability(tier.getUses() / 2)));
    }

    public static final RegistryObject<Item> RIPPER = REGISTRY.register("ripper", () -> new SpecialMeleeItems.Ripper(new Item.Properties()));
    public static final RegistryObject<Item> INFERNO = REGISTRY.register("inferno", () -> new SpecialMeleeItems.Inferno(new Item.Properties()));
    public static final RegistryObject<Item> MJOLNIR = REGISTRY.register("mjolnir", () -> new SpecialMeleeItems.Mjolnir(new Item.Properties()));
    public static final RegistryObject<Item> SCARE_SWORD = festiveSword("scare_sword", "misc.scare", ChatFormatting.RED);
    public static final RegistryObject<Item> CARAMEL_SWORD = festiveSword("caramel_sword", "misc.newyear", ChatFormatting.AQUA);

    private static RegistryObject<Item> festiveSword(String name, String key, ChatFormatting color) {
        return REGISTRY.register(name, () -> new SwordItem(ZpTiers.FESTIVE, 3, -2.4F, new Item.Properties()) {
            @Override
            public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
                tooltip.add(Component.translatable(key).withStyle(color));
            }
        });
    }

    public static final RegistryObject<Item> BOOK_HUNTER = skillBook("book_hunter", Skill.HUNTER);
    public static final RegistryObject<Item> BOOK_FISHER = skillBook("book_fisher", Skill.FISHER);
    public static final RegistryObject<Item> BOOK_MINER = skillBook("book_miner", Skill.MINER);
    public static final RegistryObject<Item> BOOK_SURVIVOR = skillBook("book_survivor", Skill.SURVIVOR);
    public static final RegistryObject<Item> BOOK_FARMER = skillBook("book_farmer", Skill.FARMER);
    public static final RegistryObject<Item> BOOK_GUNSMITH = skillBook("book_gunsmith", Skill.GUNSMITH);

    private static RegistryObject<Item> skillBook(String id, Skill skill) {
        return REGISTRY.register(id, () -> new SkillBookItem(new Item.Properties(), skill));
    }

    // ---- 1.7.10 ItemsZp throwables (items tab): acid, trap_grenade, frag/smoke/gas grenades,
    // ---- holywater, tnt (stack 4), plate (16), plate_meat (16), rock ; all thrown at speed 1.6 ---- 
    public static final RegistryObject<Item> ACID = REGISTRY.register("acid", () -> new ru.bouh.zombieplague2.items.ItemThrowable(
            new Item.Properties().stacksTo(1), ru.bouh.zombieplague2.entity.projectile.EntityAcid::create, 1.6F, 1.0F));
    public static final RegistryObject<Item> TRAP_GRENADE = REGISTRY.register("trap_grenade", () -> new ru.bouh.zombieplague2.items.ItemThrowable(
            new Item.Properties().stacksTo(1), ru.bouh.zombieplague2.entity.projectile.EntityTrapGrenade::create, 1.6F, 1.0F));
    public static final RegistryObject<Item> FRAG_GRENADE = REGISTRY.register("frag_grenade", () -> new ru.bouh.zombieplague2.items.ItemGrenade(
            new Item.Properties().stacksTo(1), ru.bouh.zombieplague2.entity.projectile.EntityGrenade::create, 1.6F, 1.0F));
    public static final RegistryObject<Item> SMOKE_GRENADE = REGISTRY.register("smoke_grenade", () -> new ru.bouh.zombieplague2.items.ItemGrenade(
            new Item.Properties().stacksTo(1), ru.bouh.zombieplague2.entity.projectile.EntityGrenadeSmoke::create, 1.6F, 1.0F));
    public static final RegistryObject<Item> GAS_GRENADE = REGISTRY.register("gas_grenade", () -> new ru.bouh.zombieplague2.items.ItemGrenade(
            new Item.Properties().stacksTo(1), ru.bouh.zombieplague2.entity.projectile.EntityGrenadeGas::create, 1.6F, 1.0F));
    public static final RegistryObject<Item> HOLYWATER = REGISTRY.register("holywater", () -> new ru.bouh.zombieplague2.items.ItemThrowable(
            new Item.Properties().stacksTo(1), ru.bouh.zombieplague2.entity.projectile.EntityHolywater::create, 1.6F, 1.0F));
    public static final RegistryObject<Item> TNT = REGISTRY.register("tnt", () -> new ru.bouh.zombieplague2.items.ItemGrenade(
            new Item.Properties().stacksTo(4), ru.bouh.zombieplague2.entity.projectile.EntityTnt::create, 1.6F, 3.0F));
    public static final RegistryObject<Item> PLATE = REGISTRY.register("plate", () -> new ru.bouh.zombieplague2.items.ItemThrowable(
            new Item.Properties().stacksTo(16), ru.bouh.zombieplague2.entity.projectile.EntityPlate::create, 1.6F, 1.0F));
    public static final RegistryObject<Item> PLATE_MEAT = REGISTRY.register("plate_meat", () -> new ru.bouh.zombieplague2.items.ItemThrowable(
            new Item.Properties().stacksTo(16), ru.bouh.zombieplague2.entity.projectile.EntityPlateBait::create, 1.6F, 1.0F));
    public static final RegistryObject<Item> ROCK = REGISTRY.register("rock", () -> new ru.bouh.zombieplague2.items.ItemThrowable(
            new Item.Properties().stacksTo(1), ru.bouh.zombieplague2.entity.projectile.EntityRock::create, 1.6F, 1.0F));

    private ZpItems() {
    }
}
