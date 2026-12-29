package ru.bouh.zombieplague2.misc;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.PrimedTnt;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseFireBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import ru.bouh.zombieplague2.utils.EntityUtils;
import ru.bouh.zombieplague2.utils.PluginUtils;

/**
 * 1.7.10 ru.BouH_.misc.ExplosionZp: custom explosion (ray-marched block destruction, armour-aware
 * entity damage with PluginUtils friend checks, knockback and optional fire) used by rockets,
 * grenades and traps. Standalone port (not the vanilla 1.20.1 Explosion pipeline).
 * Notes:
 *  - ConfigZp.explosionDestruction is read from ZpConfig.explosionDestruction (1.7 default true).
 *  - BlockState.getExplosionResistance/onBlockExploded receive a null Explosion (vanilla defaults
 *    ignore it); the Forge onExplosionDetonate event is not fired.
 *  - 1.7.10 blast-protection enchant reduction is mapped onto EnchantmentHelper.getDamageProtection
 *    + CombatRules.getDamageAfterMagicAbsorb with the vanilla explosion damage source.
 *  - explosionEffect() sends ParticleMessages.Explosion (256 block radius) to nearby clients.
 */
public class ExplosionZp {
    public static boolean explosionDestruction = true;

    public final Level level;
    @Nullable
    public Player player;
    @Nullable
    public final Entity exploder;
    public final double x;
    public final double y;
    public final double z;
    public float size;
    public final List<BlockPos> affectedBlocks = new ArrayList<>();
    public final Map<Entity, Vec3> affectedEntities = new LinkedHashMap<>();
    public boolean isFlaming;
    public boolean isSmoking;

    public ExplosionZp(Level level, @Nullable Entity exploder, double x, double y, double z, float size) {
        this(level, null, exploder, x, y, z, size);
    }

    public ExplosionZp(Level level, @Nullable Player player, @Nullable Entity exploder,
                       double x, double y, double z, float size) {
        this.level = level;
        this.player = player;
        this.exploder = exploder;
        this.x = x;
        this.y = y;
        this.z = z;
        this.size = size;
    }

