package ru.bouh.zombieplague2.food;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.Level;
import ru.bouh.zombieplague2.player.Hunger;
import ru.bouh.zombieplague2.player.Thirst;

/**
 * 1.7.10 ru.BouH_.items.food.FoodZp extends ItemFood(amount, saturation, isWolfFood).
 * nutrition/saturation map to FoodProperties; isWolfFood maps to FoodProperties.meat().
 * DRINK uses the drink animation and fills Thirst, FOOD fills Hunger.
 * The createPoisonRecipe flag only registered PoisonousFoodRecipe recipes (stage G).
 * On finish (server side): consume one item, play random.burp (0.5, 0.9 + rnd * 0.1), add hunger/thirst.
 */
public abstract class FoodZp extends Item {
    public enum FoodType {
        DRINK, FOOD
    }

    private final FoodType foodType;
    private final int amount;
    private final float saturation;

    protected FoodZp(Properties properties, int amount, float saturation, boolean wolfFood, FoodType foodType) {
        super(withFood(properties, amount, saturation, wolfFood));
        this.foodType = foodType;
        this.amount = amount;
        this.saturation = saturation;
    }

    private static Properties withFood(Properties properties, int amount, float saturation, boolean wolfFood) {
        FoodProperties.Builder builder = new FoodProperties.Builder().nutrition(amount).saturationMod(saturation);
        // 1.7.10 EntityPlayer.canEat: allowEdit (true in regular survival) || alwaysEdible || needFood;
        // 1.20.1 Player.canEat no longer has the allowEdit term, so mod food must be always edible.
        builder.alwaysEat();
        if (wolfFood) {
            builder.meat();
        }
        return properties.food(builder.build());
    }

    public FoodType getFoodType() {
        return this.foodType;
    }

    protected int amount() {
        return this.amount;
    }

    protected float saturation() {
        return this.saturation;
    }

    protected static void burp(Level level, Player player) {
        level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.PLAYER_BURP,
                SoundSource.PLAYERS, 0.5F, 0.9F + level.random.nextFloat() * 0.1F);
    }

    protected static void addNausea(Player player, int amount) {
        CompoundTag data = player.getPersistentData();
        data.putInt("nausea", data.getInt("nausea") + amount);
    }

    protected static void addRadiation(Player player, int amount) {
        CompoundTag data = player.getPersistentData();
        data.putInt("radiation", data.getInt("radiation") + amount);
    }

    @Override
    public UseAnim getUseAnimation(ItemStack stack) {
        return this.getFoodType() == FoodType.DRINK ? UseAnim.DRINK : UseAnim.EAT;
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity livingEntity) {
        if (livingEntity instanceof Player player && !level.isClientSide) {
            stack.shrink(1);
            burp(level, player);
            if (this.getUseAnimation(stack) == UseAnim.DRINK) {
                Thirst.getThirst(player).addThirst(this.amount(), this.saturation());
            } else {
                Hunger.getHunger(player).addHunger(this.amount(), this.saturation(), true);
            }
        }
        return stack;
    }
}
