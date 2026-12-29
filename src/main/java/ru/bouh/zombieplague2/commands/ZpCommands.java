package ru.bouh.zombieplague2.commands;

import com.mojang.brigadier.arguments.FloatArgumentType;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import ru.bouh.zombieplague2.ZombiePlague2Mod;
import ru.bouh.zombieplague2.gameplay.ZpWorldManager;
import ru.bouh.zombieplague2.loot.EnumLootGroups;
import ru.bouh.zombieplague2.loot.ItemToSpawn;
import ru.bouh.zombieplague2.loot.LootSpawnManager;
import ru.bouh.zombieplague2.loot.ZpLootCaseBlockEntity;
import ru.bouh.zombieplague2.network.WorldMessages;
import ru.bouh.zombieplague2.registry.ZpBlocks;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

/**
 * 1.7.10 ru.BouH_.commands (Main.event.registerServerCommand):
 * /reloadLoot — reloadChest(1) for every loaded loot case (16 chunks around the player, the
 * 1.7.10 loaded tile list has no 1.20.1 equivalent);
 * /setChance &lt;float&gt; — writes "chance" into the held item's "zombieplague2" tag;
 * /checkAllLootGroups — logs tables whose spawn chance sums differ from 100;
 * /setDay &lt;int&gt; — sets the day counter and broadcasts PacketDay;
 * /changeChestsToLootCases — replaces vanilla chests around the player with a random loot case
 * (PlayerManager.chooseRandomLootCase).
 */
