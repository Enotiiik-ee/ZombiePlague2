package ru.bouh.zombieplague2.network;

import java.util.function.Supplier;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.network.PacketDistributor;
import ru.bouh.zombieplague2.client.ZpClientPacketHandlers;

/**
 * 1.7.10 particle packets: ParticleExplosion, ParticleExplosionThermobaric (explosion position +
 * size, 256 block radius) and ParticleCloud (position, velocity, rgb, scale, count).
 */
public final class ParticleMessages {
    private ParticleMessages() {
    }

    private static void sendNear(Level level, double x, double y, double z, double range, Object message) {
        ZpNetwork.CHANNEL.send(PacketDistributor.NEAR.with(
                () -> new PacketDistributor.TargetPoint(x, y, z, range, level.dimension())), message);
    }

    public record Explosion(double x, double y, double z, double size, boolean thermobaric) {
        public static void encode(Explosion m, FriendlyByteBuf buf) {
            buf.writeDouble(m.x());
            buf.writeDouble(m.y());
            buf.writeDouble(m.z());
            buf.writeDouble(m.size());
            buf.writeBoolean(m.thermobaric());
        }

        public static Explosion decode(FriendlyByteBuf buf) {
            return new Explosion(buf.readDouble(), buf.readDouble(), buf.readDouble(), buf.readDouble(), buf.readBoolean());
        }

