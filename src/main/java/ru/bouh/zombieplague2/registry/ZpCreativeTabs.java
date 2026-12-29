package ru.bouh.zombieplague2.registry;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;
import ru.bouh.zombieplague2.ZombiePlague2Mod;
import ru.bouh.zombieplague2.items.gun.ZpGuns;
import ru.bouh.zombieplague2.items.gun.modules.ZpModules;

/**
 * Creative tabs of the original mod (TabsZP). Translation keys are the same as in 1.7.10
 * (item.category.*). Tabs are added as content batches are ported.
 */
public final class ZpCreativeTabs {
    public static final DeferredRegister<CreativeModeTab> REGISTRY =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, ZombiePlague2Mod.MODID);

    public static final RegistryObject<CreativeModeTab> BLOCKS = REGISTRY.register("blocks", () -> CreativeModeTab.builder()
            .title(Component.translatable("item.category.blocks"))
            .icon(() -> new ItemStack(ZpBlocks.CONCRETE.get()))
            .displayItems((params, out) -> {
                out.accept(ZpItems.TITAN_ITEM.get());
                out.accept(ZpItems.LAB_ITEM.get());
                out.accept(ZpItems.ARMOR_ITEM.get());
                out.accept(ZpItems.ARMOR2_ITEM.get());
                out.accept(ZpItems.ARMORED_GLASS_ITEM.get());
                out.accept(ZpItems.URANIUM_ITEM.get());
                out.accept(ZpItems.COPPER_ORE_ITEM.get());
                out.accept(ZpItems.TITAN_ORE_ITEM.get());
                out.accept(ZpItems.COPPER_BLOCK_ITEM.get());
                out.accept(ZpItems.CONCRETE_ITEM.get());
                out.accept(ZpItems.CONCRETE2_ITEM.get());
                out.accept(ZpItems.CONCRETE3_ITEM.get());
                out.accept(ZpItems.CONCRETE_GREEN_ITEM.get());
                out.accept(ZpItems.CONCRETE_F_ITEM.get());
                out.accept(ZpItems.CONCRETE_F2_ITEM.get());
                out.accept(ZpItems.FORTIFIED_COBBLE_ITEM.get());
                out.accept(ZpItems.ROAD_ITEM.get());
                out.accept(ZpItems.ROAD2_ITEM.get());
                out.accept(ZpItems.SANDBAG_ITEM.get());
                out.accept(ZpItems.DEBRISAND_ITEM.get());
                out.accept(ZpItems.FROZEN_DIRT_ITEM.get());
                out.accept(ZpItems.CONCRETE_STAIRS_ITEM.get());
                out.accept(ZpItems.ROAD_SLAB_ITEM.get());
                out.accept(ZpItems.ROAD2_SLAB_ITEM.get());
                out.accept(ZpItems.TEMP_STONE_ITEM.get());
                out.accept(ZpItems.FIRE_STONE_ITEM.get());
                out.accept(ZpItems.EMPTY_BOOKSHELF_ITEM.get());
                out.accept(ZpItems.EMPTY_BOOKSHELF2_ITEM.get());
                out.accept(ZpItems.EMPTY_BOOKSHELF3_ITEM.get());
                out.accept(ZpItems.SCRAP_ITEM.get());
                out.accept(ZpItems.WOODEN_STAKES_ITEM.get());
                out.accept(ZpItems.WOODEN_STAKES_STAGE2_ITEM.get());
                out.accept(ZpItems.WIRE_ITEM.get());
                out.accept(ZpItems.WIRE_STAGE2_ITEM.get());
                out.accept(ZpItems.WIRE_REINFORCED_ITEM.get());
                out.accept(ZpItems.WIRE3_ITEM.get());
                out.accept(ZpItems.MINE_ITEM.get());
            }).build());

    public static final RegistryObject<CreativeModeTab> MELEE = REGISTRY.register("melee", () -> CreativeModeTab.builder()
            .title(Component.translatable("item.category.melee"))
            .withTabsBefore(ResourceLocation.fromNamespaceAndPath(ZombiePlague2Mod.MODID, "blocks"))
            .icon(() -> new ItemStack(ZpItems.CROWBAR.get()))
            .displayItems((params, out) -> {
                out.accept(ZpItems.ARMATURE.get());
                out.accept(ZpItems.CROWBAR.get());
                out.accept(ZpItems.IRON_CLUB.get());
                out.accept(ZpItems.BONE_KNIFE.get());
                out.accept(ZpItems.BAT.get());
                out.accept(ZpItems.LUCILLE.get());
                out.accept(ZpItems.CLEAVER.get());
                out.accept(ZpItems.GOLF_CLUB.get());
                out.accept(ZpItems.HAMMER.get());
                out.accept(ZpItems.KATANA.get());
                out.accept(ZpItems.STEEL_SWORD.get());
                out.accept(ZpItems.TITAN_SWORD.get());
                out.accept(ZpItems.COPPER_SWORD.get());
                out.accept(ZpItems.MACHETE.get());
                out.accept(ZpItems.PIPE.get());
                out.accept(ZpItems.POLICE_CLUB.get());
                out.accept(ZpItems.SCREWDRIVER.get());
                out.accept(ZpItems.HATCHET.get());
                out.accept(ZpItems.SLEDGEHAMMER.get());
                out.accept(ZpItems.RIPPER.get());
                out.accept(ZpItems.INFERNO.get());
                out.accept(ZpItems.MJOLNIR.get());
                out.accept(ZpItems.STEEL_SPEAR.get());
                out.accept(ZpItems.COPPER_SPEAR.get());
            }).build());

    public static final RegistryObject<CreativeModeTab> TOOLS = REGISTRY.register("tools", () -> CreativeModeTab.builder()
            .title(Component.translatable("item.category.tools"))
            .withTabsBefore(ResourceLocation.fromNamespaceAndPath(ZombiePlague2Mod.MODID, "melee"))
            .icon(() -> new ItemStack(ZpItems.WRENCH.get()))
            .displayItems((params, out) -> {
                out.accept(ZpItems.WRENCH.get());
                out.accept(ZpItems.M_SCISSORS.get());
                out.accept(ZpItems.LOCKPICK.get());
                out.accept(ZpItems.TRANSMITTER.get());
                out.accept(ZpItems.GPS.get());
                out.accept(ZpItems.DOSIMETER.get());
                out.accept(ZpItems.BINOCULARS.get());
                out.accept(ZpItems.STEEL_HOE.get());
                out.accept(ZpItems.STEEL_AXE.get());
                out.accept(ZpItems.STEEL_PICKAXE.get());
                out.accept(ZpItems.STEEL_SHOVEL.get());
                out.accept(ZpItems.TITAN_HOE.get());
                out.accept(ZpItems.TITAN_AXE.get());
                out.accept(ZpItems.TITAN_PICKAXE.get());
                out.accept(ZpItems.TITAN_SHOVEL.get());
                out.accept(ZpItems.COPPER_HOE.get());
                out.accept(ZpItems.COPPER_AXE.get());
                out.accept(ZpItems.COPPER_PICKAXE.get());
                out.accept(ZpItems.COPPER_SHOVEL.get());
            }).build());

    public static final RegistryObject<CreativeModeTab> ADMIN_BLOCKS = REGISTRY.register("admin_blocks", () -> CreativeModeTab.builder()
            .title(Component.translatable("item.category.admin_blocks"))
            .withTabsBefore(ResourceLocation.fromNamespaceAndPath(ZombiePlague2Mod.MODID, "tools"))
            .icon(() -> new ItemStack(ZpItems.PORTAL_ZP_ITEM.get()))
            .displayItems((params, out) -> {
                out.accept(ZpItems.PORTAL_ZP_ITEM.get());
                out.accept(ZpItems.RADIATION1_ITEM.get());
                out.accept(ZpItems.RADIATION2_ITEM.get());
                out.accept(ZpItems.GAS_ITEM.get());
                out.accept(ZpItems.ACID_CLOUD_ITEM.get());
                out.accept(ZpItems.VIRUS_ITEM.get());
                out.accept(ZpItems.HUNGER_ITEM.get());
                out.accept(ZpItems.BARRIER_ITEM.get());
                out.accept(ZpItems.LIVING_BARRIER_ITEM.get());
                out.accept(ZpItems.MOVEMENT_BARRIER_ITEM.get());
            }).build());

    public static final RegistryObject<CreativeModeTab> DECORATIONS = REGISTRY.register("decorations", () -> CreativeModeTab.builder()
            .title(Component.translatable("item.category.decorations"))
            .withTabsBefore(ResourceLocation.fromNamespaceAndPath(ZombiePlague2Mod.MODID, "admin_blocks"))
            .icon(() -> new ItemStack(ZpBlocks.BLOCK_LAMP.get()))
            .displayItems((params, out) -> {
                out.accept(ZpItems.CONE_ITEM.get());
                out.accept(ZpItems.WORKBENCH_DESTROYED_ITEM.get());
                out.accept(ZpItems.FURNACE_DESTROYED_ITEM.get());
                out.accept(ZpItems.BLOCK_LAMP_ITEM.get());
                out.accept(ZpItems.BLOCK_LAMP_OFF_ITEM.get());
                out.accept(ZpItems.TORCH2_ITEM.get());
                out.accept(ZpItems.TORCH3_ITEM.get());
                out.accept(ZpItems.TORCH4_ITEM.get());
                out.accept(ZpItems.TORCH5_ITEM.get());
                out.accept(ZpItems.LAMP_ITEM.get());
                out.accept(ZpItems.LAMP_OFF_ITEM.get());
                out.accept(ZpItems.SAND_LAYER_ITEM.get());
                out.accept(ZpItems.GRAVEL_LAYER_ITEM.get());
            }).build());

    public static final RegistryObject<CreativeModeTab> ITEMS = REGISTRY.register("items", () -> CreativeModeTab.builder()
            .title(Component.translatable("item.category.items"))
            .withTabsBefore(ResourceLocation.fromNamespaceAndPath(ZombiePlague2Mod.MODID, "decorations"))
            .icon(() -> new ItemStack(ZpItems.SCRAP_MATERIAL.get()))
            .displayItems((params, out) -> {
                out.accept(ZpItems.RAW_COPPER.get());
                out.accept(ZpItems.RAW_TITAN.get());
                out.accept(ZpItems.ARMOR_MATERIAL.get());
                out.accept(ZpItems.SCRAP_MATERIAL.get());
                out.accept(ZpItems.TABLE.get());
                out.accept(ZpItems.ACID_BUCKET.get());
                out.accept(ZpItems.TOXICWATER_BUCKET.get());
                out.accept(ZpItems.CUSTOM_GUNPOWDER.get());
                out.accept(ZpItems.RAW_IRON.get());
                out.accept(ZpItems.RAW_GOLD.get());
                out.accept(ZpItems.LUBRICANT.get());
                out.accept(ZpItems.ELECTRONIC.get());
                out.accept(ZpItems.SOLID_FUEL.get());
                out.accept(ZpItems.BATTERY.get());
                out.accept(ZpItems.COPPER_INGOT.get());
                out.accept(ZpItems.BRASS_NUGGET.get());
                out.accept(ZpItems.FISH_BONES.get());
                out.accept(ZpItems.COILS.get());
                out.accept(ZpItems.BELLOWS.get());
                out.accept(ZpItems.KEVLAR.get());
                out.accept(ZpItems.FRAME_HELMET.get());
                out.accept(ZpItems.FRAME_CHESTPLATE.get());
                out.accept(ZpItems.FRAME_LEGGINGS.get());
                out.accept(ZpItems.FRAME_BOOTS.get());
                out.accept(ZpItems.UPD_LEATHER.get());
                out.accept(ZpItems.TANNING.get());
                out.accept(ZpItems.CHISEL.get());
                out.accept(ZpItems.SHELVES.get());
                out.accept(ZpItems.BOX_PAPER.get());
                out.accept(ZpItems.CBS.get());
                out.accept(ZpItems.CEMENT.get());
                out.accept(ZpItems.CHEMRES.get());
                out.accept(ZpItems.BLOOD_MATERIAL.get());
                out.accept(ZpItems.STEEL_INGOT.get());
                out.accept(ZpItems.TITAN_INGOT.get());
                out.accept(ZpItems.CHEMICALS2.get());
                out.accept(ZpItems.CHEMICALS1.get());
                out.accept(ZpItems.CHEMICALS1_A.get());
                out.accept(ZpItems.CHEMICALS1_B.get());
                out.accept(ZpItems.CHEMICALS1_C.get());
                out.accept(ZpItems.CUSTOM_REPAIR.get());
                out.accept(ZpItems.REPAIR.get());
                out.accept(ZpItems.URAN_MATERIAL.get());
                out.accept(ZpItems.MANYSCRAP.get());
                out.accept(ZpItems.CUSTOM_ROCKET.get());
                out.accept(ZpItems.ROT_MASS.get());
                out.accept(ZpItems.CASH_COIN_005.get());
                out.accept(ZpItems.CASH_COIN_025.get());
                out.accept(ZpItems.CASH_COIN_050.get());
                out.accept(ZpItems.BRASS_MATERIAL.get());
                out.accept(ZpItems.STEEL_MATERIAL.get());
                out.accept(ZpItems.ELECTRICIAN_KIT.get());
                out.accept(ZpItems.AMMO_PRESS.get());
                out.accept(ZpItems.MATCHES.get());
                out.accept(ZpItems.OXYGEN.get());
                out.accept(ZpItems.ACID.get());
                out.accept(ZpItems.TRAP_GRENADE.get());
                out.accept(ZpItems.FRAG_GRENADE.get());
                out.accept(ZpItems.SMOKE_GRENADE.get());
                out.accept(ZpItems.GAS_GRENADE.get());
                out.accept(ZpItems.HOLYWATER.get());
                out.accept(ZpItems.TNT.get());
                out.accept(ZpItems.PLATE.get());
                out.accept(ZpItems.PLATE_MEAT.get());
                out.accept(ZpItems.ROCK.get());
            }).build());

    // Stage A: TabsZP.armor (item.category.armor); 1.7.10 order follows ItemsZp registration
    public static final RegistryObject<CreativeModeTab> ARMOR = REGISTRY.register("armor", () -> CreativeModeTab.builder()
            .title(Component.translatable("item.category.armor"))
            .withTabsBefore(ResourceLocation.fromNamespaceAndPath(ZombiePlague2Mod.MODID, "items"))
            .icon(() -> new ItemStack(ZpItems.RAD_CHESTPLATE.get()))
            .displayItems((params, out) -> {
                out.accept(ZpItems.RAD_HELMET.get());
                out.accept(ZpItems.RAD_CHESTPLATE.get());
                out.accept(ZpItems.RAD_LEGGINGS.get());
                out.accept(ZpItems.RAD_BOOTS.get());
                out.accept(ZpItems.INDCOSTUME_HELMET.get());
                out.accept(ZpItems.INDCOSTUME_CHESTPLATE.get());
                out.accept(ZpItems.INDCOSTUME_LEGGINGS.get());
                out.accept(ZpItems.INDCOSTUME_BOOTS.get());
                out.accept(ZpItems.GASMASK.get());
                out.accept(ZpItems.PNV.get());
                out.accept(ZpItems.DYNAMIKE.get());
                out.accept(ZpItems.KEVLAR_VEST.get());
                out.accept(ZpItems.KEVLAR_HELMET.get());
                out.accept(ZpItems.STEEL_HELMET.get());
                out.accept(ZpItems.STEEL_CHESTPLATE.get());
                out.accept(ZpItems.STEEL_LEGGINGS.get());
                out.accept(ZpItems.STEEL_BOOTS.get());
                out.accept(ZpItems.JUGGERNAUT_HELMET.get());
                out.accept(ZpItems.JUGGERNAUT_CHESTPLATE.get());
                out.accept(ZpItems.JUGGERNAUT_LEGGINGS.get());
                out.accept(ZpItems.JUGGERNAUT_BOOTS.get());
                out.accept(ZpItems.AQUALUNG_HELMET.get());
                out.accept(ZpItems.AQUALUNG_CHESTPLATE.get());
                out.accept(ZpItems.AQUALUNG_LEGGINGS.get());
                out.accept(ZpItems.AQUALUNG_BOOTS.get());
            }).build());

    // Stage D batch 14: TabsZP.camo (item.category.camo)
    public static final RegistryObject<CreativeModeTab> CAMO = REGISTRY.register("camo", () -> CreativeModeTab.builder()
            .title(Component.translatable("item.category.camo"))
            .withTabsBefore(ResourceLocation.fromNamespaceAndPath(ZombiePlague2Mod.MODID, "armor"))
            .icon(() -> new ItemStack(ZpItems.BALACLAVA.get()))
            .displayItems((params, out) -> {
                out.accept(ZpItems.BALACLAVA.get());
                out.accept(ZpItems.FOREST_HELMET.get());
                out.accept(ZpItems.FOREST_CHESTPLATE.get());
                out.accept(ZpItems.FOREST_LEGGINGS.get());
                out.accept(ZpItems.FOREST_BOOTS.get());
                out.accept(ZpItems.ROTTEN_CHESTPLATE.get());
                out.accept(ZpItems.ROTTEN_LEGGINGS.get());
                out.accept(ZpItems.ROTTEN_BOOTS.get());
                out.accept(ZpItems.WINTER_HELMET.get());
                out.accept(ZpItems.WINTER_CHESTPLATE.get());
                out.accept(ZpItems.WINTER_LEGGINGS.get());
                out.accept(ZpItems.WINTER_BOOTS.get());
                out.accept(ZpItems.SAND_HELMET.get());
                out.accept(ZpItems.SAND_CHESTPLATE.get());
                out.accept(ZpItems.SAND_LEGGINGS.get());
                out.accept(ZpItems.SAND_BOOTS.get());
            }).build());

    // Stage B: TabsZP.fun (item.category.fun); 1.7.10 order follows BlocksZp.register then ItemsZp.registerItem
    public static final RegistryObject<CreativeModeTab> FUN = REGISTRY.register("fun", () -> CreativeModeTab.builder()
            .title(Component.translatable("item.category.fun"))
            .withTabsBefore(ResourceLocation.fromNamespaceAndPath(ZombiePlague2Mod.MODID, "camo"))
            .icon(() -> new ItemStack(ZpItems.C300_BLOCK_ITEM.get()))
            .displayItems((params, out) -> {
                out.accept(ZpItems.PANCIR_BLOCK_ITEM.get());
                out.accept(ZpItems.C300_BLOCK_ITEM.get());
                out.accept(ZpItems.KALIBR_BLOCK_ITEM.get());
                out.accept(ZpItems.PANCIR_ROCKET.get());
                out.accept(ZpItems.C300_ROCKET.get());
                out.accept(ZpItems.KALIBR_ROCKET.get());
                out.accept(ZpItems.SOLNCEPEK_ROCKET.get());
                out.accept(ZpItems.KATYUSHA_ROCKET.get());
                out.accept(ZpItems.GRAD_ROCKET.get());
                out.accept(ZpItems.GERAN2.get());
                out.accept(ZpItems.ISKANDER_ROCKET.get());
                out.accept(ZpItems.R27_ROCKET.get());
                out.accept(ZpItems.OVOD_ROCKET.get());
                out.accept(ZpItems.X101_ROCKET.get());
                out.accept(ZpItems.URAGAN_ROCKET.get());
                out.accept(ZpItems.BASTION_ROCKET.get());
                out.accept(ZpItems.KINZHAL_ROCKET.get());
                out.accept(ZpItems.CUSTOM_ROCKET.get());
                out.accept(ZpItems.TRANSMITTER_TACTIC.get());
                out.accept(ZpItems.JAVELIN_AMMO.get());
                out.accept(ZpItems.IGLA_AMMO.get());
                out.accept(ZpGuns.JAVELIN.get());
                out.accept(ZpGuns.IGLA.get());
                out.accept(ZpGuns.SODAGUN.get());
            }).build());

    // Stage D batch 13: TabsZP.ammo (item.category.ammo)
    public static final RegistryObject<CreativeModeTab> AMMO = REGISTRY.register("ammo", () -> CreativeModeTab.builder()
            .title(Component.translatable("item.category.ammo"))
            .withTabsBefore(ResourceLocation.fromNamespaceAndPath(ZombiePlague2Mod.MODID, "fun"))
            .icon(() -> new ItemStack(ZpItems.AMMO_9MM.get()))
            .displayItems((params, out) -> {
                out.accept(ZpItems.AMMO_9MM.get());
                out.accept(ZpItems.AMMO_CUSTOM.get());
                out.accept(ZpItems.AMMO_CUSTOM2.get());
                out.accept(ZpItems.AMMO_22LR.get());
                out.accept(ZpItems.AMMO_5_45X39.get());
                out.accept(ZpItems.AMMO_5_56X45.get());
                out.accept(ZpItems.AMMO_12.get());
                out.accept(ZpItems.AMMO_ROCKET.get());
                out.accept(ZpItems.AMMO_FLARE.get());
                out.accept(ZpItems.AMMO_GAUSS.get());
                out.accept(ZpItems.AMMO_GRENADE40MM.get());
                out.accept(ZpItems.AMMO_WOG25.get());
                out.accept(ZpItems.AMMO_7_62X25.get());
                out.accept(ZpItems.AMMO_7_62X39.get());
                out.accept(ZpItems.AMMO_7_62X54R.get());
                out.accept(ZpItems.AMMO_9X39.get());
                out.accept(ZpItems.AMMO_45ACP.get());
                out.accept(ZpItems.AMMO_5_7X28.get());
                out.accept(ZpItems.AMMO_308WIN.get());
                out.accept(ZpItems.AMMO_357M.get());
                out.accept(ZpItems.AMMO_50BMG.get());
            }).build());

    // Stage D batch 13: TabsZP.special (item.category.special)
    public static final RegistryObject<CreativeModeTab> SPECIAL = REGISTRY.register("special", () -> CreativeModeTab.builder()
            .title(Component.translatable("item.category.special"))
            .withTabsBefore(ResourceLocation.fromNamespaceAndPath(ZombiePlague2Mod.MODID, "ammo"))
            .icon(() -> new ItemStack(ZpItems.SCARE_PUMPKIN.get()))
            .displayItems((params, out) -> {
                out.accept(ZpItems.SCARE_PUMPKIN.get());
                out.accept(ZpItems.CARAMEL.get());
                out.accept(ZpItems.SCARE_AMMO.get());
                out.accept(ZpItems.CARAMEL_AMMO.get());
                out.accept(ZpItems.SCARE_SWORD.get());
                out.accept(ZpItems.CARAMEL_SWORD.get());
            }).build());

    // Stage D batch 15: TabsZP.medicine (item.category.medicine); order follows ItemsZp init
    public static final RegistryObject<CreativeModeTab> MEDICINE = REGISTRY.register("medicine", () -> CreativeModeTab.builder()
            .title(Component.translatable("item.category.medicine"))
            .withTabsBefore(ResourceLocation.fromNamespaceAndPath(ZombiePlague2Mod.MODID, "special"))
            .icon(() -> new ItemStack(ZpItems.ADRENALINE.get()))
            .displayItems((params, out) -> {
                out.accept(ZpItems.ADRENALINE.get());
                out.accept(ZpItems.COKE.get());
                out.accept(ZpItems.ANTIHEADACHE.get());
                out.accept(ZpItems.ANTIHUNGER.get());
                out.accept(ZpItems.ANTIPOISON.get());
                out.accept(ZpItems.POISON.get());
                out.accept(ZpItems.ANTITOXIN.get());
                out.accept(ZpItems.GOOD_VISION.get());
                out.accept(ZpItems.HEAL.get());
                out.accept(ZpItems.ANTIRADIATION_PILL.get());
                out.accept(ZpItems.METH.get());
                out.accept(ZpItems.NIGHT_VISION_PILL.get());
                out.accept(ZpItems.STEROID.get());
                out.accept(ZpItems.ANTIVIRUS_SYRINGE.get());
                out.accept(ZpItems.BANDAGE.get());
                out.accept(ZpItems.TIRE_PILL.get());
                out.accept(ZpItems.MILITARY_BANDAGE.get());
                out.accept(ZpItems.BLIND_SYRINGE.get());
                out.accept(ZpItems.BLOOD_BAG.get());
                out.accept(ZpItems.HEROIN.get());
                out.accept(ZpItems.MORPHINE.get());
                out.accept(ZpItems.DEATH_SYRINGE.get());
                out.accept(ZpItems.VIRUS_SYRINGE.get());
                out.accept(ZpItems.AI2_KIT.get());
                out.accept(ZpItems.AID_KIT.get());
                out.accept(ZpItems.ANTIDOTE_SYRINGE.get());
                out.accept(ZpItems.MEM_ELIXIR.get());
                out.accept(ZpItems.STIMULATOR.get());
            }).build());

    // Stage D batch 16: TabsZP.food (item.category.food)
    public static final RegistryObject<CreativeModeTab> FOOD = REGISTRY.register("food", () -> CreativeModeTab.builder()
            .title(Component.translatable("item.category.food"))
            .withTabsBefore(ResourceLocation.fromNamespaceAndPath(ZombiePlague2Mod.MODID, "medicine"))
            .icon(() -> new ItemStack(ZpItems.BURGER.get()))
            .displayItems((params, out) -> {
                out.accept(ZpItems.NUKA_COLA.get());
                out.accept(ZpItems.ANANAS.get());
                out.accept(ZpItems.BANANA.get());
                out.accept(ZpItems.JAM.get());
                out.accept(ZpItems.BURGER.get());
                out.accept(ZpItems.DONUT.get());
                out.accept(ZpItems.BEER.get());
                out.accept(ZpItems.BURN.get());
                out.accept(ZpItems.COLA.get());
                out.accept(ZpItems.WATER.get());
                out.accept(ZpItems.BOILED_WATER.get());
                out.accept(ZpItems.CACTUS_WATER.get());
                out.accept(ZpItems.CACTUS_FOOD.get());
                out.accept(ZpItems.PEPSI.get());
                out.accept(ZpItems.FISH_CANNED.get());
                out.accept(ZpItems.ORANGE.get());
                out.accept(ZpItems.PEA.get());
                out.accept(ZpItems.ROTTEN_APPLE.get());
                out.accept(ZpItems.BOILED_EGG.get());
                out.accept(ZpItems.HOTDOG.get());
                out.accept(ZpItems.SOUP.get());
                out.accept(ZpItems.STEWED_MEAT.get());
                out.accept(ZpItems.MUTTON_ZP.get());
                out.accept(ZpItems.COOKED_MUTTON.get());
                out.accept(ZpItems.VODKA.get());
                out.accept(ZpItems.CARP.get());
                out.accept(ZpItems.CATFISH.get());
                out.accept(ZpItems.TUNA.get());
                out.accept(ZpItems.JELLYFISH.get());
                out.accept(ZpItems.LEECH.get());
                out.accept(ZpItems.CARP_FRIED.get());
                out.accept(ZpItems.CATFISH_FRIED.get());
                out.accept(ZpItems.TUNA_FRIED.get());
            }).build());

    // 1.7.10 LootCasesZp.lootCases tab (item.category.lootCases)
    public static final RegistryObject<CreativeModeTab> LOOT_CASES = REGISTRY.register("loot_cases", () -> CreativeModeTab.builder()
            .title(Component.translatable("item.category.lootCases"))
            .withTabsBefore(ResourceLocation.fromNamespaceAndPath(ZombiePlague2Mod.MODID, "food"))
            .icon(() -> new ItemStack(ZpItems.TIER1_CHEST_ITEM.get()))
            .displayItems((params, out) -> {
                out.accept(ZpItems.TIER1_CHEST_ITEM.get());
                out.accept(ZpItems.TIER2_CHEST_ITEM.get());
                out.accept(ZpItems.TIER3_CHEST_ITEM.get());
                out.accept(ZpItems.TIER4_CHEST_ITEM.get());
                out.accept(ZpItems.TIER5_CHEST_ITEM.get());
                out.accept(ZpItems.TIER6_CHEST_ITEM.get());
                out.accept(ZpItems.TIER7_CHEST_ITEM.get());
                out.accept(ZpItems.TIER8_CHEST_ITEM.get());
                out.accept(ZpItems.TIER9_CHEST_ITEM.get());
                out.accept(ZpItems.TIER10_CHEST_ITEM.get());
                out.accept(ZpItems.TIER11_CHEST_ITEM.get());
                out.accept(ZpItems.TIER12_CHEST_ITEM.get());
                out.accept(ZpItems.TIER13_CHEST_ITEM.get());
                out.accept(ZpItems.TIER14_CHEST_ITEM.get());
                out.accept(ZpItems.TIER15_CHEST_ITEM.get());
                out.accept(ZpItems.TIER16_CHEST_ITEM.get());
                out.accept(ZpItems.TIER17_CHEST_ITEM.get());
                out.accept(ZpItems.TIER18_CHEST_ITEM.get());
                out.accept(ZpItems.TIER_X_SAFE_ITEM.get());
            }).build());

    public static final RegistryObject<CreativeModeTab> BOOKS = REGISTRY.register("books", () -> CreativeModeTab.builder()
            .title(Component.translatable("item.category.books"))
            .withTabsBefore(ResourceLocation.fromNamespaceAndPath(ZombiePlague2Mod.MODID, "loot_cases"))
            .icon(() -> new ItemStack(ZpItems.BOOK_HUNTER.get()))
            .displayItems((params, out) -> {
                out.accept(ZpItems.BOOK_HUNTER.get());
                out.accept(ZpItems.BOOK_FISHER.get());
                out.accept(ZpItems.BOOK_MINER.get());
                out.accept(ZpItems.BOOK_SURVIVOR.get());
                out.accept(ZpItems.BOOK_FARMER.get());
                out.accept(ZpItems.BOOK_GUNSMITH.get());
            }).build());

    // Stage E: TabsZP.mods (item.category.mods); 1.7.10 order follows ItemsZp registration (1299..1385)
    public static final RegistryObject<CreativeModeTab> MODS = REGISTRY.register("mods", () -> CreativeModeTab.builder()
            .title(Component.translatable("item.category.mods"))
            .withTabsBefore(ResourceLocation.fromNamespaceAndPath(ZombiePlague2Mod.MODID, "books"))
            .icon(() -> new ItemStack(ZpModules.LASER.get()))
            .displayItems((params, out) -> {
                out.accept(ZpModules.LASER.get());
                out.accept(ZpModules.ANGLE_FOREGRIP.get());
                out.accept(ZpModules.FOREGRIP.get());
                out.accept(ZpModules.M203.get());
                out.accept(ZpModules.GP25.get());
                out.accept(ZpModules.BIPOD.get());
                out.accept(ZpModules.ACOG2X.get());
                out.accept(ZpModules.SCOPE_EOTECH.get());
                out.accept(ZpModules.SCOPE_KOBRA.get());
                out.accept(ZpModules.SCOPE_KASHTAN.get());
                out.accept(ZpModules.PISTOL_SCOPE.get());
                out.accept(ZpModules.SCOPE_PU.get());
                out.accept(ZpModules.HUNTING_SCOPE.get());
                out.accept(ZpModules.SCOPE4X.get());
                out.accept(ZpModules.PSO4X.get());
                out.accept(ZpModules.SCOPE6X.get());
                out.accept(ZpModules.PSO6X.get());
                out.accept(ZpModules.ANPVS4.get());
                out.accept(ZpModules.NSPU.get());
                out.accept(ZpModules.FLASH_SUPPRESSOR_PISTOL.get());
                out.accept(ZpModules.FLASH_SUPPRESSOR_RIFLE.get());
                out.accept(ZpModules.MUZZLEBRAKE_RIFLE.get());
                out.accept(ZpModules.MUZZLEBRAKE_PISTOL.get());
                out.accept(ZpModules.SILENCER_RIFLE.get());
                out.accept(ZpModules.SILENCER_PISTOL.get());
            }).build());

    // Stage E: TabsZP.weap (item.category.weapons); 1.7.10 order follows ItemsZp registration (1395..1941)
    public static final RegistryObject<CreativeModeTab> WEAP = REGISTRY.register("weapons", () -> CreativeModeTab.builder()
            .title(Component.translatable("item.category.weapons"))
            .withTabsBefore(ResourceLocation.fromNamespaceAndPath(ZombiePlague2Mod.MODID, "mods"))
            .icon(() -> new ItemStack(ZpGuns.DEAGLE.get()))
            .displayItems((params, out) -> {
                out.accept(ZpGuns.RPG28.get());
                out.accept(ZpGuns.M79.get());
                out.accept(ZpGuns.DEAGLE.get());
                out.accept(ZpGuns.DEAGLE_GOLD.get());
                out.accept(ZpGuns.FLARE.get());
                out.accept(ZpGuns.TT.get());
                out.accept(ZpGuns.M1911.get());
                out.accept(ZpGuns.GLOCK18.get());
                out.accept(ZpGuns.PYTHON.get());
                out.accept(ZpGuns.M1894.get());
                out.accept(ZpGuns.CUSTOM_PISTOL.get());
                out.accept(ZpGuns.CUSTOM_REVOLVER.get());
                out.accept(ZpGuns.CUSTOM_SNIPER.get());
                out.accept(ZpGuns.CUSTOM_RIFLE.get());
                out.accept(ZpGuns.FIVESEVEN.get());
                out.accept(ZpGuns.PM.get());
                out.accept(ZpGuns.WALTHER.get());
                out.accept(ZpGuns.MAC10.get());
                out.accept(ZpGuns.MINI_UZI.get());
                out.accept(ZpGuns.CASULL290.get());
                out.accept(ZpGuns.AKM.get());
                out.accept(ZpGuns.AK12.get());
                out.accept(ZpGuns.M16A1.get());
                out.accept(ZpGuns.M4A1.get());
                out.accept(ZpGuns.AKSU.get());
                out.accept(ZpGuns.VSS.get());
                out.accept(ZpGuns.OC14.get());
                out.accept(ZpGuns.G36K.get());
                out.accept(ZpGuns.AUG.get());
                out.accept(ZpGuns.BIZON.get());
                out.accept(ZpGuns.UMP45.get());
                out.accept(ZpGuns.MP5.get());
                out.accept(ZpGuns.P90.get());
                out.accept(ZpGuns.SPORTER.get());
                out.accept(ZpGuns.MINI14.get());
                out.accept(ZpGuns.SCOUT.get());
                out.accept(ZpGuns.CROSSBOW.get());
                out.accept(ZpGuns.GAUSS.get());
                out.accept(ZpGuns.RPK.get());
                out.accept(ZpGuns.PKM.get());
                out.accept(ZpGuns.M249.get());
                out.accept(ZpGuns.MP40.get());
                out.accept(ZpGuns.PPSH.get());
                out.accept(ZpGuns.AR15.get());
                out.accept(ZpGuns.SG550.get());
                out.accept(ZpGuns.FAL.get());
                out.accept(ZpGuns.SKS.get());
                out.accept(ZpGuns.SVD.get());
                out.accept(ZpGuns.SCAR.get());
                out.accept(ZpGuns.BLASER93.get());
                out.accept(ZpGuns.MOSIN.get());
                out.accept(ZpGuns.BARRETT_M82A1.get());
                out.accept(ZpGuns.M24.get());
                out.accept(ZpGuns.M1895.get());
                out.accept(ZpGuns.TOZ66.get());
                out.accept(ZpGuns.CUSTOM_SHOTGUN.get());
                out.accept(ZpGuns.TOZ66_SHORT.get());
                out.accept(ZpGuns.REM870.get());
                out.accept(ZpGuns.SAIGA12.get());
                out.accept(ZpGuns.SPAS12.get());
            }).build());

    private ZpCreativeTabs() {
    }
}
