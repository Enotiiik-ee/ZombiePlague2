package ru.bouh.zombieplague2.items.gun.base;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javax.annotation.Nullable;
import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import ru.bouh.zombieplague2.gameplay.ZpGameRules;
import ru.bouh.zombieplague2.items.gun.Shell;
import ru.bouh.zombieplague2.items.gun.ammo.AAmmo;
import ru.bouh.zombieplague2.items.gun.modules.ItemFlashSuppressor;
import ru.bouh.zombieplague2.items.gun.modules.ItemScope;
import ru.bouh.zombieplague2.items.gun.modules.ItemSilencer;
import ru.bouh.zombieplague2.items.gun.modules.base.EnumModule;
import ru.bouh.zombieplague2.items.gun.modules.base.ALauncherModuleBase;
import ru.bouh.zombieplague2.items.gun.modules.base.ItemModule;
import ru.bouh.zombieplague2.items.gun.modules.base.ModuleInfo;
import ru.bouh.zombieplague2.moving.MovingUtils;
import ru.bouh.zombieplague2.network.GunMessages;
import ru.bouh.zombieplague2.network.ZpNetwork;
import ru.bouh.zombieplague2.player.PlayerMiscData;
import ru.bouh.zombieplague2.player.skills.Skill;
import ru.bouh.zombieplague2.player.skills.SkillPoints;
import ru.bouh.zombieplague2.registry.ZpItems;
import ru.bouh.zombieplague2.utils.SoundUtils;

/**
 * 1.7.10 ru.BouH_.items.gun.base.AGunBase: common base of every firearm.
 * Ported here: NBT layout ("zombieplague2" compound: scope/barrel/underbarrel ids, fireMode,
 * ammo, reserveShots, isJammed, isEquipped, shootCount, metaAmmo), fire-mode switching, reload
 * bookkeeping (cdReload/cdShoot/cdFlash/isReloading/isUnReloading in the player's ForgeData, same
 * keys as 1.7.10 EntityPlayer.getEntityData()), the server shot/reload/jam/durability flow and the
 * module modifier math.
 *
 * Deferred to the following subbatches (1.7.10 references are left at the call sites):
 *  - client renderer/FX: GunItemRender, particles (shell/smoke/spark), client sounds
 *    (shootPacket/reloadPacket/gunFX/sparksFX/gunShellFX/gunSmokeFX/addRecoil/playShutterAnim,
 *    isPlayerInOpticScope, playShootSound/playReloadSound);
 *  - network packets: PacketShooting, PacketReloading, PacketReloadFinishC, PacketResetGun;
 *  - launcher underbarrel modules m203/gp25 (ALauncherModuleBase, stage F), so LAUNCHER mode is
 *    never offered and its branches are inert;
 *  - recipes: smelting to 9 scrap_material (0.25 XP), WeaponRepairRecipe/LubricantGunRecipe (JSON
 *    recipes in stage G), creative tab weap (registered with ZpGuns);
 *  - achievements (AchievementManager, stage H) and custom gamerules (WorldManager, stage H,
 *    defaults in ZpGameRules) and recoil*Modifier's GunItemRender.isInScope() client state.
 */
public abstract class AGunBase extends Item {
    protected final Map<Integer, ModuleInfo> supportedModsMap = new HashMap<>();
    protected final List<EnumModule> supportedModifiers = new ArrayList<>();
    protected final int ammo;
    protected final int cdReload;
    protected final int cdShoot;
    protected final int damage;
    protected final int effectiveDistance;
    protected final float recoilVertical;
    protected final float recoilHorizontal;
    protected final float inaccuracy;
    protected final float inaccuracyInAim;
    protected final float jamChanceMultiplier;
    protected final Shell shell;
    protected final boolean shouldDropShell;
    protected final boolean isAutomatic;
    protected final AAmmo ammoItem;
    protected final String shootSound;
    protected final String reloadSound;
    protected final String weaponName;
    private final int maxDistance;
    private final float shootVolume;
    private final float addInaccuracyStep;
    private final float maxAddInaccuracy;
    public List<ItemModule> scopeListToRender = new ArrayList<>();
    public List<ItemModule> barrelListToRender = new ArrayList<>();
    public List<ItemModule> underBarrelListToRender = new ArrayList<>();
    protected boolean hasShutterAnim;
    protected String shutterSound;
    protected GunType renderType;
    protected boolean isMuzzleFlashDisabled;
    protected boolean triggerShell;

    protected AGunBase(
            Properties properties,
            String weaponName,
            String shootSound,
            String reloadSound,
            GunType renderType,
            int ammo,
            int cdReload,
            int damage,
            int cdShoot,
            int maxDistance,
            int effectiveDistance,
            float recoilVertical,
            float recoilHorizontal,
            float inaccuracy,
            float inaccuracyInAim,
            float addInaccuracyStep,
            float maxAddInaccuracy,
            float jamChanceMultiplier,
            boolean shouldDropShell,
            boolean isAutomatic,
            AAmmo ammoItem
    ) {
        // 1.20.1: durability(n) already sets maxStackSize=1; stacksTo(1) after durability throws
        // "Unable to have damage AND stack". Every gun in ZpGuns passes .durability(...).
        super(properties);
        // 1.7.10 registered the item renderer here (client subbatch), smelting to 9 scrap_material
        // (0.25 XP) and WeaponRepairRecipe/LubricantGunRecipe (data-driven JSON in stage G).
        this.weaponName = weaponName;
        this.shootSound = shootSound;
        this.reloadSound = reloadSound;
        this.renderType = renderType;
        this.ammo = ammo;
        this.cdReload = cdReload;
        this.jamChanceMultiplier = jamChanceMultiplier;
        this.damage = damage;
        this.cdShoot = cdShoot;
        this.effectiveDistance = effectiveDistance;
        this.maxDistance = maxDistance;
        this.recoilVertical = recoilVertical;
        this.recoilHorizontal = recoilHorizontal;
        this.inaccuracy = inaccuracy;
        this.inaccuracyInAim = inaccuracyInAim;
        this.addInaccuracyStep = addInaccuracyStep;
        this.maxAddInaccuracy = maxAddInaccuracy;
        this.shell = ammoItem.getShell();
        this.shouldDropShell = shouldDropShell;
        this.ammoItem = ammoItem;
        this.shootVolume = ammoItem.getVolume();
        this.isAutomatic = isAutomatic;
    }