        public static void handle(Explosion m, Supplier<NetworkEvent.Context> supplier) {
            NetworkEvent.Context ctx = supplier.get();
            ctx.enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT,
                    () -> () -> ZpClientPacketHandlers.particleExplosion(m.x(), m.y(), m.z(), m.size(), m.thermobaric())));
            ctx.setPacketHandled(true);
        }
    }

    public record Cloud(double x, double y, double z, double ox, double oy, double oz,
                        float r, float g, float b, float scale, int count) {
        public static void encode(Cloud m, FriendlyByteBuf buf) {
            buf.writeDouble(m.x());
            buf.writeDouble(m.y());
            buf.writeDouble(m.z());
            buf.writeDouble(m.ox());
            buf.writeDouble(m.oy());
            buf.writeDouble(m.oz());
            buf.writeFloat(m.r());
            buf.writeFloat(m.g());
            buf.writeFloat(m.b());
            buf.writeFloat(m.scale());
            buf.writeVarInt(m.count());
        }

        public static Cloud decode(FriendlyByteBuf buf) {
            return new Cloud(buf.readDouble(), buf.readDouble(), buf.readDouble(),
                    buf.readDouble(), buf.readDouble(), buf.readDouble(),
                    buf.readFloat(), buf.readFloat(), buf.readFloat(), buf.readFloat(), buf.readVarInt());
        }

        public static void handle(Cloud m, Supplier<NetworkEvent.Context> supplier) {
            NetworkEvent.Context ctx = supplier.get();
            ctx.enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT,
                    () -> () -> ZpClientPacketHandlers.particleCloud(m.x(), m.y(), m.z(), m.ox(), m.oy(), m.oz(),
                            m.r(), m.g(), m.b(), m.scale(), m.count())));
            ctx.setPacketHandled(true);
        }
    }

    public static void sendExplosion(Level level, double x, double y, double z, double size, boolean thermobaric) {
        if (!level.isClientSide) {
            sendNear(level, x, y, z, 256.0D, new Explosion(x, y, z, size, thermobaric));
        }
    }

    public static void sendCloud(Level level, double x, double y, double z, double ox, double oy, double oz,
                                 float r, float g, float b, float scale, int count) {
        if (!level.isClientSide) {
            sendNear(level, x, y, z, 32.0D, new Cloud(x, y, z, ox, oy, oz, r, g, b, scale, count));
        }
    }

    /** 1.7.10 ParticleSpark(entityId): 16 sparks in front of the entity (Mjolnir hit). */
    public record Spark(int entityId) {
        public static void encode(Spark m, FriendlyByteBuf buf) {
            buf.writeInt(m.entityId());
        }

        public static Spark decode(FriendlyByteBuf buf) {
            return new Spark(buf.readInt());
        }

        public static void handle(Spark m, Supplier<NetworkEvent.Context> supplier) {
            NetworkEvent.Context ctx = supplier.get();
            ctx.enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT,
                    () -> () -> ZpClientPacketHandlers.particleSpark(m.entityId())));
            ctx.setPacketHandled(true);
        }
    }

    /** 1.7.10 ParticleBlood2(entityId): blood burst on a hurt living entity (12-15 drops). */
    public record Blood2(int entityId) {
        public static void encode(Blood2 m, FriendlyByteBuf buf) {
            buf.writeInt(m.entityId());
        }

        public static Blood2 decode(FriendlyByteBuf buf) {
            return new Blood2(buf.readInt());
        }

        public static void handle(Blood2 m, Supplier<NetworkEvent.Context> supplier) {
            NetworkEvent.Context ctx = supplier.get();
            ctx.enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT,
                    () -> () -> ZpClientPacketHandlers.particleBlood2(m.entityId())));
            ctx.setPacketHandled(true);
        }
    }

    /** 1.7.10 ParticleItemCrack(entityId, itemId): broken item particles of the held item (bucket). */
    public record ItemCrack(int entityId, ItemStack stack) {
        public static void encode(ItemCrack m, FriendlyByteBuf buf) {
            buf.writeInt(m.entityId());
            buf.writeItem(m.stack());
        }

        public static ItemCrack decode(FriendlyByteBuf buf) {
            int id = buf.readInt();
            ItemStack stack = buf.readItem();
            return new ItemCrack(id, stack);
        }

        public static void handle(ItemCrack m, Supplier<NetworkEvent.Context> supplier) {
            NetworkEvent.Context ctx = supplier.get();
            ctx.enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT,
                    () -> () -> ZpClientPacketHandlers.particleItemCrack(m.entityId(), m.stack())));
            ctx.setPacketHandled(true);
        }
    }

    /** 1.7.10 ParticleZombieBlockCrack(x, y, z): zombie mining block crack particles at exposed faces. */
    public record ZombieBlockCrack(int x, int y, int z) {
        public static void encode(ZombieBlockCrack m, FriendlyByteBuf buf) {
            buf.writeInt(m.x());
            buf.writeInt(m.y());
            buf.writeInt(m.z());
        }

        public static ZombieBlockCrack decode(FriendlyByteBuf buf) {
            return new ZombieBlockCrack(buf.readInt(), buf.readInt(), buf.readInt());
        }

        public static void handle(ZombieBlockCrack m, Supplier<NetworkEvent.Context> supplier) {
            NetworkEvent.Context ctx = supplier.get();
            ctx.enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT,
                    () -> () -> ZpClientPacketHandlers.particleZombieBlockCrack(m.x(), m.y(), m.z())));
            ctx.setPacketHandled(true);
        }
    }

    /** 1.7.10 ParticleBookExplode(x, y, z): 10 explosion puffs when an enchanted bookshelf is emptied. */
    public record BookExplode(double x, double y, double z) {
        public static void encode(BookExplode m, FriendlyByteBuf buf) {
            buf.writeDouble(m.x());
            buf.writeDouble(m.y());
            buf.writeDouble(m.z());
        }

        public static BookExplode decode(FriendlyByteBuf buf) {
            return new BookExplode(buf.readDouble(), buf.readDouble(), buf.readDouble());
        }

        public static void handle(BookExplode m, Supplier<NetworkEvent.Context> supplier) {
            NetworkEvent.Context ctx = supplier.get();
            ctx.enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT,
                    () -> () -> ZpClientPacketHandlers.particleBookExplode(m.x(), m.y(), m.z())));
            ctx.setPacketHandled(true);
        }
    }

    /** 1.7.10 ParticleCowReloading(x, y, z): 10 happy-villager particles when the cow reload finishes. */
    public record CowReloading(double x, double y, double z) {
        public static void encode(CowReloading m, FriendlyByteBuf buf) {
            buf.writeDouble(m.x());
            buf.writeDouble(m.y());
            buf.writeDouble(m.z());
        }

        public static CowReloading decode(FriendlyByteBuf buf) {
            return new CowReloading(buf.readDouble(), buf.readDouble(), buf.readDouble());
        }

        public static void handle(CowReloading m, Supplier<NetworkEvent.Context> supplier) {
            NetworkEvent.Context ctx = supplier.get();
            ctx.enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT,
                    () -> () -> ZpClientPacketHandlers.particleCowReloading(m.x(), m.y(), m.z())));
            ctx.setPacketHandled(true);
        }
    }

    public static void sendSpark(Level level, Entity entity) {
        if (!level.isClientSide) {
            sendNear(level, entity.getX(), entity.getY(), entity.getZ(), 256.0D, new Spark(entity.getId()));
        }
    }

    public static void sendBlood2(Level level, Entity entity) {
        if (!level.isClientSide) {
            sendNear(level, entity.getX(), entity.getY(), entity.getZ(), 256.0D, new Blood2(entity.getId()));
        }
    }

    public static void sendItemCrack(Level level, Entity entity, ItemStack stack) {
        if (!level.isClientSide) {
            sendNear(level, entity.getX(), entity.getY(), entity.getZ(), 256.0D, new ItemCrack(entity.getId(), stack.copy()));
        }
    }

    public static void sendZombieBlockCrack(Level level, int x, int y, int z) {
        if (!level.isClientSide) {
            sendNear(level, x, y, z, 86.0D, new ZombieBlockCrack(x, y, z));
        }
    }

    public static void sendBookExplode(Level level, double x, double y, double z) {
        if (!level.isClientSide) {
            sendNear(level, x, y, z, 64.0D, new BookExplode(x, y, z));
        }
    }

    public static void sendCowReloading(Level level, double x, double y, double z) {
        if (!level.isClientSide) {
            sendNear(level, x, y, z, 256.0D, new CowReloading(x, y, z));
        }
    }
}