    /** 1.7.10 Explosion.doExplosionA: collect blocks, post effects, then damage entities. */
    public void explode() {
        if (this.level.isClientSide) {
            return;
        }
        float originalSize = this.size;
        Set<BlockPos> set = new LinkedHashSet<>();
        if (ru.bouh.zombieplague2.config.ZpConfig.explosionDestruction) {
            int range = (int) Math.min(this.size * 2.0F, 64.0F);
            for (int i = 0; i < range; i++) {
                for (int j = 0; j < range; j++) {
                    for (int k = 0; k < range; k++) {
                        if (i == 0 || i == range - 1 || j == 0 || j == range - 1 || k == 0 || k == range - 1) {
                            double dx = i / (range - 1.0F) * 2.0F - 1.0F;
                            double dy = j / (range - 1.0F) * 2.0F - 1.0F;
                            double dz = k / (range - 1.0F) * 2.0F - 1.0F;
                            double len = Math.sqrt(dx * dx + dy * dy + dz * dz);
                            dx /= len;
                            dy /= len;
                            dz /= len;
                            float power = this.size * (0.7F + this.level.random.nextFloat() * 0.6F);
                            double px = this.x;
                            double py = this.y;
                            double pz = this.z;
                            for (float step = 0.3F; power > 0.0F; power -= step * 0.75F) {
                                int bx = Mth.floor(px);
                                int by = Mth.floor(py);
                                int bz = Mth.floor(pz);
                                BlockPos pos = new BlockPos(bx, by, bz);
                                BlockState state = this.level.getBlockState(pos);
                                if (!state.isAir()) {
                                    float resistance = state.getExplosionResistance(this.level, pos, null);
                                    power -= (resistance + 0.3F) * step;
                                }
                                if (power > 0.0F) {
                                    set.add(pos.immutable());
                                }
                                px += dx * step;
                                py += dy * step;
                                pz += dz * step;
                            }
                        }
                    }
                }
            }
            this.affectedBlocks.addAll(set);
        }
        this.postExplosion();
        this.size *= 2.0F;
        int x0 = Mth.floor(this.x - this.size - 1.0);
        int x1 = Mth.floor(this.x + this.size + 1.0);
        int y0 = Mth.floor(this.y - this.size - 1.0);
        int y1 = Mth.floor(this.y + this.size + 1.0);
        int z0 = Mth.floor(this.z - this.size - 1.0);
        int z1 = Mth.floor(this.z + this.size + 1.0);
        AABB box = new AABB(x0, y0, z0, x1, y1, z1);
        List<Entity> list = this.level.getEntities((Entity) null, box);
        Vec3 center = new Vec3(this.x, this.y, this.z);
        for (Entity entity : list) {
            double dist = entity.position().distanceTo(center) / this.size;
            if (dist > 1.5) {
                continue;
            }
            double ex = entity.getX() - this.x;
            double ey = entity.getY() + entity.getEyeHeight() - this.y;
            double ez = entity.getZ() - this.z;
            double d9 = Math.sqrt(ex * ex + ey * ey + ez * ez);
            if (d9 == 0.0) {
                continue;
            }
            ex /= d9;
            ey /= d9;
            ez /= d9;
            double seen = Explosion.getSeenPercent(center, entity);
            double d11 = (1.5 - dist) * seen;
            float dmg = (int) ((d11 * d11 + d11) * 4.8 * this.size + 1.0);
            float dmgAfterCalculations = EntityUtils.armorCalculations(dmg, entity);
            float velocity = 0.1F;
            boolean flag = false;
            if (this.exploder instanceof PrimedTnt tnt && tnt.getOwner() instanceof Player owner) {
                this.player = owner;
            }
            if (entity instanceof Player target && this.player != null) {
                flag = !PluginUtils.canDamage(this.player, entity) || !PluginUtils.canDamage(entity, this.player);
            }
            DamageSource source = this.level.damageSources().explosion(this.exploder, this.player);
            if (!flag) {
                if (entity instanceof Player target) {
                    target.getInventory().hurtArmor(source, dmg * 1.8F + 4.0F, new int[]{0, 1, 2, 3});
                }
                this.affectedEntities.put(entity, new Vec3(ex * d11 * velocity, ey * d11 * velocity, ez * d11 * velocity));
                float afterMagic = dmgAfterCalculations;
                if (entity instanceof LivingEntity living) {
                    int protection = EnchantmentHelper.getDamageProtection(living.getArmorSlots(), source);
                    afterMagic = net.minecraft.world.damagesource.CombatRules.getDamageAfterMagicAbsorb(dmgAfterCalculations, protection);
                }
                entity.hurt(source, afterMagic);
            }
            entity.push(ex * velocity, ey * velocity, ez * velocity);
        }
        this.size = originalSize;
    }

    /** 1.7.10 Explosion.explosionEffect: ParticleExplosion packet to players within 256 blocks. */
    protected void explosionEffect() {
        if (!this.level.isClientSide) {
            ru.bouh.zombieplague2.network.ParticleMessages.sendExplosion(this.level, this.x, this.y, this.z, this.size, false);
        }
    }

    /** 1.7.10 Explosion.postExplosion: destroy collected blocks and optionally set fire. */
    protected void postExplosion() {
        this.explosionEffect();
        if (this.isSmoking) {
            for (BlockPos pos : this.affectedBlocks) {
                BlockState state = this.level.getBlockState(pos);
                // 1.7.10 skipped BlockGasBase; the port has no gas blocks yet.
                if (!state.isAir()) {
                    state.onBlockExploded(this.level, pos, null);
                }
            }
        }
        if (this.isFlaming) {
            for (BlockPos pos : this.affectedBlocks) {
                BlockState state = this.level.getBlockState(pos);
                BlockPos below = pos.below();
                if (state.isAir() && this.level.getBlockState(below).isSolidRender(this.level, below)
                        && this.level.random.nextInt(3) == 0) {
                    this.level.setBlockAndUpdate(pos, BaseFireBlock.getState(this.level, pos));
                }
            }
        }
    }
}
