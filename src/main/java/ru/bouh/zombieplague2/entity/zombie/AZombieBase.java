package ru.bouh.zombieplague2.entity.zombie;

import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import ru.bouh.zombieplague2.entity.projectile.EntityTrashProjectile;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;

/**
 * Port of the 1.7.10 AZombieBase core: undead mob (user request: burns in sunlight and hides from
 * the sun by day), random skin from the kind's texture folder, far target search (28 blocks, 12
 * through walls when the zombiesSeekXRay gamerule allows it), melee chase and block mining (AIMining).
 */
public class AZombieBase extends Monster {
    private static final EntityDataAccessor<Integer> DATA_SKIN =
            SynchedEntityData.defineId(AZombieBase.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Byte> DATA_MODIFIER =
            SynchedEntityData.defineId(AZombieBase.class, EntityDataSerializers.BYTE);
    /** 1.7.10 EntityZombieCitizen dataWatcher 12: IsVillager (set when a player/villager dies of the virus). */
    private static final EntityDataAccessor<Boolean> DATA_VILLAGER =
            SynchedEntityData.defineId(AZombieBase.class, EntityDataSerializers.BOOLEAN);

    public final ZpZombieKind kind;
    public boolean canMine = true;
    public boolean canPickUp = true;
    public boolean canUnSpawn;
    public int lockUnloadingTicks;
    public int eatProgress;

    public AZombieBase(EntityType<? extends AZombieBase> type, Level level) {
        this(type, level, ZpZombieKind.CITIZEN);
    }

    public AZombieBase(EntityType<? extends AZombieBase> type, Level level, ZpZombieKind kind) {
        super(type, level);
        this.kind = kind;
        this.xpReward = 3;
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(1, new ZpAttackGoal(this));
        this.goalSelector.addGoal(2, new ZpMiningGoal(this));
        this.goalSelector.addGoal(4, new ZpHideFromSunGoal(this));
        this.goalSelector.addGoal(6, new WaterAvoidingRandomStrollGoal(this, 0.9D));
        this.goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, 8.0F));
        this.goalSelector.addGoal(8, new RandomLookAroundGoal(this));
        this.targetSelector.addGoal(1, new ZpFindTargetGoal(this));
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(DATA_SKIN, 0);
        this.entityData.define(DATA_MODIFIER, (byte) 0);
        this.entityData.define(DATA_VILLAGER, false);
    }

    /** 1.7.10 EntityZombieCitizen.isVillager. */
    public boolean isVillager() {
        return this.entityData.get(DATA_VILLAGER);
    }

    /** 1.7.10 EntityZombieCitizen.setVillager. */
    public void setVillager(boolean villager) {
        this.entityData.set(DATA_VILLAGER, villager);
    }

    public int getSkin() {
        return this.entityData.get(DATA_SKIN);
    }

    public void setSkin(int skin) {
        this.entityData.set(DATA_SKIN, Math.max(0, Math.min(skin, this.kind.skins - 1)));
    }

    public int getModifierId() {
        return this.entityData.get(DATA_MODIFIER);
    }

    public void setModifierId(int id) {
        this.entityData.set(DATA_MODIFIER, (byte) id);
    }

    public boolean radiationModified() {
        return this.getModifierId() != 0;
    }

    /** 1.7.10 AZombieBase.getResourceLocation: textures/entity/<folder>/<folder><skin>.png. */
    public ResourceLocation getResourceLocation() {
        return new ResourceLocation("zombieplague2",
                "textures/entity/" + this.kind.folder + "/" + this.kind.folder + this.getSkin() + ".png");
    }

    public float getMiningStrength() {
        return this.kind.mining;
    }

    @Override
    public SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance difficulty,
                                        MobSpawnType reason, SpawnGroupData data, CompoundTag tag) {
        SpawnGroupData result = super.finalizeSpawn(level, difficulty, reason, data, tag);
        if (tag == null || !tag.contains("Skin")) {
            this.setSkin(this.random.nextInt(this.kind.skins));
        }
        if (this.getAttribute(Attributes.ARMOR) != null) {
            this.getAttribute(Attributes.ARMOR).setBaseValue(2 + this.random.nextInt(5));
        }
        this.setHealth(this.getMaxHealth());
        return result;
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("Skin", this.getSkin());
        tag.putInt("Modifier", this.getModifierId());
        tag.putBoolean("canUnSpawn", this.canUnSpawn);
        if (this.isVillager()) {
            tag.putBoolean("IsVillager", true);
        }
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if (tag.contains("Skin")) {
            this.setSkin(tag.getInt("Skin"));
        }
        if (tag.contains("Modifier")) {
            this.setModifierId(tag.getInt("Modifier"));
        }
        this.canUnSpawn = tag.getBoolean("canUnSpawn");
        if (tag.contains("IsVillager")) {
            this.setVillager(tag.getBoolean("IsVillager"));
        }
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.ZOMBIE_AMBIENT;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.ZOMBIE_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.ZOMBIE_DEATH;
    }

    @Override
    protected void playStepSound(BlockPos pos, BlockState state) {
        this.playSound(SoundEvents.ZOMBIE_STEP, 0.15F, 1.0F);
    }

    @Override
    protected float getSoundVolume() {
        return 0.8F;
    }

    /**
     * User request: undead burn in direct sunlight like vanilla zombies — day, no clouds covering
     * the head, and not while in rain or under water.
     */
    @Override
    public boolean isSunBurnTick() {
        if (!this.level().isDay() || this.level().isClientSide) {
            return false;
        }
        if (this.isInWaterRainOrBubble() || this.isUnderWater()) {
            return false;
        }
        BlockPos head = BlockPos.containing(this.getX(), this.getY() + this.getEyeHeight() * 0.5D, this.getZ());
        return this.level().getBrightness(LightLayer.SKY, head) > 8;
    }

    public boolean canThrowTrash() {
        return this.kind != ZpZombieKind.WOLF;
    }

    /**
     * 1.7.10 AITargetZp.func_75296_a: a creative (or spectator) player is never a valid target,
     * whichever way the target was set (search, hurt-by, group call for help).
     */
    @Override
    public void setTarget(LivingEntity target) {
        if (target instanceof Player player && (player.isCreative() || player.isSpectator())) {
            target = null;
        }
        super.setTarget(target);
    }

    public static boolean isTargetAllowed(LivingEntity target) {
        return !(target instanceof Player player) || (!player.isCreative() && !player.isSpectator());
    }

    /**
     * 1.7.10 AZombieBase.func_70636_d throw block: zombies throw rocks / bricks / bones / rotten
     * flesh (and acid/glass/plate, approximated with the ported trash variants) every 20 ticks at
     * a target standing 3+ blocks above them, with a chance boosted in the 7-night and in groups.
     */
    @Override
    public void tick() {
        super.tick();
        this.tickEating();
        if (this.level().isClientSide) {
            return;
        }
        LivingEntity target = this.getTarget();
        if (target instanceof Player player && (player.isCreative() || player.isSpectator())) {
            // The player switched to creative/spectator after being targeted: drop it.
            this.setTarget(null);
            target = null;
        }
        if (target == null || !target.isAlive()) {
            if (this.lockUnloadingTicks > 0) {
                this.lockUnloadingTicks--;
            }
        } else {
            this.tickThrow(target);
        }
        if (this.level().getGameRules().getBoolean(ru.bouh.zombieplague2.gameplay.ZpGameRules.ZOMBIES_CAN_PICK_ITEMS)
                && this.canPickUp && this.isAlive()) {
            this.lootItem();
        }
    }

    private void tickThrow(LivingEntity target) {
        if (this.lockUnloadingTicks < 1200) {
            this.lockUnloadingTicks++;
        }
        if (target.getY() - 3.0D >= this.getY() && this.canThrowTrash() && this.tickCount % 20 == 0) {
            boolean sevenNight = ru.bouh.zombieplague2.gameplay.ZpWorldManager.is7Night(this.level());
            List<AZombieBase> group = this.level().getEntitiesOfClass(AZombieBase.class,
                    this.getBoundingBox().inflate(2.0D));
            float chance = (sevenNight ? 0.025F : 0.005F) + group.size() * 0.001F;
            if ((sevenNight || group.size() > 3 || this.random.nextFloat() <= 0.005F)
                    && this.random.nextFloat() <= Math.min(chance, 0.15F)) {
                this.playSound(SoundEvents.ARROW_SHOOT, 1.0F,
                        0.4F / (this.random.nextFloat() * 0.4F + 0.8F));
                this.swing(InteractionHand.MAIN_HAND);
                ru.bouh.zombieplague2.entity.projectile.EntityThrowableZPBase projectile = this.createThrown(sevenNight);
                if (projectile == null) {
                    return;
                }
                double d0 = target.getY() + target.getEyeHeight() - 1.1D;
                double d1 = target.getX() - this.getX();
                double d2 = d0 - projectile.getY();
                double d3 = target.getZ() - this.getZ();
                float f = (float) Math.sqrt(d1 * d1 + d3 * d3) * 0.2F;
                projectile.shoot(d1, d2 + f, d3,
                        0.5F + this.random.nextFloat() * 1.8F, 6.0F + group.size() * 0.5F);
                this.level().addFreshEntity(projectile);
            }
        }
    }

    private ru.bouh.zombieplague2.entity.projectile.EntityThrowableZPBase createThrown(boolean sevenNight) {
        if (this.random.nextFloat() <= (sevenNight ? 0.2F : 0.1F)) {
            return this.random.nextBoolean()
                    ? ru.bouh.zombieplague2.entity.projectile.EntityTrashProjectile.create(this.level(), this,
                            ru.bouh.zombieplague2.entity.projectile.EntityTrashProjectile.Variant.ROCK)
                    : ru.bouh.zombieplague2.entity.projectile.EntityAcid.create(this.level(), this);
        }
        return switch (this.random.nextInt(5)) {
            case 0 -> ru.bouh.zombieplague2.entity.projectile.EntityGlassBottle.create(this.level(), this);
            case 1 -> ru.bouh.zombieplague2.entity.projectile.EntityTrashProjectile.create(this.level(), this,
                    EntityTrashProjectile.Variant.BRICK);
            case 2 -> ru.bouh.zombieplague2.entity.projectile.EntityTrashProjectile.create(this.level(), this,
                    EntityTrashProjectile.Variant.FLESH);
            case 3 -> ru.bouh.zombieplague2.entity.projectile.EntityTrashProjectile.create(this.level(), this,
                    EntityTrashProjectile.Variant.BONE);
            default -> ru.bouh.zombieplague2.entity.projectile.EntityPlate.create(this.level(), this);
        };
    }

    // ---- 1.7.10 AZombieBase eating (zombiesCanEatFood) ----

    private void tickEating() {
        if (!this.isAlive()
                || !this.level().getGameRules().getBoolean(ru.bouh.zombieplague2.gameplay.ZpGameRules.ZOMBIES_CAN_EAT_FOOD)) {
            return;
        }
        ItemStack stack = this.getMainHandItem();
        if (this.isHoldingFood() && !this.hasEffect(net.minecraft.world.effect.MobEffects.WITHER)) {
            if (!this.level().isClientSide) {
                if (this.eatProgress >= 160) {
                    this.heal(2.5F);
                    this.setItemSlot(net.minecraft.world.entity.EquipmentSlot.MAINHAND, this.onEaten(stack));
                    this.eatProgress = 0;
                }
            } else {
                if (this.tickCount % 2 == 0) {
                    this.spawnParticlesEating(stack);
                }
                if (this.tickCount % 5 == 0) {
                    boolean drink = stack.getUseAnimation() == net.minecraft.world.item.UseAnim.DRINK
                            && !(stack.getItem() instanceof net.minecraft.world.item.BucketItem);
                    SoundEvent sound = drink ? SoundEvents.GENERIC_DRINK : SoundEvents.GENERIC_EAT;
                    this.level().playLocalSound(this.getX(), this.getY(), this.getZ(), sound,
                            net.minecraft.sounds.SoundSource.NEUTRAL, 1.0F,
                            this.random.nextFloat() * 0.1F + 0.9F, false);
                }
            }
            this.eatProgress++;
        } else {
            this.eatProgress = 0;
        }
    }

    /** 1.7.10 AZombieBase.spawnParticlesEating: item crumbs around the mouth. */
    private void spawnParticlesEating(ItemStack stack) {
        float const1 = -net.minecraft.util.Mth.sin(this.getYHeadRot() / 180.0F * (float) Math.PI) * 0.6F;
        float const2 = net.minecraft.util.Mth.cos(this.getYHeadRot() / 180.0F * (float) Math.PI) * 0.6F;
        for (int i = 0; i < 2; i++) {
            this.level().addParticle(
                    new net.minecraft.core.particles.ItemParticleOption(net.minecraft.core.particles.ParticleTypes.ITEM, stack),
                    this.getX() + const1, this.getY() + this.getEyeHeight(), this.getZ() + const2,
                    this.random.nextGaussian() * 0.06D, this.random.nextDouble() * 0.3D, this.random.nextGaussian() * 0.06D);
        }
    }

    /** 1.7.10 AZombieBase.canEatItem: any ItemFood (edible in 1.20.1), trap grenade, milk/water bucket, potions. */
    public boolean canEatItem(ItemStack stack) {
        return !stack.isEmpty() && (stack.isEdible()
                || stack.is(ru.bouh.zombieplague2.registry.ZpItems.TRAP_GRENADE.get())
                || stack.is(net.minecraft.world.item.Items.MILK_BUCKET)
                || stack.is(net.minecraft.world.item.Items.WATER_BUCKET)
                || stack.is(net.minecraft.world.item.Items.POTION));
    }

    /** 1.7.10 AZombieBase.isEating (func_70113_ah): the held item is food. */
    public boolean isHoldingFood() {
        return this.canEatItem(this.getMainHandItem());
    }

    /** 1.7.10 AZombieBase.canPickUpFood: no food in hand, or the same food stack below its max size. */
    public boolean canPickUpFood(ItemStack stack) {
        return !this.isHoldingFood() || (this.getMainHandItem().getItem() == stack.getItem()
                && this.getMainHandItem().getCount() < this.getMainHandItem().getMaxStackSize());
    }

    /** 1.7.10 AZombieBase.onEaten: consumes the stack and returns the container (bottle, bowl, bucket). */
    protected ItemStack onEaten(ItemStack stack) {
        this.level().playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.PLAYER_BURP,
                net.minecraft.sounds.SoundSource.NEUTRAL, 1.0F, this.random.nextFloat() * 0.1F + 0.9F);
        ItemStack result = stack;
        net.minecraft.world.item.Item item = stack.getItem();
        if (stack.is(net.minecraft.world.item.Items.POTION)) {
            for (net.minecraft.world.effect.MobEffectInstance effect
                    : net.minecraft.world.item.alchemy.PotionUtils.getMobEffects(stack)) {
                this.addEffect(new net.minecraft.world.effect.MobEffectInstance(effect));
            }
            return new ItemStack(net.minecraft.world.item.Items.GLASS_BOTTLE);
        }
        if (item instanceof ru.bouh.zombieplague2.food.FoodDrinkStimulator
                || item instanceof ru.bouh.zombieplague2.food.FoodDrinkGlass
                || item instanceof ru.bouh.zombieplague2.food.FoodDrinkCactus) {
            return new ItemStack(net.minecraft.world.item.Items.GLASS_BOTTLE);
        }
        if (item instanceof ru.bouh.zombieplague2.food.FoodCactusBowl
                || stack.is(net.minecraft.world.item.Items.MUSHROOM_STEW)
                || stack.is(net.minecraft.world.item.Items.RABBIT_STEW)
                || stack.is(net.minecraft.world.item.Items.BEETROOT_SOUP)
                || stack.is(net.minecraft.world.item.Items.SUSPICIOUS_STEW)) {
            return new ItemStack(net.minecraft.world.item.Items.BOWL);
        }
        if (stack.is(net.minecraft.world.item.Items.LAVA_BUCKET)
                || stack.is(net.minecraft.world.item.Items.WATER_BUCKET)
                || stack.is(net.minecraft.world.item.Items.MILK_BUCKET)) {
            return new ItemStack(net.minecraft.world.item.Items.BUCKET);
        }
        if (item == ru.bouh.zombieplague2.registry.ZpItems.TRAP_GRENADE.get()) {
            this.level().explode(this, this.getX(), this.getY() + 1.0D, this.getZ(), 3.0F, false,
                    Level.ExplosionInteraction.NONE);
            this.discard();
        } else if (stack.hasTag() && stack.getTag().getCompound("zombieplague2").getByte("poisonous") == 1) {
            this.addEffect(new net.minecraft.world.effect.MobEffectInstance(
                    net.minecraft.world.effect.MobEffects.WITHER, 1200, 2));
        }
        if (stack.isDamageableItem()) {
            stack.hurtAndBreak(1, this, ignored -> { });
        } else {
            stack.shrink(1);
        }
        return stack.isEmpty() ? ItemStack.EMPTY : result;
    }

    // ---- 1.7.10 AZombieBase.lootItem (zombiesCanPickItems): food and better gear ----

    protected void lootItem() {
        List<net.minecraft.world.entity.item.ItemEntity> near = this.level().getEntitiesOfClass(
                net.minecraft.world.entity.item.ItemEntity.class, this.getBoundingBox().inflate(1.5D, 2.0D, 1.5D));
        if (this.tickCount % 20 == 0 && this.random.nextBoolean()) {
            for (net.minecraft.world.entity.item.ItemEntity itemEntity : this.level().getEntitiesOfClass(
                    net.minecraft.world.entity.item.ItemEntity.class, this.getBoundingBox().inflate(4.5D, 2.0D, 4.5D))) {
                if (!itemEntity.hasPickUpDelay() && this.canEatItem(itemEntity.getItem())
                        && this.canPickUpFood(itemEntity.getItem()) && this.getTarget() == null
                        && this.hasLineOfSight(itemEntity)) {
                    this.getNavigation().moveTo(itemEntity, 1.0D);
                }
            }
        }
        for (net.minecraft.world.entity.item.ItemEntity itemEntity : near) {
            if (itemEntity.isRemoved() || itemEntity.hasPickUpDelay() || !this.hasLineOfSight(itemEntity)) {
                continue;
            }
            ItemStack itemstack = itemEntity.getItem();
            if (itemstack.isEmpty()) {
                continue;
            }
            net.minecraft.world.entity.EquipmentSlot slot =
                    net.minecraft.world.entity.LivingEntity.getEquipmentSlotForItem(itemstack);
            ItemStack current = this.getItemBySlot(slot);
            boolean take = false;
            if (slot == net.minecraft.world.entity.EquipmentSlot.MAINHAND) {
                if (current.isEmpty()) {
                    take = true;
                } else if (this.isHoldingFood()) {
                    if (this.canPickUpFood(itemstack)) {
                        int total = current.getCount() + itemstack.getCount();
                        if (total <= current.getMaxStackSize()) {
                            current.grow(itemstack.getCount());
                            itemEntity.discard();
                        } else {
                            int add = current.getMaxStackSize() - current.getCount();
                            current.grow(add);
                            itemstack.shrink(add);
                        }
                    }
                } else if (!this.canEatItem(itemstack) && this.canPickUpTools()) {
                    take = this.isBetterSlotItem(itemstack, current);
                }
            } else if (current.isEmpty()) {
                take = true;
            } else if (current.getItem() instanceof net.minecraft.world.item.ArmorItem curArmor
                    && itemstack.getItem() instanceof net.minecraft.world.item.ArmorItem newArmor) {
                if (curArmor.getDefense() != newArmor.getDefense()) {
                    take = newArmor.getDefense() > curArmor.getDefense();
                } else {
                    take = itemstack.getDamageValue() > current.getDamageValue()
                            || (itemstack.hasTag() && !current.hasTag());
                }
            }
            if (take) {
                this.setItemSlot(slot, itemstack.copy());
                this.canUnSpawn = true;
                itemEntity.discard();
            }
        }
    }

    protected boolean canPickUpTools() {
        return true;
    }

    /** 1.7.10 comparison in lootItem slot 0: better sword (attack damage, then damage), better tool, else no. */
    private boolean isBetterSlotItem(ItemStack candidate, ItemStack current) {
        if (candidate.getItem() instanceof net.minecraft.world.item.SwordItem) {
            if (!(current.getItem() instanceof net.minecraft.world.item.SwordItem)) {
                return true;
            }
            double a = attackDamage(candidate);
            double b = attackDamage(current);
            if (a != b) {
                return a > b;
            }
            return candidate.getDamageValue() > current.getDamageValue()
                    || (candidate.hasTag() && !current.hasTag());
        }
        if (candidate.getItem() instanceof net.minecraft.world.item.DiggerItem) {
            if (!(current.getItem() instanceof net.minecraft.world.item.DiggerItem)) {
                return true;
            }
            BlockState test = current.getItem() instanceof net.minecraft.world.item.ShovelItem
                    ? net.minecraft.world.level.block.Blocks.DIRT.defaultBlockState()
                    : (current.getItem() instanceof net.minecraft.world.item.AxeItem
                    ? net.minecraft.world.level.block.Blocks.OAK_PLANKS.defaultBlockState()
                    : net.minecraft.world.level.block.Blocks.STONE.defaultBlockState());
            float a = candidate.getDestroySpeed(test);
            float b = current.getDestroySpeed(test);
            if (a != b) {
                return a > b;
            }
            return candidate.getDamageValue() > current.getDamageValue()
                    || (candidate.hasTag() && !current.hasTag());
        }
        return false;
    }

    private static double attackDamage(ItemStack stack) {
        double sum = 0.0D;
        for (net.minecraft.world.entity.ai.attributes.AttributeModifier modifier
                : stack.getAttributeModifiers(net.minecraft.world.entity.EquipmentSlot.MAINHAND)
                .get(net.minecraft.world.entity.ai.attributes.Attributes.ATTACK_DAMAGE)) {
            sum += modifier.getAmount();
        }
        return sum;
    }
}
