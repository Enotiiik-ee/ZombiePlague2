package ru.bouh.zombieplague2.gameplay;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.monster.EnderMan;
import net.minecraft.world.entity.monster.Skeleton;
import net.minecraft.world.entity.monster.Slime;
import net.minecraft.world.entity.monster.Spider;
import net.minecraft.world.entity.monster.Witch;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.entity.monster.ZombifiedPiglin;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.server.ServerLifecycleHooks;
import ru.bouh.zombieplague2.ZombiePlague2Mod;
import ru.bouh.zombieplague2.config.ZpConfig;
import ru.bouh.zombieplague2.entity.zombie.AZombieBase;
import ru.bouh.zombieplague2.entity.zombie.ZpZombieKind;
import ru.bouh.zombieplague2.registry.ZpEntities;

import java.util.List;

/**
 * Night horde spawner and vanilla spawn replacement matching the 1.7.10 EntitiesZp / EntityManager
 * behaviour: vanilla hostile zombies become Zombie Plague citizens and other overworld hostiles are
 * suppressed; the mod's zombie kinds fill up the per-world monster limit (WorldManager.maxMonsterType)
 * with weighted spawns in the dark, mostly at night.
 */
@Mod.EventBusSubscriber(modid = ZombiePlague2Mod.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class ZpZombieSpawner {
    private static int tickCounter;

    private ZpZombieSpawner() {
    }

    @SubscribeEvent
    public static void onEntityJoin(EntityJoinLevelEvent event) {
        if (event.getLevel().isClientSide()) {
            return;
        }
        Entity entity = event.getEntity();
        if (entity instanceof AZombieBase) {
            return;
        }
        if (entity instanceof Zombie zombie && !(zombie instanceof ZombifiedPiglin)) {
            event.setCanceled(true);
            if (event.getLevel() instanceof ServerLevel level) {
                AZombieBase replacement = ZpEntities.CITIZEN.get().create(level);
                if (replacement != null) {
                    replacement.moveTo(zombie.getX(), zombie.getY(), zombie.getZ(), zombie.getYRot(), zombie.getXRot());
                    replacement.finalizeSpawn(level, level.getCurrentDifficultyAt(replacement.blockPosition()),
                            MobSpawnType.NATURAL, null, null);
                    level.addFreshEntity(replacement);
                }
            }
            return;
        }
        if (event.getLevel() instanceof ServerLevel level && level.dimension() == Level.OVERWORLD
                && (entity instanceof Creeper || entity instanceof Skeleton || entity instanceof Spider
                || entity instanceof EnderMan || entity instanceof Witch || entity instanceof Slime)
                && !entity.isPassenger()) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void onServerTick(TickEvent.ServerTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }
        MinecraftServer server = ServerLifecycleHooks.getCurrentServer();
        if (server == null) {
            return;
        }
        ServerLevel level = server.overworld();
        if (level == null || level.getDifficulty() == Difficulty.PEACEFUL) {
            return;
        }
        tickCounter++;
        if (tickCounter % 10 != 0) {
            return;
        }
        int cap = ZpWorldManager.maxMonsterType > 0 ? ZpWorldManager.maxMonsterType : 150;
        long time = level.getDayTime() % 24000L;
        boolean night = time >= 13000L && time < 23000L;
        long day = level.getGameTime() / 24000L;
        for (ServerPlayer player : level.players()) {
            AABB area = player.getBoundingBox().inflate(96.0D);
            List<AZombieBase> nearby = level.getEntitiesOfClass(AZombieBase.class, area);
            if (nearby.size() >= cap) {
                continue;
            }
            if (!night && level.random.nextFloat() > 0.05F) {
                continue;
            }
            int attempts = Math.min(3, Math.max(1, cap - nearby.size()));
            for (int i = 0; i < attempts; i++) {
                trySpawn(level, player, day);
            }
        }
    }

    private static void trySpawn(ServerLevel level, ServerPlayer player, long day) {
        double angle = level.random.nextDouble() * Math.PI * 2.0D;
        double radius = 16.0D + level.random.nextDouble() * 28.0D;
        int x = (int) Math.floor(player.getX() + Math.cos(angle) * radius);
        int z = (int) Math.floor(player.getZ() + Math.sin(angle) * radius);
        int y = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z);
        BlockPos pos = new BlockPos(x, y, z);
        if (!level.hasChunkAt(pos)) {
            return;
        }
        BlockState below = level.getBlockState(pos.below());
        if (!below.isFaceSturdy(level, pos.below(), Direction.UP)) {
            return;
        }
        BlockState at = level.getBlockState(pos);
        BlockState above = level.getBlockState(pos.above());
        if (!at.getCollisionShape(level, pos).isEmpty() || !above.getCollisionShape(level, pos.above()).isEmpty()) {
            return;
        }
        if (level.getBrightness(LightLayer.BLOCK, pos) > 8) {
            return;
        }
        // User request: do not spawn where sunlight reaches the spot (sky light). During the day
        // the surface is lit, so mobs only appear in the dark (night / deep shade).
        if (level.getBrightness(LightLayer.SKY, pos) > 8) {
            return;
        }
        ZpZombieKind kind = pickKind(level, day);
        if (kind == null) {
            return;
        }
        AZombieBase zombie = ZpEntities.create(kind, level);
        if (zombie == null) {
            return;
        }
        zombie.moveTo(x + 0.5D, y, z + 0.5D, level.random.nextFloat() * 360.0F, 0.0F);
        zombie.finalizeSpawn(level, level.getCurrentDifficultyAt(pos), MobSpawnType.NATURAL, null, null);
        level.addFreshEntity(zombie);
    }

    private static ZpZombieKind pickKind(ServerLevel level, long day) {
        int total = 0;
        for (ZpZombieKind kind : ZpZombieKind.values()) {
            if (kind.weight > 0 && day >= kind.minDay) {
                total += kind.weight;
            }
        }
        if (total <= 0) {
            return null;
        }
        int roll = level.random.nextInt(total);
        for (ZpZombieKind kind : ZpZombieKind.values()) {
            if (kind.weight > 0 && day >= kind.minDay) {
                roll -= kind.weight;
                if (roll < 0) {
                    return kind;
                }
            }
        }
        return ZpZombieKind.CITIZEN;
    }
}
