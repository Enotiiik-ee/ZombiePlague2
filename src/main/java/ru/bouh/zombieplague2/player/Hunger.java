package ru.bouh.zombieplague2.player;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.GameRules;
import ru.bouh.zombieplague2.medicine.ZpPotions;

/**
 * 1.7.10 ru.BouH_.entity.ieep.Hunger (IExtendedEntityProperties "Hunger").
 * Hunger 0..100 (the custom HUD replaces the vanilla bar), saturation 0..5, exhaustion 0..50.
 * In 1.7.10 the state was saved in the player NBT under the compound "Hunger" with keys
 * prevHunger, hunger, hungerTime, hungerSaturationLevel, hungerExhaustionLevel; the port keeps
 * the same keys inside Forge's player persistent data.
 * 1.7.10 PacketHunger (client HUD sync) is ported with the custom HUD (stage H).
 * ConfigZp.hungerExhaustionMultiplier default is 1.0F.
 */
public final class Hunger {
    private static final String ROOT = "Hunger";
    private final Player player;

    private Hunger(Player player) {
        this.player = player;
    }

    public static Hunger getHunger(Player player) {
        return new Hunger(player);
    }

    private CompoundTag tag() {
        CompoundTag data = this.player.getPersistentData();
        if (!data.contains(ROOT, 10)) {
            CompoundTag props = new CompoundTag();
            props.putInt("hunger", 80);
            props.putFloat("hungerSaturationLevel", 5.0F);
            data.put(ROOT, props);
        }
        return data.getCompound(ROOT);
    }

    public void addHunger(int amount, float mod, boolean nauseaAffected) {
        CompoundTag tag = this.tag();
        int i1 = tag.getInt("hunger") + amount;
        tag.putInt("hunger", Math.min(i1, 100));
        tag.putFloat("hungerSaturationLevel", Math.min(tag.getFloat("hungerSaturationLevel") + amount * mod, 5.0F));
        if (nauseaAffected && i1 > 100) {
            CompoundTag data = this.player.getPersistentData();
            data.putInt("nausea", data.getInt("nausea") + (i1 - 100));
        }
        this.packet();
    }

    public void removeHunger(int amount) {
        CompoundTag tag = this.tag();
        tag.putInt("hunger", Math.max(0, Math.min(100, tag.getInt("hunger") - amount)));
        tag.putFloat("hungerSaturationLevel", 0.0F);
        this.packet();
    }

    public void onUpdate() {
        CompoundTag tag = this.tag();
        Difficulty difficulty = this.player.level().getDifficulty();
        tag.putInt("prevHunger", tag.getInt("hunger"));
        int threshold = difficulty == Difficulty.EASY ? 40 : (difficulty == Difficulty.NORMAL ? 50 : 60);
        float f1 = difficulty == Difficulty.EASY ? 1.1F : (difficulty == Difficulty.NORMAL ? 1.0F : 0.9F);
        if (tag.getFloat("hungerExhaustionLevel") > f1) {
            tag.putFloat("hungerExhaustionLevel", tag.getFloat("hungerExhaustionLevel") - f1);
            if (tag.getFloat("hungerSaturationLevel") > 0.0F) {
                tag.putFloat("hungerSaturationLevel", Math.max(tag.getFloat("hungerSaturationLevel") - f1, 0.0F));
            } else if (difficulty != Difficulty.PEACEFUL) {
                this.removeHunger(1);
            }
        }
        if (this.player.hurtTime > 0) {
            tag.putInt("hungerTime", 0);
        }
        if (this.player.level().getGameRules().getBoolean(GameRules.RULE_NATURAL_REGENERATION)
                && tag.getInt("hunger") > threshold
                && this.player.isHurt()
                && !this.player.hasEffect(ZpPotions.byLegacyId(28))) {
            tag.putInt("hungerTime", tag.getInt("hungerTime") + 1);
            if (tag.getInt("hungerTime") >= 100) {
                this.player.heal(1.0F);
                this.addExhaustion(1.0F);
                tag.putInt("hungerTime", 0);
            }
        } else if (tag.getInt("hunger") <= 0) {
            tag.putInt("hungerTime", tag.getInt("hungerTime") + 1);
            if (tag.getInt("hungerTime") >= 100) {
                if (difficulty == Difficulty.HARD || this.player.getHealth() > 1.0F) {
                    this.player.hurt(this.player.damageSources().starve(), 1.0F);
                }
                tag.putInt("hungerTime", 0);
            }
        } else {
            tag.putInt("hungerTime", 0);
        }
    }

    public void addExhaustion(float amount) {
        CompoundTag tag = this.tag();
        // * ConfigZp.hungerExhaustionMultiplier (default 1.0F)
        tag.putFloat("hungerExhaustionLevel", Math.min(tag.getFloat("hungerExhaustionLevel") + amount, 50.0F));
    }

    public void setExhaustion(float value) {
        this.tag().putFloat("hungerExhaustionLevel", value);
    }

    public void setSaturation(float value) {
        this.tag().putFloat("hungerSaturationLevel", value);
    }

    public int getHunger() {
        return this.tag().getInt("hunger");
    }

    public void setHunger(int hunger) {
        this.tag().putInt("hunger", hunger);
    }

    public int getPrevHunger() {
        return this.tag().getInt("prevHunger");
    }

    public void setPrevHunger(int prevHunger) {
        this.tag().putInt("prevHunger", prevHunger);
    }

    /** 1.7.10 sends PacketHunger to the owning client; the custom HUD arrives in stage H. */
    public void packet() {
    }
}