    /** The "zombieplague2" compound of the stack, created if missing. */
    public static CompoundTag getGunTag(ItemStack stack) {
        CompoundTag root = stack.getOrCreateTag();
        if (!root.contains("zombieplague2", Tag.TAG_COMPOUND)) {
            root.put("zombieplague2", new CompoundTag());
        }
        return root.getCompound("zombieplague2");
    }

    /** 1.7.10 InventoryPlayer.hasItem(Item): main inventory (36 slots) only. */
    public boolean hasItem(Player player, Item item) {
        for (ItemStack stack : player.getInventory().items) {
            if (!stack.isEmpty() && stack.getItem() == item) {
                return true;
            }
        }
        return false;
    }

    /** 1.7.10 InventoryPlayer.consumeInventoryItem(Item): removes one matching item, returns whether it existed. */
    public boolean consumeInventoryItem(Player player, Item item) {
        List<ItemStack> items = player.getInventory().items;
        for (int i = 0; i < items.size(); i++) {
            ItemStack stack = items.get(i);
            if (!stack.isEmpty() && stack.getItem() == item) {
                stack.shrink(1);
                if (stack.isEmpty()) {
                    items.set(i, ItemStack.EMPTY);
                }
                return true;
            }
        }
        return false;
    }

    /** 1.7.10 SkillManager.instance.getSkillPoints(gunSmith, player). */
    protected static int getGunSmithPoints(Player player) {
        return ru.bouh.zombieplague2.player.skills.SkillManager.instance.getSkillPoints(
                ru.bouh.zombieplague2.player.skills.SkillManager.instance.gunSmith, player);
    }

    public static void resetPartiallyGun(Player player) {
        if (!player.level().isClientSide && player instanceof net.minecraft.server.level.ServerPlayer serverPlayer) {
            // 1.7.10 broadcasts PacketResetGun to all players within 256 blocks.
            GunMessages.broadcastReset(serverPlayer);
        }
        CompoundTag data = player.getPersistentData();
        data.putBoolean("isReloading", false);
        data.putBoolean("isUnReloading", false);
        data.putBoolean("interruptReloading", false);
        data.putInt("cdReload", 0);
        data.putInt("cdShoot", 0);
        data.putInt("cdUse", player.level().isClientSide && player.isLocalPlayer() ? 6 : 5);
        data.putInt("cdFlash", 0);
    }

    protected void addRepair() {
        // 1.7.10 WeaponRepairRecipe.addRepairRecipe / LubricantGunRecipe.addRepairRecipe: stage G.
    }

    public Item repairItem() {
        return ZpItems.REPAIR.get();
    }

    /**
     * 1.7.10 shootPacket (client): auto reload (Main.settingsZp.autoReload) when the
     * magazine is empty, otherwise send PacketShooting and replay the shot locally for FX.
     */
    public void shootPacket(ItemStack stack, Player player) {
        if (this.isReadyToShoot(stack, player)) {
            if (ru.bouh.zombieplague2.options.ZpSettings.autoReload
                    && !getGunTag(stack).getBoolean("isJammed") && !this.canShoot(stack, player)
                    && this.canStartReloading(player, stack, false)) {
                ZpNetwork.CHANNEL.sendToServer(new GunMessages.Reloading(false));
                this.reloadStart(stack, player, false);
                return;
            }
            ZpNetwork.CHANNEL.sendToServer(new GunMessages.Shooting(player.getXRot(), player.getYRot(), isInScope()));
            this.shoot(player, player.getMainHandItem(), player.getYRot(), player.getXRot(), isInScope());
        }
    }

    /** 1.7.10 reloadPacket (client): send PacketReloading and start the reload locally. */
    public void reloadPacket(ItemStack stack, Player player, boolean flag) {
        if (this.canStartReloading(player, stack, flag)) {
            ZpNetwork.CHANNEL.sendToServer(new GunMessages.Reloading(flag));
            this.reloadStart(stack, player, flag);
        }
    }

    /** 1.7.10 playReloadSound (client): reload sound at volume 2.5 with the scaled pitch. */
    public void playReloadSound(Player player) {
        SoundUtils.playClientSound(player, "zombieplague2:" + this.getReloadSound(), 2.5F, this.getScaledPitch(player));
    }

    /** 1.7.10 isPlayerInOpticScope: a scope module with FOV > 0 while looking through the optic. */
    public boolean isPlayerInOpticScope(ItemStack stack) {
        boolean flag = false;
        if (stack != null && !stack.isEmpty()
                && this.getCurrentFireMode(stack) != EnumFireModes.SAFE
                && this.getCurrentFireMode(stack) != EnumFireModes.LAUNCHER
                && isInScope()) {
            ModuleInfo modScope = this.getCurrentModule(stack, EnumModule.SCOPE);
            if (modScope != null && modScope.getMod() instanceof ItemScope itemScope) {
                if (itemScope.getFov() > 0.0F) {
                    flag = true;
                }
            }
        }
        return flag;
    }

    /** 1.7.10 addRecoil (client): camera kick by the recoil modifiers, delegated to the client helper. */
    public void addRecoil(float strengthHorizontal, float strengthVertical) {
        DistExecutor.unsafeRunWhenOn(Dist.CLIENT,
                () -> () -> ru.bouh.zombieplague2.client.ZpClientGunFx.addRecoil(this, strengthHorizontal, strengthVertical));
    }

