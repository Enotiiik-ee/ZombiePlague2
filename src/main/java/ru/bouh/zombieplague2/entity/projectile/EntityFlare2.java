package ru.bouh.zombieplague2.entity.projectile;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import ru.bouh.zombieplague2.registry.ZpEntities;
import ru.bouh.zombieplague2.registry.ZpParticles;
import ru.bouh.zombieplague2.utils.SoundUtils;

/**
 * 1.7.10 ru.BouH_.entity.projectile.EntityFlare2: airdrop marker dropped from y=256 by EntityFlare.
 * Falls at 0.25 blocks/tick, a flame particle trail follows it, burning blocks under it catch fire,
 * on landing it places a chest and stays glowing for 600 ticks.
 * Gap: the 1.7.10 chest contents (10 random items from EnumLootGroups / LootSpawnManager) cannot be
 * filled yet because the loot spawn system is not ported; the chest is placed empty.
 */
public class EntityFlare2 extends Entity {
    private int ticksOnGround;

    public EntityFlare2(EntityType<? extends EntityFlare2> type, Level level) {
        super(type, level);
    }

    public EntityFlare2(Level level, double x, double y, double z) {
        super(ZpEntities.FLARE_2.get(), level);
        this.setPos(x, y, z);
    }

    @Override
    protected void defineSynchedData() {
    }

    public void spawnParticles() {
        for (int i = 0; i < 2; i++) {
            this.level().addParticle(ZpParticles.FLARE_FLAME2.get(), this.getX(), this.getY(), this.getZ(), 0.0, 0.0, 0.0);
        }
    }

    public void spawnParticles2() {
        ru.bouh.zombieplague2.misc.ZpParticlePending.cloudRed = 0.9F;
        ru.bouh.zombieplague2.misc.ZpParticlePending.cloudGreen = 0.9F;
        ru.bouh.zombieplague2.misc.ZpParticlePending.cloudBlue = 0.9F;
        for (int i = 0; i < 4; i++) {
            ru.bouh.zombieplague2.misc.ZpParticlePending.cloudScale = 1.2F - this.random.nextFloat() * 0.4F;
            this.level().addParticle(ZpParticles.COLORED_CLOUD.get(), this.getX(), this.getY(), this.getZ(),
                    this.random.nextGaussian() * 0.03, this.random.nextGaussian() * 0.03, this.random.nextGaussian() * 0.03);
        }
    }

    public void playSound() {
        if (this.tickCount == 1 || this.tickCount % 25 == 0) {
            SoundUtils.playClientMovingSound(this, "zombieplague2:flare", 1.5F, 4.0F);
        }
    }

    @Override
    public void tick() {
        super.tick();
        int x = (int) Math.floor(this.getX());
        int z = (int) Math.floor(this.getZ());
        int y = (int) this.getY();
        if (this.verticalCollision) {
            this.setOnGround(true);
            if (this.ticksOnGround == 0) {
                this.spawnCase(x, y + 1, z);
                this.level().setBlockAndUpdate(new BlockPos(x, y, z), Blocks.FIRE.defaultBlockState());
                this.setPos(this.getX(), y + 2, this.getZ());
                this.ticksOnGround++;
            }
        }
        if (this.onGround()) {
            if (this.ticksOnGround == 0) {
                this.spawnCase(x, y, z);
                this.setPos(this.getX(), y + 1, this.getZ());
            }
            if (this.ticksOnGround++ >= 600) {
                this.discard();
            }
        }
        if (this.level().isClientSide) {
            BlockPos center = BlockPos.containing(this.getX(), this.getY() + 0.5, this.getZ());
            if (this.level().getFluidState(center).is(net.minecraft.tags.FluidTags.WATER)) {
                if (this.tickCount == 1 || this.tickCount % 4 == 0) {
                    SoundUtils.playClientMovingSoundVanilla(this, SoundEvents.GENERIC_EXTINGUISH_FIRE, 0.6F, 1.0F);
                }
                this.spawnParticles2();
            }
            this.spawnParticles();
            this.playSound();
        }
        Vec3 motion = this.getDeltaMovement();
        this.move(MoverType.SELF, new Vec3(motion.x, -this.getGravityVelocity(), motion.z));
        if (this.onGround()) {
            this.setDeltaMovement(motion.x * 0.7, 0.0, motion.z * 0.7);
        } else {
            this.setDeltaMovement(motion.x, -this.getGravityVelocity(), motion.z);
        }
    }

    /** 1.7.10 spawnCase: chest placement plus 10 random EnumLootGroups items. */
    private void spawnCase(int x, int y, int z) {
        BlockPos pos = new BlockPos(x, y, z);
        this.level().setBlockAndUpdate(pos, Blocks.CHEST.defaultBlockState());
        if (this.level().getBlockEntity(pos) instanceof net.minecraft.world.level.block.entity.ChestBlockEntity chest) {
            net.minecraft.world.level.Level level = this.level();
            for (int i = 0; i < 10; i++) {
                ru.bouh.zombieplague2.loot.EnumLootGroups group =
                        ru.bouh.zombieplague2.loot.EnumLootGroups.getLootGroupById(
                                level.random.nextInt(ru.bouh.zombieplague2.loot.EnumLootGroups.values().length));
                java.util.List<ru.bouh.zombieplague2.loot.LootSpawnManager> list = new java.util.ArrayList<>(group.getLSP());
                net.minecraft.world.item.ItemStack stack =
                        list.get(level.random.nextInt(list.size())).getRandomItemStack();
                if (stack != null && !stack.isEmpty()) {
                    int j = level.random.nextInt(chest.getContainerSize());
                    // 1.7.10: while (getStackInSlot(j) == null) setInventorySlotContents(j, stack)
                    if (chest.getItem(j).isEmpty()) {
                        chest.setItem(j, stack);
                    }
                }
            }
            chest.setChanged();
        }
    }

    protected float getGravityVelocity() {
        return 0.25F;
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        this.ticksOnGround = tag.getInt("ticksOnGround");
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        tag.putInt("ticksOnGround", this.ticksOnGround);
    }
}
