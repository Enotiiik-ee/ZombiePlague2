package ru.bouh.zombieplague2.player;

import java.util.HashMap;
import java.util.LinkedList;
import java.util.Map;
import java.util.UUID;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;

/**
 * 1.7.10 ru.BouH_.entity.ieep.PlayerMiscData (IExtendedEntityProperties "Miscellaneous").
 * Runtime data the guns use: isLying (bipod / prone recoil), gun inaccuracy and its timer
 * (AGunBase 292..296, 620, 913..921, GunLivingEvent, Tracer 357), player loudness (AI target
 * hunting), ping (sniper rifles). Kill/death counters feed the client HUD (stage H).
 * In 1.7.10 counters were saved under the NBT compound "Miscellaneous" (playersKilled,
 * zombiesKilled, playerDeaths, bloodInitializedId, minLvl, skill_prof); the port keeps the same
 * keys inside Forge's player persistent data. The SkillProgressProfiler field is deferred to the
 * skills stage (H); PacketMiscInfo/packet() (client HUD sync) also arrive with stage H.
 */
public final class PlayerMiscData {
    private static final String ROOT = "Miscellaneous";
    /** 1.7.10 PlayerMiscData.AABBHistory: last 20 hitboxes for ping-compensated hit scans (Tracer.getNewAABB). */
    private static final int AABB_HISTORY_SIZE = 20;
    /** Wrapper objects are created per call, so the history lives in a static map keyed by player UUID. */
    private static final Map<UUID, LinkedList<AABB>> AABB_HISTORIES = new HashMap<>();
    private final Player player;

    private PlayerMiscData(Player player) {
        this.player = player;
    }

    /** 1.7.10 updateAABBHistory: addFirst(player.boundingBox), keep the newest 20. */
    public void updateAABBHistory() {
        LinkedList<AABB> history = AABB_HISTORIES.computeIfAbsent(this.player.getUUID(), id -> new LinkedList<>());
        history.addFirst(this.player.getBoundingBox());
        if (history.size() > AABB_HISTORY_SIZE) {
            history.remove(AABB_HISTORY_SIZE);
        }
    }

    public LinkedList<AABB> getAABBHistory() {
        return AABB_HISTORIES.computeIfAbsent(this.player.getUUID(), id -> new LinkedList<>());
    }

    public static PlayerMiscData getPlayerData(Player player) {
        return new PlayerMiscData(player);
    }

    /** 1.7.10 PlayerMiscData NBT compound ("Miscellaneous"): skill progress lives here too. */
    public CompoundTag tag() {
        CompoundTag data = this.player.getPersistentData();
        if (!data.contains(ROOT, 10)) {
            data.put(ROOT, new CompoundTag());
        }
        return data.getCompound(ROOT);
    }

    /** 1.7.10 getSkillProgressProfiler(): per-skill progress bars stored in the Miscellaneous compound. */
    public ru.bouh.zombieplague2.player.skills.SkillProgressProfiler getSkillProgressProfiler() {
        return new ru.bouh.zombieplague2.player.skills.SkillProgressProfiler(this.player);
    }

    // --- lying (input/network stage H, but bipod and AGunBase read it in stage E) ---

    public boolean isLying() {
        return this.tag().getBoolean("isLying");
    }

    public void setLying(boolean lying) {
        this.tag().putBoolean("isLying", lying);
    }

    // --- gun inaccuracy (AGunBase adds on shooting, GunLivingEvent decays it) ---

    public float getGunInaccuracy() {
        return this.tag().getFloat("gunInaccuracy");
    }

    public void setGunInaccuracy(float gunInaccuracy) {
        this.tag().putFloat("gunInaccuracy", gunInaccuracy);
    }

    public float getGunInaccuracyTimer() {
        return this.tag().getFloat("gunInaccuracyTimer");
    }

    public void setGunInaccuracyTimer(float gunInaccuracyTimer) {
        this.tag().putFloat("gunInaccuracyTimer", gunInaccuracyTimer);
    }

    // --- loudness (AISpecialFindTarget) ---

    public void addPlayerLoudness(int loud) {
        this.tag().putInt("playerLoudness", Math.min(this.tag().getInt("playerLoudness") + loud, 48));
    }

    public int getPlayerLoudness() {
        return this.tag().getInt("playerLoudness");
    }

    // --- ping (sniper rifles account for it in shot spread) ---

    public int getPing() {
        return this.tag().getInt("ping");
    }

    public void setPing(int ping) {
        this.tag().putInt("ping", Math.max(ping, 0));
    }

    // --- pick-up-on-F client setting (packet stage H) ---

    public boolean isPickUpOnF() {
        return this.tag().getBoolean("pickUpOnF");
    }

    public void setPickUpOnF(boolean pickUpOnF) {
        this.tag().putBoolean("pickUpOnF", pickUpOnF);
    }

    // --- counters (HUD / negative level, stage H) ---

    public int getPlayersKilled() {
        return this.tag().getInt("playersKilled");
    }

    public void setPlayersKilled(int playersKilled) {
        this.tag().putInt("playersKilled", playersKilled);
    }

    public int getZombiesKilled() {
        return this.tag().getInt("zombiesKilled");
    }

    public void setZombiesKilled(int zombiesKilled) {
        this.tag().putInt("zombiesKilled", zombiesKilled);
    }

    public int getPlayerDeaths() {
        return this.tag().getInt("playerDeaths");
    }

    public void setPlayerDeaths(int playerDeaths) {
        this.tag().putInt("playerDeaths", playerDeaths);
    }

    public int getMinLvl() {
        return this.tag().getInt("minLvl");
    }

    public void setMinLvl(int minLvl) {
        this.tag().putInt("minLvl", minLvl);
    }

    public int getBloodInitializedId() {
        return this.tag().getInt("bloodInitializedId");
    }

    public void setBloodInitializedId(int bloodInitializedId) {
        this.tag().putInt("bloodInitializedId", bloodInitializedId);
    }

    public void clearBloodInitializedId() {
        this.tag().putInt("bloodInitializedId", -1);
    }

    /**
     * 1.7.10 sends PacketMiscInfo to the owning client; the HUD arrives in stage H.
     * Null checks must stay null-tolerant because AABBHistory/blood logic is stage H.
     */
    public void packet() {
    }
}