    /** 1.7.10 playShootSound (client): silenced_s when silenced, far_s for other players. */
    public void playShootSound(ItemStack stack, Player player) {
        float f1 = this.getShootVolume(stack);
        if (this.isSilenced(stack)) {
            SoundUtils.playClientSound(player, "zombieplague2:silenced_s", f1,
                    this.getScaledPitch(player) * (8.0F / this.shootVolume));
        } else {
            String snd = this.getShootSound();
            // 1.7.10: mp5 with a launcher underbarrel module plays "mp5_hl_s".
            if (this == ru.bouh.zombieplague2.items.gun.ZpGuns.MP5.get()
                    && this.getCurrentModule(stack, EnumModule.UNDERBARREL) != null
                    && this.getCurrentModule(stack, EnumModule.UNDERBARREL).getMod() instanceof ALauncherModuleBase) {
                snd = "mp5_hl_s";
            }
            SoundUtils.playClientSound(player, "zombieplague2:" + snd, f1, this.getScaledPitch(player));
        }
        SoundUtils.playFarShoot(player, f1, this.getScaledPitch(player));
    }

    /** 1.7.10 gunFX (client branch of shoot): sparks on a worn gun, muzzle smoke, shell and muzzle flash. */
    public void gunFX(ItemStack stack, Player player, boolean dropShell) {
        if (stack.hasTag() && getGunTag(stack).getInt("reserveShots") == 0) {
            this.sparksFX(player, stack);
        }
        if (!this.disableSmoke(player.getMainHandItem())) {
            this.gunSmokeFX(player, stack);
        }
        if (dropShell) {
            if (player.isLocalPlayer() && this.hasShutterAnim) {
                if (getGunTag(stack).getInt("ammo") > 0) {
                    this.triggerShell = true;
                }
            } else {
                this.gunShellFX(player, stack);
            }
        }
        if (player.isLocalPlayer()) {
            DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> ru.bouh.zombieplague2.client.ZpClientGunFx.localMuzzleFlash());
        }
    }

    /** 1.7.10 sparksFX: sparks from the muzzle when the weapon is worn (client). */
    public void sparksFX(Player player, ItemStack stack) {
        DistExecutor.unsafeRunWhenOn(Dist.CLIENT,
                () -> () -> ru.bouh.zombieplague2.client.ZpClientGunFx.sparksFx(this, player, stack));
    }

    /** 1.7.10 gunSmokeFX: delegates to the ammo type's generateSmoke. */
    public void gunSmokeFX(Player player, ItemStack stack) {
        this.ammoItem.generateSmoke(player, stack, this, this.particleSmokeCount());
    }

    /** 1.7.10 gunShellFX: ejects a casing particle (client). */
    public void gunShellFX(Player player, ItemStack stack) {
        DistExecutor.unsafeRunWhenOn(Dist.CLIENT,
                () -> () -> ru.bouh.zombieplague2.client.ZpClientGunFx.gunShellFx(this, player, stack));
    }

    /** 1.7.10 playShutterAnim: shutter sound, ejected shell and the renderer shutter animation. */
    protected void playShutterAnim(Player player, ItemStack stack) {
        SoundUtils.playClientSound(player, "zombieplague2:" + this.shutterSound, 1.5F, 1.0F);
        this.triggerShell = false;
        this.gunShellFX(player, stack);
        DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> ru.bouh.zombieplague2.client.ZpGunRenderState.addShutterAnimation());
    }

    /** 1.7.10: current UNDERBARREL module when it is a launcher (m203 / gp25). */
    @Nullable
    private ALauncherModuleBase launcherModule(ItemStack stack) {
        ModuleInfo info = this.getCurrentModule(stack, EnumModule.UNDERBARREL);
        return info != null && info.getMod() instanceof ALauncherModuleBase launcher ? launcher : null;
    }

    public boolean reload(ItemStack stack, Player player, boolean unReloading) {
        if (this.getCurrentFireMode(stack) == EnumFireModes.LAUNCHER) {
            ALauncherModuleBase launcher = this.launcherModule(stack);
            return launcher != null && launcher.reload(this, stack, player, unReloading);
        }
        return this.makeReload(stack, player, unReloading);
    }

    public void reloadFinish(ItemStack stack, Player player, boolean shouldResetJam) {
        if (!player.level().isClientSide && player instanceof net.minecraft.server.level.ServerPlayer serverPlayer) {
            // 1.7.10 broadcasts PacketReloadFinishC to all around 256.
            GunMessages.broadcastReloadFinish(serverPlayer, stack);
        }
        this.onReloadPost(stack, player);
        resetPartiallyGun(player);
        if (shouldResetJam) {
            getGunTag(stack).putBoolean("isJammed", false);
        }
    }

    public void reloadStart(ItemStack stack, Player player, boolean unReload) {
        this.onReloadPre(stack, player);
        CompoundTag gunTag = getGunTag(stack);
        if (this.getCurrentFireMode(stack) == EnumFireModes.LAUNCHER) {
            ALauncherModuleBase launcher = this.launcherModule(stack);
            if (launcher != null) {
                launcher.playReloadSound(player);
                player.getPersistentData().putInt("cdReload", launcher.getReloadCd());
            }
        } else {
            if (player.level().isClientSide) {
                this.playReloadSound(player);
            }
            player.getPersistentData().putInt("cdReload",
                    gunTag.getBoolean("isJammed") ? Math.max(this.getCdReload(), 40) : this.getCdReload());
        }
        if (unReload) {
            player.getPersistentData().putBoolean("isUnReloading", true);
        } else {
            player.getPersistentData().putBoolean("isReloading", true);
        }
    }

    public void shoot(Player player, ItemStack stack, float rotationPitch, float rotationYaw, boolean scoping) {
        Level level = player.level();
        CompoundTag gunTag = getGunTag(stack);
        if (this.canShoot(stack, player)) {
            this.onShootPre(stack, player);
            if (this.getCurrentFireMode(stack) == EnumFireModes.LAUNCHER) {
                ALauncherModuleBase launcher = this.launcherModule(stack);
                if (launcher != null) {
                    launcher.shoot(this, stack, player, rotationPitch, rotationYaw, scoping);
                    if (!level.isClientSide) {
                        this.damageWeapon(player, stack);
                    }
                    gunTag.putInt("metaAmmo", gunTag.getInt("metaAmmo") - 1);
                }
            } else {
                player.getPersistentData().putInt("cdFlash", 2);
                if (!level.isClientSide) {
                    this.makeShot(player, rotationPitch, rotationYaw, scoping);
                    this.triggerAchievement(player);
                    if (ZpGameRules.canWeaponJam(level)) {
                        if (gunTag.getInt("reserveShots") == 0) {
                            this.damageWeapon(player, stack);
                            double i1 = (double) stack.getDamageValue() / stack.getMaxDamage();
                            if (Math.pow(i1, Math.E / this.jamChanceMultiplier) >= level.random.nextFloat()) {
                                gunTag.putBoolean("isJammed", true);
                            }
                        } else {
                            gunTag.putInt("reserveShots", gunTag.getInt("reserveShots") - 1);
                        }
                    }
                } else {
                    // 1.7.10 client branch: camera recoil, gun FX (smoke/shell/sparks/muzzle flash), shoot sound.
                    if (player.isLocalPlayer()) {
                        this.addRecoil(this.getRecoilHorizontal(), this.getRecoilVertical());
                    }
                    this.gunFX(stack, player, this.shouldDropShell);
                    this.playShootSound(stack, player);
                }
                PlayerMiscData playerMiscData = PlayerMiscData.getPlayerData(player);
                playerMiscData.setGunInaccuracyTimer(Math.max(6 - getGunSmithPoints(player) / 3, 0));
                float f1 = this.maxAddInaccuracy * (1.0F - getGunSmithPoints(player) * 0.03F);
                if (playerMiscData.getGunInaccuracy() < f1) {
                    playerMiscData.setGunInaccuracy(Math.min(playerMiscData.getGunInaccuracy() + this.addInaccuracyStep, f1));
                }
                gunTag.putInt("ammo", gunTag.getInt("ammo") - 1);
                if (!this.hasShutterAnim && this.getCdShoot() < 20 && gunTag.getInt("ammo") == 0) {
                    player.getPersistentData().putInt("cdShoot", Mth.clamp(this.getCdShoot(), 8, 20));
                } else {
                    player.getPersistentData().putInt("cdShoot", this.getCdShoot());
                }
            }
        } else {
            if (level.isClientSide) {
                SoundUtils.playClientSound(player, "zombieplague2:holster", 2.5F, this.getScaledPitch(player));
                if (player.isLocalPlayer()) {
                    DistExecutor.unsafeRunWhenOn(Dist.CLIENT,
                            () -> () -> ru.bouh.zombieplague2.client.ZpGunRenderState.addRecoilAnimation(0.5F));
                }
            }
            player.getPersistentData().putInt("cdShoot", 8);
        }
        this.onShootPost(stack, player);
    }

    @Override
    public void inventoryTick(ItemStack stack, Level level, Entity entityIn, int slotId, boolean isSelected) {
        CompoundTag root = stack.getOrCreateTag();
        if (!root.contains("zombieplague2", Tag.TAG_COMPOUND)) {
            root.put("zombieplague2", new CompoundTag());
        }
        CompoundTag gunInit = root.getCompound("zombieplague2");
        if (!gunInit.contains("fireMode")) {
            gunInit.putInt(EnumModule.SCOPE.toString(), -1);
            gunInit.putInt(EnumModule.BARREL.toString(), -1);
            gunInit.putInt(EnumModule.UNDERBARREL.toString(), -1);
            gunInit.putInt("fireMode", this.getStandardFireMode().getId());
            gunInit.putInt("reserveShots", 0);
        }
        if (entityIn instanceof Player player) {
            if (level.isClientSide) {
                if (isSelected) {
                    if (this.hasShutterAnim && player.getPersistentData().getInt("cdShoot") == this.getCdShoot() * 0.5F
                            && this.triggerShell) {
                        this.playShutterAnim(player, stack);
                    }
                    this.updateSuitableModifiersStack(player);
                } else if (this.triggerShell && getGunTag(stack).getBoolean("isEquipped")) {
                    this.playShutterAnim(player, stack);
                }
            }
            getGunTag(stack).putBoolean("isEquipped", isSelected);
        }
    }

    public void damageWeapon(Player player, ItemStack stack) {
        if (!player.isCreative() && !ZpGameRules.doWeaponUnbreakable(player.level())) {
            CompoundTag gunTag = getGunTag(stack);
            if (gunTag.getInt("shootCount") == 0) {
                stack.hurtAndBreak(1, player, ignored -> {
                });
                if (stack.isEmpty()) {
                    this.clearAllModifiers(player, stack);
                    player.level().playSound(null, player.getX(), player.getY(), player.getZ(),
                            SoundEvents.ITEM_BREAK, SoundSource.PLAYERS, 1.0F,
                            0.6F + player.getRandom().nextFloat() * 0.2F);
                    player.hurt(player.damageSources().generic(), 1.0F);
                    player.setItemSlot(EquipmentSlot.MAINHAND, ItemStack.EMPTY);
                }
                int shootCount = this.getCdShoot() <= 3 ? 2 : 1;
                gunTag.putInt("shootCount", shootCount);
            } else {
                gunTag.putInt("shootCount", gunTag.getInt("shootCount") - 1);
            }
        }
    }

    protected void triggerAchievement(Player entityPlayer) {
        ru.bouh.zombieplague2.achievements.AchievementManager.instance.triggerAchievement(
                ru.bouh.zombieplague2.achievements.AchievementManager.instance.firstShot, entityPlayer);
    }

    public abstract void makeShot(Player player, float rotationPitch, float rotationYaw, boolean scoping);

    public abstract boolean makeReload(ItemStack stack, Player player, boolean unReloading);

    public abstract List<String> weaponDescriptionText(ItemStack stack);

    public float collectModuleInaccuracy(ItemStack stack) {
        float mod = 1.0F;
        if (!this.getAllModules(stack).isEmpty()) {
            for (ModuleInfo modifier : this.getAllModules(stack)) {
                mod += modifier.getMod().inaccuracyModifier;
            }
        }
        return mod;
    }

    public float collectModuleDistance(ItemStack stack) {
        float mod = 1.0F;
        if (!this.getAllModules(stack).isEmpty()) {
            for (ModuleInfo modifier : this.getAllModules(stack)) {
                mod += modifier.getMod().distanceModifier;
            }
        }
        return mod;
    }

    public float collectModuleStability(ItemStack stack) {
        float mod = 1.0F;
        if (!this.getAllModules(stack).isEmpty()) {
            for (ModuleInfo modifier : this.getAllModules(stack)) {
                mod += modifier.getMod().stabilityModifier;
            }
        }
        return mod;
    }

    public float collectModuleHorizontalRecoil(ItemStack stack) {
        float mod = 1.0F;
        if (!this.getAllModules(stack).isEmpty()) {
            for (ModuleInfo modifier : this.getAllModules(stack)) {
                mod += modifier.getMod().recoilHorizontalModifier;
            }
        }
        return mod;
    }

    public float collectModuleVerticalRecoil(ItemStack stack) {
        float mod = 1.0F;
        if (!this.getAllModules(stack).isEmpty()) {
            for (ModuleInfo modifier : this.getAllModules(stack)) {
                mod += modifier.getMod().recoilVerticalModifier;
            }
        }
        return mod;
    }

    public float collectModuleDamage(ItemStack stack) {
        float mod = 1.0F;
        if (!this.getAllModules(stack).isEmpty()) {
            for (ModuleInfo modifier : this.getAllModules(stack)) {
                mod += modifier.getMod().damageModifier;
            }
        }
        return mod;
    }

    public void onShootPre(ItemStack stack, Player player) {
    }

    public void onShootPost(ItemStack stack, Player player) {
    }

    public void onReloadPre(ItemStack stack, Player player) {
    }

    public void onReloadPost(ItemStack stack, Player player) {
    }

    public boolean shouldDropShell(ItemStack stack) {
        return this.shouldDropShell && this.shell != null && !getGunTag(stack).getBoolean("isJammed");
    }

    /** 1.7.10: particleShellPosMultiplier (0.8 for PISTOL, else 0.55). */
    public float particleShellPosMultiplier() {
        return this.renderType == GunType.PISTOL ? 0.8F : 0.55F;
    }

    /** 1.7.10: particleSmokePosMultiplier (1.0 for PISTOL, else 1.25). */
    public float particleSmokePosMultiplier() {
        return this.renderType == GunType.PISTOL ? 1.0F : 1.25F;
    }

    /** 1.7.10: particleSmokeCount = max(damage / 10, 1). */
    public int particleSmokeCount() {
        return Math.max(this.damage / 10, 1);
    }

    public GunType getRenderType() {
        return this.renderType;
    }

    public void setRenderType(GunType type) {
        this.renderType = type;
    }

    public boolean isInReloadingAnim(Player player) {
        return this.isInReloading(player) || this.isInUnReloading(player);
    }

    public boolean isInReloading(Player player) {
        return player.getPersistentData().getBoolean("isReloading");
    }

    public boolean isInUnReloading(Player player) {
        return player.getPersistentData().getBoolean("isUnReloading");
    }

    public void disableMuzzleFlash() {
        this.isMuzzleFlashDisabled = true;
    }

    public boolean disableSmoke(ItemStack stack) {
        ModuleInfo barrel = this.getCurrentModule(stack, EnumModule.BARREL);
        return barrel != null && barrel.getMod() instanceof ItemFlashSuppressor;
    }

    public boolean addTranslateMuzzle1st(Player player, ItemStack stack) {
        boolean flag = this.getCurrentModule(stack, EnumModule.BARREL) != null;
        return !this.isMuzzleFlashDisabled && !this.isSilenced(stack) && !flag;
    }

    public boolean addTranslateMuzzle3d(Player player, ItemStack stack) {
        boolean flag = this.getCurrentModule(stack, EnumModule.BARREL) != null;
        return !this.isMuzzleFlashDisabled && !this.isSilenced(stack) && !flag && !this.isInReloadingAnim(player);
    }

    public boolean isOnLadder(Player player) {
        return this.renderType != GunType.PISTOL2 && this.renderType != GunType.PISTOL
                && player.onClimbable() && !player.onGround();
    }

    public float getScaledPitch(Player player) {
        return !player.isEyeInFluid(FluidTags.WATER) && !player.isEyeInFluid(FluidTags.LAVA)
                ? player.getRandom().nextFloat() * 0.2F + 1.0F : 0.0F;
    }

    public void switchFireMode(ItemStack stack) {
        List<EnumFireModes> available = this.availableFireModes(stack);
        int current = available.indexOf(this.getCurrentFireMode(stack));
        if (current == available.size() - 1) {
            this.setFireMode(stack, EnumFireModes.SAFE);
        } else {
            this.setFireMode(stack, available.get(current + 1));
        }
    }

    public void setFireMode(ItemStack stack, EnumFireModes enumFireModes) {
        getGunTag(stack).putInt("fireMode", enumFireModes.getId());
    }

    public void onModuleRemoved(Player player, ItemStack stack, ItemStack itemModule) {
        if (itemModule.getItem() instanceof ALauncherModuleBase launcher) {
            if (this.getCurrentFireMode(stack) == EnumFireModes.LAUNCHER) {
                this.setFireMode(stack, this.getStandardFireMode());
            }
            CompoundTag gunTag = getGunTag(stack);
            if (gunTag.getInt("metaAmmo") > 0) {
                ItemStack loaded = new ItemStack(launcher.getAmmo(), gunTag.getInt("metaAmmo"));
                if (!player.getInventory().add(loaded)) {
                    // 1.7.10: player.dropItem(item, count, 1.0F).
                    player.drop(new ItemStack(launcher.getAmmo(), gunTag.getInt("metaAmmo")), false, false);
                }
            }
            gunTag.putInt("metaAmmo", 0);
        }
    }

    public boolean canInterruptReloading(Player player, ItemStack stack) {
        return false;
    }

    public void onModuleAdded(Player player, ItemStack stack, ItemStack itemModule) {
    }

    public EnumFireModes getStandardFireMode() {
        return this.isAuto() ? EnumFireModes.AUTO : EnumFireModes.SEMI;
    }

    public EnumFireModes getCurrentFireMode(ItemStack stack) {
        EnumFireModes mode = EnumFireModes.getEnumFireMode(getGunTag(stack).getInt("fireMode"));
        return mode == null ? this.getStandardFireMode() : mode;
    }

    public List<EnumFireModes> availableFireModes(ItemStack stack) {
        List<EnumFireModes> list = new ArrayList<>();
        list.add(EnumFireModes.SAFE);
        list.add(EnumFireModes.SEMI);
        if (this.isAuto()) {
            list.add(EnumFireModes.AUTO);
        }
        ModuleInfo modUnderBarrel = this.getCurrentModule(stack, EnumModule.UNDERBARREL);
        if (modUnderBarrel != null && modUnderBarrel.getMod() instanceof ALauncherModuleBase) {
            list.add(EnumFireModes.LAUNCHER);
        }
        return list;
    }

    public float getShootVolume(ItemStack stack) {
        float volume = Math.min(this.shootVolume, 16.0F);
        if (this.isSilenced(stack)) {
            volume *= 0.2F;
        }
        return volume;
    }

    public boolean isReadyToShoot(ItemStack stack, Player player) {
        return player.getPersistentData().getInt("cdUse") == 0
                && !this.isInReloadingAnim(player)
                && player.getPersistentData().getInt("cdShoot") == 0
                && !this.isOnLadder(player);
    }

    public boolean canShoot(ItemStack stack, Player player) {
        CompoundTag gunTag = getGunTag(stack);
        return this.getCurrentFireMode(stack) == EnumFireModes.LAUNCHER
                ? gunTag.getInt("metaAmmo") > 0
                : !gunTag.getBoolean("isJammed") && gunTag.getInt("ammo") > 0;
    }

    public boolean canActivateCross(ItemStack stack, Player player) {
        return player.getPersistentData().getInt("cdUse") == 0
                && !this.isInReloadingAnim(player)
                && !this.isOnLadder(player)
                && this.getCurrentFireMode(stack) != EnumFireModes.SAFE;
    }

    public boolean canStartReloading(Player player, ItemStack stack, boolean unReload) {
        CompoundTag gunTag = getGunTag(stack);
        if (this.isInReloadingAnim(player) || player.getPersistentData().getInt("cdUse") > 0) {
            return false;
        } else if (this.getCurrentFireMode(stack) == EnumFireModes.LAUNCHER) {
            ALauncherModuleBase launcher = this.launcherModule(stack);
            if (launcher == null) {
                return false;
            }
            return unReload
                    ? gunTag.getInt("metaAmmo") > 0
                    : this.hasItem(player, launcher.getAmmo()) && gunTag.getInt("metaAmmo") < launcher.getMaxAmmo();
        } else if (gunTag.getBoolean("isJammed")) {
            return true;
        } else {
            return unReload
                    ? gunTag.getInt("ammo") > 0
                    : this.hasItem(player, this.getAmmo()) && gunTag.getInt("ammo") < this.getMaxAmmo();
        }
    }

    public void enableShutterAnim(String sound) {
        this.hasShutterAnim = true;
        this.shutterSound = sound;
    }

    public void addModule(ModuleInfo mod) {
        this.getAllSupportedModsMap().put(mod.getMod().getId(), mod);
        if (!this.supportedModifiers.contains(mod.getMod().getEnumModule())) {
            this.supportedModifiers.add(mod.getMod().getEnumModule());
        }
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        if (stack.hasTag() && getGunTag(stack).getInt("reserveShots") > 0) {
            tooltip.add(Component.literal(ChatFormatting.DARK_PURPLE
                    + Component.translatable("weapon.misc.lubricate").getString()));
        }
        tooltip.add(Component.literal(String.format("%s: %s",
                Component.translatable("weapon.gui.desc.ammoType").getString() + ChatFormatting.GRAY,
                new ItemStack(this.getAmmo()).getHoverName().getString())));
        tooltip.add(Component.literal(String.format("%s: %s %s",
                Component.translatable("weapon.gui.desc.magCapacity").getString() + ChatFormatting.GRAY,
                this.getMaxAmmo(),
                Component.translatable("weapon.gui.desc.ammo").getString())));
    }

    public List<ModuleInfo> getAllModules(ItemStack stack) {
        List<ModuleInfo> modifiers = new ArrayList<>();
        ModuleInfo modBarrel = this.getCurrentModule(stack, EnumModule.BARREL);
        ModuleInfo modScope = this.getCurrentModule(stack, EnumModule.SCOPE);
        ModuleInfo modUnderBarrel = this.getCurrentModule(stack, EnumModule.UNDERBARREL);
        if (modBarrel != null) {
            modifiers.add(modBarrel);
        }
        if (modScope != null) {
            modifiers.add(modScope);
        }
        if (modUnderBarrel != null) {
            modifiers.add(modUnderBarrel);
        }
        return modifiers;
    }

    public ModuleInfo getCurrentModule(ItemStack stack, EnumModule enumMod) {
        CompoundTag gunTag = getGunTag(stack);
        if (gunTag.contains(enumMod.toString())) {
            ModuleInfo moduleInfo = this.getAllSupportedModsMap().get(gunTag.getInt(enumMod.toString()));
            return moduleInfo != null && enumMod == moduleInfo.getMod().getEnumModule() ? moduleInfo : null;
        }
        return null;
    }

    public float distanceModifier(Player player, ItemStack stack) {
        float mod = 1.0F;
        if (!this.getAllModules(stack).isEmpty()) {
            for (ModuleInfo modifier : this.getAllModules(stack)) {
                mod += modifier.getMod().getModifiedDistance(player, false);
            }
        }
        return mod;
    }

    public float damageModifier(Player player, ItemStack stack) {
        float mod = 1.0F;
        if (!this.getAllModules(stack).isEmpty()) {
            for (ModuleInfo modifier : this.getAllModules(stack)) {
                mod += modifier.getMod().getModifiedDamage(player, false);
            }
        }
        return mod;
    }

    public float inaccuracyModifier(Player player, ItemStack stack, boolean scoping) {
        float mod = 1.0F;
        float addMod = 1.0F;
        PlayerMiscData playerMiscData = PlayerMiscData.getPlayerData(player);
        if (!this.getAllModules(stack).isEmpty()) {
            for (ModuleInfo modifier : this.getAllModules(stack)) {
                mod += modifier.getMod().getModifiedInaccuracy(player, scoping);
                addMod -= modifier.getMod().getModifiedStability(player, scoping);
            }
        }
        mod += playerMiscData.getGunInaccuracy() * addMod;
        if (MovingUtils.isSwimming(player)) {
            mod = 3.0F;
        } else {
            if (!player.onGround()) {
                mod++;
            }
            if (player.isSprinting()) {
                mod += 0.5F;
            }
            if (playerMiscData.isLying()) {
                mod -= 0.1F;
            } else if (player.isShiftKeyDown()) {
                mod -= 0.05F;
            }
            double f1 = player.getX() - player.xo;
            double f2 = player.getZ() - player.zo;
            mod += Math.sqrt(f1 * f1 + f2 * f2);
        }
        return mod;
    }

    public float recoilHorizontalModifier(Player player, ItemStack stack) {
        float mod = 1.0F;
        if (MovingUtils.isSwimming(player)) {
            mod = 3.0F;
        } else {
            if (!this.getAllModules(stack).isEmpty()) {
                for (ModuleInfo modifier : this.getAllModules(stack)) {
                    mod += modifier.getMod().getModifiedHorizontalRecoil(player, isInScope());
                }
            }
            if (!player.onGround()) {
                mod += 0.3F;
            }
            if (player.isSprinting()) {
                mod += 0.2F;
            }
            if (PlayerMiscData.getPlayerData(player).isLying()) {
                mod -= 0.15F;
            } else if (player.isShiftKeyDown()) {
                mod -= 0.05F;
            }
            if (isInScope()) {
                mod -= 0.1F;
            }
            mod += Math.sqrt(player.getDeltaMovement().x * player.getDeltaMovement().x
                    + player.getDeltaMovement().z * player.getDeltaMovement().z);
        }
        return Math.max(mod, 0.05F);
    }

    public float recoilVerticalModifier(Player player, ItemStack stack) {
        float mod = 1.0F;
        if (MovingUtils.isSwimming(player)) {
            mod = 3.0F;
        } else {
            if (!this.getAllModules(stack).isEmpty()) {
                for (ModuleInfo modifier : this.getAllModules(stack)) {
                    mod += modifier.getMod().getModifiedVerticalRecoil(player, isInScope());
                }
            }
            if (!player.onGround()) {
                mod += 0.3F;
            }
            if (player.isSprinting()) {
                mod += 0.2F;
            }
            if (PlayerMiscData.getPlayerData(player).isLying()) {
                mod -= 0.15F;
            } else if (player.isShiftKeyDown()) {
                mod -= 0.05F;
            }
            if (isInScope()) {
                mod -= 0.1F;
            }
            mod += Math.sqrt(player.getDeltaMovement().x * player.getDeltaMovement().x
                    + player.getDeltaMovement().z * player.getDeltaMovement().z);
        }
        return Math.max(mod, 0.05F);
    }

    /**
     * 1.7.10 reads GunItemRender.instance.isInScope() (scopingProgress >= 25). The renderer state
     * lives in the client-only ZpGunRenderState; DistExecutor keeps that class off a dedicated server.
     */
    protected static boolean isInScope() {
        Boolean flag = DistExecutor.unsafeCallWhenOn(Dist.CLIENT,
                () -> ru.bouh.zombieplague2.client.ZpGunRenderState::isInScope);
        return flag != null && flag;
    }

    public List<ItemModule> getListToRender(EnumModule enumModifier) {
        if (enumModifier == EnumModule.BARREL) {
            return this.barrelListToRender;
        } else if (enumModifier == EnumModule.UNDERBARREL) {
            return this.underBarrelListToRender;
        } else {
            return enumModifier == EnumModule.SCOPE ? this.scopeListToRender : null;
        }
    }

    public Map<Integer, ModuleInfo> getAllSupportedModsMap() {
        return this.supportedModsMap;
    }

    public List<ModuleInfo> getSupportedModsList(EnumModule enumModule) {
        List<ModuleInfo> list = new ArrayList<>();
        for (ModuleInfo modifier : this.getAllSupportedModsMap().values()) {
            if (modifier.getMod().getEnumModule().equals(enumModule)) {
                list.add(modifier);
            }
        }
        return list;
    }

    public List<EnumModule> getSupportedModifiers() {
        return this.supportedModifiers;
    }

    public boolean isSilenced(ItemStack stack) {
        ModuleInfo barrel = this.getCurrentModule(stack, EnumModule.BARREL);
        return barrel != null && barrel.getMod() instanceof ItemSilencer;
    }

    public int getCurrentScopeId(ItemStack stack) {
        return getGunTag(stack).getInt(EnumModule.SCOPE.toString());
    }

    public int getCurrentBarrelId(ItemStack stack) {
        return getGunTag(stack).getInt(EnumModule.BARREL.toString());
    }

    public int getCurrentUnderBarrelId(ItemStack stack) {
        return getGunTag(stack).getInt(EnumModule.UNDERBARREL.toString());
    }

    public void setModifier(ItemStack stack, int id) {
        ItemModule module = ItemModule.getModById(id);
        if (module != null) {
            getGunTag(stack).putInt(module.getEnumModule().toString(), id);
        }
    }

    public void setScope(ItemStack stack, int id) {
        getGunTag(stack).putInt(EnumModule.SCOPE.toString(), id);
    }

    public void setBarrel(ItemStack stack, int id) {
        getGunTag(stack).putInt(EnumModule.BARREL.toString(), id);
    }

    public void setUnderBarrel(ItemStack stack, int id) {
        getGunTag(stack).putInt(EnumModule.UNDERBARREL.toString(), id);
    }

    public void clearAllModifiers(Player player, ItemStack stack) {
        CompoundTag gunTag = getGunTag(stack);
        if (gunTag.getInt(EnumModule.UNDERBARREL.toString()) >= 0) {
            this.clearUnderBarrel(player, stack);
        }
        if (gunTag.getInt(EnumModule.BARREL.toString()) >= 0) {
            this.clearBarrel(player, stack);
        }
        if (gunTag.getInt(EnumModule.SCOPE.toString()) >= 0) {
            this.clearScope(player, stack);
        }
    }

    public void clearModifier(Player player, ItemStack stack, EnumModule enumModifier) {
        if (enumModifier == EnumModule.UNDERBARREL) {
            this.clearUnderBarrel(player, stack);
        } else if (enumModifier == EnumModule.BARREL) {
            this.clearBarrel(player, stack);
        } else if (enumModifier == EnumModule.SCOPE) {
            this.clearScope(player, stack);
        }
    }

    public void clearScope(Player player, ItemStack stack) {
        CompoundTag gunTag = getGunTag(stack);
        int currentId = gunTag.getInt(EnumModule.SCOPE.toString());
        if (currentId >= 0) {
            gunTag.putInt(EnumModule.SCOPE.toString(), -1);
        }
        if (!player.level().isClientSide && currentId >= 0) {
            ItemStack stack1 = new ItemStack(ItemModule.getModById(currentId));
            this.onModuleRemoved(player, stack, stack1);
            if (!player.getInventory().add(stack1)) {
                player.drop(stack1, false);
            }
        }
    }

    public void clearBarrel(Player player, ItemStack stack) {
        CompoundTag gunTag = getGunTag(stack);
        int currentId = gunTag.getInt(EnumModule.BARREL.toString());
        if (currentId >= 0) {
            gunTag.putInt(EnumModule.BARREL.toString(), -1);
        }
        if (!player.level().isClientSide && currentId >= 0) {
            ItemStack stack1 = new ItemStack(ItemModule.getModById(currentId));
            this.onModuleRemoved(player, stack, stack1);
            if (!player.getInventory().add(stack1)) {
                player.drop(stack1, false);
            }
        }
    }

    public void clearUnderBarrel(Player player, ItemStack stack) {
        CompoundTag gunTag = getGunTag(stack);
        int currentId = gunTag.getInt(EnumModule.UNDERBARREL.toString());
        if (currentId >= 0) {
            gunTag.putInt(EnumModule.UNDERBARREL.toString(), -1);
        }
        if (!player.level().isClientSide && currentId >= 0) {
            ItemStack stack1 = new ItemStack(ItemModule.getModById(currentId));
            this.onModuleRemoved(player, stack, stack1);
            if (!player.getInventory().add(stack1)) {
                player.drop(stack1, false);
            }
        }
    }

    /** 1.7.10: keeps the lists of modules the player carries for the renderer. */
    public void updateSuitableModifiersStack(Player pl) {
        for (ModuleInfo modifier : this.getAllSupportedModsMap().values()) {
            ItemModule mod = modifier.getMod();
            if (mod == null) {
                continue;
            }
            if (this.hasItem(pl, mod)) {
                if (mod.getEnumModule() == EnumModule.SCOPE && !this.scopeListToRender.contains(mod)) {
                    this.scopeListToRender.add(mod);
                }
                if (mod.getEnumModule() == EnumModule.BARREL && !this.barrelListToRender.contains(mod)) {
                    this.barrelListToRender.add(mod);
                }
                if (mod.getEnumModule() == EnumModule.UNDERBARREL && !this.underBarrelListToRender.contains(mod)) {
                    this.underBarrelListToRender.add(mod);
                }
            }
        }
        this.scopeListToRender.removeIf(e -> !this.hasItem(pl, e));
        this.barrelListToRender.removeIf(e -> !this.hasItem(pl, e));
        this.underBarrelListToRender.removeIf(e -> !this.hasItem(pl, e));
    }

    public String getWeaponName() {
        return this.weaponName;
    }

    public String getShootSound() {
        return this.shootSound;
    }

    public String getReloadSound() {
        return this.reloadSound;
    }

    public boolean isAuto() {
        return this.isAutomatic;
    }

    public int getEffectiveDistance() {
        return this.effectiveDistance;
    }

    public int getMaxDistance() {
        return Math.max(this.maxDistance, this.getEffectiveDistance());
    }

    public int getMaxAmmo() {
        return this.ammo;
    }

    public int getDamage() {
        return this.damage;
    }

    public int getCdReload() {
        return this.cdReload;
    }

    public int getCdShoot() {
        return Math.min(this.cdShoot, this.cdReload);
    }

    public int getFireRate() {
        return this.getMaxAmmo() > 1 ? this.getCdShoot() : this.getCdReload();
    }

    public AAmmo getAAmmo() {
        return this.ammoItem;
    }

    public Item getAmmo() {
        return this.ammoItem.getItem();
    }

    public float getInaccuracy() {
        return this.inaccuracy;
    }

    public float getInaccuracyInAim() {
        return this.inaccuracyInAim;
    }

    public float getRecoilHorizontal() {
        return this.recoilHorizontal;
    }

    public float getRecoilVertical() {
        return this.recoilVertical;
    }

    @Override
    public boolean isBookEnchantable(ItemStack stack, ItemStack book) {
        return false;
    }

    @Override
    public boolean onLeftClickEntity(ItemStack stack, Player player, Entity entity) {
        return true;
    }

    @Override
    public boolean onEntitySwing(ItemStack stack, LivingEntity entity) {
        return true;
    }

    public enum GunType {
        PISTOL,
        PISTOL2,
        RIFLE,
        RIFLE2,
        CROSSBOW,
        RPG;
    }
}
