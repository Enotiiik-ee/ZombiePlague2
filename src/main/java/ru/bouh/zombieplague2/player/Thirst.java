package ru.bouh.zombieplague2.player;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.GameRules;
import ru.bouh.zombieplague2.medicine.ZpPotions;

/**
 * 1.7.10 ru.BouH_.entity.ieep.Thirst (IExtendedEntityProperties "Thirst").
 * Thirst 0..100, saturation 0..5, exhaustion 0..50; stored in the player persistent data under
 * the compound "Thirst" with the 1.7.10 keys prevThirst, thirst, thirstTime,
 * thirstSaturationLevel, thirstExhaustionLevel.
 * PacketThirst (client HUD sync) is ported with the custom HUD (stage H).
 * ConfigZp.thirstExhaustionMultiplier default is 1.0F.
 */
public final class Thirst {
    private static final String ROOT = "Thirst";
    private final Player player;

    private Thirst(Player player) {
        this.player = player;
    }

    public static Thirst getThirst(Player player) {
        return new Thirst(player);
    }

    private CompoundTag tag() {
        CompoundTag data = this.player.getPersistentData();
        if (!data.contains(ROOT, 10)) {
            CompoundTag props = new CompoundTag();
            props.putInt("thirst", 80);
            props.putFloat("thirstSaturationLevel", 5.0F);
            data.put(ROOT, props);
        }
        return data.getCompound(ROOT);
    }

    public void addThirst(int amount, float mod) {
        CompoundTag tag = this.tag();
        int i1 = tag.getInt("thirst") + amount;
        tag.putInt("thirst", Math.min(i1, 100));
        tag.putFloat("thirstSaturationLevel", Math.min(tag.getFloat("thirstSaturationLevel") + amount * mod, 5.0F));
        if (i1 > 100) {
            CompoundTag data = this.player.getPersistentData();
            data.putInt("nausea", data.getInt("nausea") + (i1 - 100));
        }
        this.packet();
    }

    public void removeThirst(int amount) {
        CompoundTag tag = this.tag();
        tag.putInt("thirst", Math.max(0, Math.min(100, tag.getInt("thirst") - amount)));
        tag.putFloat("thirstSaturationLevel", 0.0F);
        this.packet();
    }

    public void onUpdate() {
        CompoundTag tag = this.tag();
        Difficulty difficulty = this.player.level().getDifficulty();
        tag.putInt("prevThirst", tag.getInt("thirst"));
        int threshold = difficulty == Difficulty.EASY ? 40 : (difficulty == Difficulty.NORMAL ? 50 : 60);
        float f1 = difficulty == Difficulty.EASY ? 1.1F : (difficulty == Difficulty.NORMAL ? 1.0F : 0.9F);
        if (tag.getFloat("thirstExhaustionLevel") > f1) {
            tag.putFloat("thirstExhaustionLevel", tag.getFloat("thirstExhaustionLevel") - f1);
            if (tag.getFloat("thirstSaturationLevel") > 0.0F) {
                tag.putFloat("thirstSaturationLevel", Math.max(tag.getFloat("thirstSaturationLevel") - f1, 0.0F));
            } else if (difficulty != Difficulty.PEACEFUL) {
                this.removeThirst(1);
            }
        }
        if (this.player.hurtTime > 0) {
            tag.putInt("thirstTime", 0);
        }
        if (this.player.level().getGameRules().getBoolean(GameRules.RULE_NATURAL_REGENERATION)
                && tag.getInt("thirst") > threshold
                && this.player.isHurt()
                && !this.player.hasEffect(ZpPotions.byLegacyId(28))) {
            tag.putInt("thirstTime", tag.getInt("thirstTime") + 1);
            if (tag.getInt("thirstTime") >= 100) {
                this.player.heal(1.0F);
                this.addExhaustion(1.0F);
                tag.putInt("thirstTime", 0);
            }
        } else if (tag.getInt("thirst") <= 0) {
            tag.putInt("thirstTime", tag.getInt("thirstTime") + 1);
            if (tag.getInt("thirstTime") >= 100) {
                if (difficulty == Difficulty.HARD || this.player.getHealth() > 1.0F) {
                    this.player.hurt(this.player.damageSources().starve(), 1.0F);
                }
                tag.putInt("thirstTime", 0);
            }
        } else {
            tag.putInt("thirstTime", 0);
        }
    }

    public void addExhaustion(float amount) {
        // 1.7.10 EntityUtils.isInBlock(player, Blocks.water): standing in water slows thirst loss
        if (this.player.isInWater()) {
            amount *= 0.75F;
        }
        CompoundTag tag = this.tag();
        // * ConfigZp.thirstExhaustionMultiplier (default 1.0F)
        tag.putFloat("thirstExhaustionLevel", Math.min(tag.getFloat("thirstExhaustionLevel") + amount, 50.0F));
    }

    public void setExhaustion(float value) {
        this.tag().putFloat("thirstExhaustionLevel", value);
    }

    public void setSaturation(float value) {
        this.tag().putFloat("thirstSaturationLevel", value);
    }

    public int getThirst() {
        return this.tag().getInt("thirst");
    }

    public void setThirst(int thirst) {
        this.tag().putInt("thirst", thirst);
    }

    public int getPrevThirst() {
        return this.tag().getInt("prevThirst");
    }

    public void setPrevThirst(int prevThirst) {
        this.tag().putInt("prevThirst", prevThirst);
    }

    /** 1.7.10 sends PacketThirst to the owning client; the custom HUD arrives in stage H. */
    public void packet() {
    }
}
