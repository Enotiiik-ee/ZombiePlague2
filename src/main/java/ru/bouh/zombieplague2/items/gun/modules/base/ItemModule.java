package ru.bouh.zombieplague2.items.gun.modules.base;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javax.annotation.Nullable;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

/**
 * 1.7.10 ItemModule: base for weapon modules (scopes, suppressors, foregrips...).
 * Modifiers are additive percentages applied by AGunBase via collect*Module*.
 */
public class ItemModule extends Item {
    private static final Map<Integer, ItemModule> modMap = new HashMap<>();
    public static int globalModId;
    protected final int id;
    protected final EnumModule enumModule;
    public float recoilVerticalModifier;
    public float recoilHorizontalModifier;
    public float inaccuracyModifier;
    public float damageModifier;
    public float distanceModifier;
    public float stabilityModifier;

    protected ItemModule(String name, int id, EnumModule enumModule) {
        super(new Item.Properties().stacksTo(1));
        this.id = id;
        this.enumModule = enumModule;
        modMap.put(this.id, this);
    }

    protected ItemModule(String name, EnumModule enumModule) {
        this(name, globalModId++, enumModule);
    }

    @Nullable
    public static ItemModule getModById(int id) {
        return modMap.get(id);
    }

    public int getId() {
        return id;
    }

    public EnumModule getEnumModule() {
        return enumModule;
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        if (distanceModifier != 0.0F) {
            tooltip.add(Component.literal(ChatFormatting.GRAY + getPercentage(distanceModifier)
                    + Component.translatable("modifiers.description.distance").getString()));
        }
        if (damageModifier != 0.0F) {
            tooltip.add(Component.literal(ChatFormatting.GRAY + getPercentage(damageModifier)
                    + Component.translatable("modifiers.description.damage").getString()));
        }
        if (recoilVerticalModifier != 0.0F) {
            tooltip.add(Component.literal(ChatFormatting.GRAY + getPercentage(recoilVerticalModifier)
                    + Component.translatable("modifiers.description.recoilVertical").getString()));
        }
        if (recoilHorizontalModifier != 0.0F) {
            tooltip.add(Component.literal(ChatFormatting.GRAY + getPercentage(recoilHorizontalModifier)
                    + Component.translatable("modifiers.description.recoilHorizontal").getString()));
        }
        if (stabilityModifier != 0.0F) {
            tooltip.add(Component.literal(ChatFormatting.GRAY + getPercentage(stabilityModifier)
                    + Component.translatable("modifiers.description.stability").getString()));
        }
        if (inaccuracyModifier != 0.0F) {
            tooltip.add(Component.literal(ChatFormatting.GRAY + getPercentage(inaccuracyModifier)
                    + Component.translatable("modifiers.description.inaccuracy").getString()));
        }
    }

    protected String getPercentage(float f1) {
        return (f1 < 0.0F ? "" : "+") + (int) (f1 * 100.0F) + "% ";
    }

    public void setDamageModifier(float damageModifier) {
        this.damageModifier = damageModifier;
    }

    public void setDistanceModifier(float distanceModifier) {
        this.distanceModifier = distanceModifier;
    }

    public void setInaccuracyModifier(float inaccuracyModifier) {
        this.inaccuracyModifier = inaccuracyModifier;
    }

    public void setStabilityModifier(float stabilityModifier) {
        this.stabilityModifier = stabilityModifier;
    }

    public void setRecoilVerticalModifier(float recoilVerticalModifier) {
        this.recoilVerticalModifier = recoilVerticalModifier;
    }

    public void setRecoilHorizontalModifier(float recoilHorizontalModifier) {
        this.recoilHorizontalModifier = recoilHorizontalModifier;
    }

    public float getModifiedVerticalRecoil(Player player, boolean inZoom) {
        return recoilVerticalModifier;
    }

    public float getModifiedHorizontalRecoil(Player player, boolean inZoom) {
        return recoilHorizontalModifier;
    }

    public float getModifiedInaccuracy(Player player, boolean inZoom) {
        return inaccuracyModifier;
    }

    public float getModifiedDamage(Player player, boolean inZoom) {
        return damageModifier;
    }

    public float getModifiedDistance(Player player, boolean inZoom) {
        return distanceModifier;
    }

    public float getModifiedStability(Player player, boolean inZoom) {
        return stabilityModifier;
    }
}