@Mod.EventBusSubscriber(modid = ZombiePlague2Mod.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class ZpCommands {
    private ZpCommands() {
    }

    @SubscribeEvent
    public static void onRegisterCommands(RegisterCommandsEvent event) {
        event.getDispatcher().register(Commands.literal("reloadLoot").executes(ctx -> reloadLoot(ctx.getSource())));
        event.getDispatcher().register(Commands.literal("setChance")
                .then(Commands.argument("chance", FloatArgumentType.floatArg()).executes(ctx ->
                        setChance(ctx.getSource(), FloatArgumentType.getFloat(ctx, "chance")))));
        event.getDispatcher().register(Commands.literal("checkAllLootGroups").executes(ctx -> checkAllLootGroups(ctx.getSource())));
        event.getDispatcher().register(Commands.literal("setDay")
                .then(Commands.argument("day", IntegerArgumentType.integer()).executes(ctx ->
                        setDay(ctx.getSource(), IntegerArgumentType.getInteger(ctx, "day")))));
        event.getDispatcher().register(Commands.literal("changeChestsToLootCases")
                .executes(ctx -> changeChestsToLootCases(ctx.getSource())));
    }

    private static void forEachBlockEntity(ServerLevel level, BlockPos center, int chunkRadius, Consumer<BlockEntity> action) {
        int cx = center.getX() >> 4;
        int cz = center.getZ() >> 4;
        for (int dx = -chunkRadius; dx <= chunkRadius; dx++) {
            for (int dz = -chunkRadius; dz <= chunkRadius; dz++) {
                ChunkAccess chunk = level.getChunkSource().getChunk(cx + dx, cz + dz, false);
                if (chunk instanceof LevelChunk levelChunk) {
                    for (BlockEntity be : new ArrayList<>(levelChunk.getBlockEntities().values())) {
                        action.accept(be);
                    }
                }
            }
        }
    }

    private static int reloadLoot(CommandSourceStack source) {
        if (!(source.getEntity() instanceof ServerPlayer player)) {
            return 0;
        }
        ServerLevel level = player.serverLevel();
        final int[] count = {0};
        forEachBlockEntity(level, player.blockPosition(), 16, be -> {
            if (be instanceof ZpLootCaseBlockEntity loot) {
                loot.reloadChest(1);
                BlockPos p = loot.getBlockPos();
                source.sendSuccess(() -> Component.literal("Reloaded LootCase [" + p.getX() + ", " + p.getY() + ", " + p.getZ() + "]"), false);
                count[0]++;
            }
        });
        return count[0] > 0 ? 1 : 0;
    }

    private static int setChance(CommandSourceStack source, float chance) {
        if (!(source.getEntity() instanceof ServerPlayer player)) {
            return 0;
        }
        ItemStack stack = player.getMainHandItem();
        if (!stack.isEmpty() && stack.hasTag() && stack.getTag().contains("zombieplague2", 10)) {
            float clamped = net.minecraft.util.Mth.clamp(chance, 0.0F, 1.0F);
            source.sendSuccess(() -> Component.literal("set: " + clamped).withStyle(ChatFormatting.AQUA), false);
            CompoundTag tag = stack.getTag().getCompound("zombieplague2");
            tag.putFloat("chance", chance);
        }
        return 1;
    }

    private static int checkAllLootGroups(CommandSourceStack source) {
        for (EnumLootGroups group : EnumLootGroups.values()) {
            int groupSum = 0;
            for (LootSpawnManager manager : group.getLSP()) {
                groupSum += manager.getSpawnChance();
                int itemSum = 0;
                String lastItem = "";
                for (ItemToSpawn item : manager.getLootSet()) {
                    itemSum += item.getSpawnChance();
                    lastItem = item.getItem().getDescriptionId();
                }
                if (itemSum != 100) {
                    ZombiePlague2Mod.LOGGER.info("PROBLEM-ITS-ID-N: {} : {}({})", group.getId(), lastItem, itemSum);
                }
            }
            if (groupSum != 100) {
                ZombiePlague2Mod.LOGGER.info("PROBLEM-LSP-ID: {}({})", group.getId(), groupSum);
            }
        }
        int mismatches = 0;
        for (EnumLootGroups group : EnumLootGroups.values()) {
            int groupSum = 0;
            for (LootSpawnManager manager : group.getLSP()) {
                groupSum += manager.getSpawnChance();
            }
            if (groupSum != 100) {
                mismatches++;
            }
        }
        final int result = mismatches;
        source.sendSuccess(() -> Component.literal("Checked loot groups: " + groupSumGroupsNote(result)), false);
        return 1;
    }

    private static String groupSumGroupsNote(int mismatches) {
        return mismatches == 0 ? "all sums are 100" : mismatches + " group(s) with sum != 100 (see log)";
    }

    private static int setDay(CommandSourceStack source, int day) {
        if (!(source.getEntity() instanceof ServerPlayer player)) {
            return 0;
        }
        ServerLevel level = player.serverLevel();
        ZpWorldManager.WorldSaveDay saveDay = ZpWorldManager.WorldSaveDay.getStorage(level);
        if (saveDay != null) {
            saveDay.day = Math.max(day, 0);
            WorldMessages.sendDayToDimension(level, ZpWorldManager.is7NightEnabled(), saveDay.day);
            source.sendSuccess(() -> Component.literal("Success"), false);
            return 1;
        }
        return 0;
    }

    /** 1.7.10 PlayerManager.chooseRandomLootCase. */
    public static Block chooseRandomLootCase(net.minecraft.util.RandomSource rand) {
        float r1 = rand.nextFloat();
        Block block;
        if (r1 <= 0.6F) {
            float r2 = rand.nextFloat();
            if (r2 <= 0.2F) {
                block = ZpBlocks.TIER1_CHEST.get();
            } else if (r2 <= 0.4F) {
                block = ZpBlocks.TIER2_CHEST.get();
            } else if (r2 <= 0.5F) {
                block = ZpBlocks.TIER3_CHEST.get();
            } else if (r2 <= 0.58F) {
                block = ZpBlocks.TIER17_CHEST.get();
            } else if (r2 <= 0.64F) {
                block = ZpBlocks.TIER15_CHEST.get();
            } else if (r2 <= 0.7F) {
                block = ZpBlocks.TIER16_CHEST.get();
            } else if (r2 <= 0.8F) {
                block = ZpBlocks.TIER12_CHEST.get();
            } else if (r2 <= 0.85F) {
                block = ZpBlocks.TIER10_CHEST.get();
            } else if (r2 <= 0.88F) {
                block = ZpBlocks.TIER11_CHEST.get();
            } else {
                block = ZpBlocks.TIER4_CHEST.get();
            }
        } else if (r1 <= 0.9F) {
            float r2 = rand.nextFloat();
            if (r2 <= 0.9F) {
                block = ZpBlocks.TIER5_CHEST.get();
            } else if (r2 <= 0.98F) {
                block = ZpBlocks.TIER6_CHEST.get();
            } else {
                block = ZpBlocks.TIER18_CHEST.get();
            }
        } else {
            float r2 = rand.nextFloat();
            if (r2 <= 0.5F) {
                block = ZpBlocks.TIER13_CHEST.get();
            } else if (r2 <= 0.65F) {
                block = ZpBlocks.TIER14_CHEST.get();
            } else if (r2 <= 0.8F) {
                block = ZpBlocks.TIER7_CHEST.get();
            } else if (r2 <= 0.95F) {
                block = ZpBlocks.TIER8_CHEST.get();
            } else {
                block = ZpBlocks.TIER9_CHEST.get();
            }
        }
        return block;
    }

    private static int changeChestsToLootCases(CommandSourceStack source) {
        if (!(source.getEntity() instanceof ServerPlayer player)) {
            return 0;
        }
        ServerLevel level = player.serverLevel();
        final int[] count = {0};
        forEachBlockEntity(level, player.blockPosition(), 16, be -> {
            if (be instanceof ChestBlockEntity) {
                BlockPos p = be.getBlockPos();
                Block lootCase = chooseRandomLootCase(level.random);
                level.setBlockAndUpdate(p, lootCase.defaultBlockState());
                source.sendSuccess(() -> Component.literal("Done - [" + p.getX() + ", " + p.getY() + ", " + p.getZ() + "]"), false);
                count[0]++;
            }
        });
        return count[0] > 0 ? 1 : 0;
    }
}
