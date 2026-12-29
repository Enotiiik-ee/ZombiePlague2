package ru.bouh.zombieplague2.items.gun;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import ru.bouh.zombieplague2.items.gun.base.AGunBase;
import ru.bouh.zombieplague2.utils.RenderUtils;

/** Tooltip lines shared by the 1.7.10 gun classes (weaponDescriptionText). */
public final class GunDescriptions {
    private GunDescriptions() {
    }

    private static String tr(String key) {
        return Component.translatable(key).getString();
    }

    public static List<String> standard(AGunBase gun, ItemStack stack, int salvo, String reloadTime) {
        String salvoText = salvo > 1 ? " x " + salvo : "";
        List<String> list = new ArrayList<>();
        list.add(String.format("%s: %s%s %s", tr("weapon.gui.desc.damage"),
                RenderUtils.getModifiedValueBiggerWorse(gun.getDamage(), gun.collectModuleDamage(stack)),
                salvoText, tr("weapon.gui.desc.hp")));
        list.add(String.format("%s: %s%s %s", tr("weapon.gui.desc.damagePerSec"),
                RenderUtils.getModifiedValueBiggerWorse(20.0F * gun.getDamage() / gun.getFireRate(), gun.collectModuleDamage(stack)),
                salvoText, tr("weapon.gui.desc.hp")));
        list.add(String.format("%s: %s", tr("weapon.gui.desc.inaccuracy"),
                gun.getInaccuracy() != gun.getInaccuracyInAim()
                        ? RenderUtils.getModifiedValueBiggerWorse(gun.getInaccuracy(), gun.collectModuleInaccuracy(stack))
                        + " / " + RenderUtils.getModifiedValueBiggerWorse(gun.getInaccuracyInAim(), gun.collectModuleInaccuracy(stack))
                        + " " + tr("weapon.gui.desc.inZoom")
                        : RenderUtils.getModifiedValueBiggerWorse(gun.getInaccuracy(), gun.collectModuleInaccuracy(stack))));
        list.add(String.format("%s: %s", tr("weapon.gui.desc.recoilHorizontal"),
                RenderUtils.getModifiedValueBiggerWorse(gun.getRecoilHorizontal(), gun.collectModuleHorizontalRecoil(stack))));
        list.add(String.format("%s: %s", tr("weapon.gui.desc.recoilVertical"),
                RenderUtils.getModifiedValueBiggerWorse(gun.getRecoilVertical(), gun.collectModuleVerticalRecoil(stack))));
        list.add(String.format("%s: %s %s", tr("weapon.gui.desc.fireRate") + ChatFormatting.GRAY,
                1200 / gun.getFireRate(), tr("weapon.gui.desc.rate")));
        list.add(String.format("%s: %s (%s max) %s", tr("weapon.gui.desc.shootDistance"),
                RenderUtils.getModifiedValueBiggerBetter(gun.getEffectiveDistance(), gun.collectModuleDistance(stack)),
                RenderUtils.getModifiedValueBiggerBetter(gun.getMaxDistance(), gun.collectModuleDistance(stack)),
                tr("weapon.gui.desc.blocks")));
        list.add(String.format("%s: %s %s", tr("weapon.gui.desc.reloadTime") + ChatFormatting.GRAY,
                reloadTime, tr("weapon.gui.desc.sec")));
        list.add("");
        return list;
    }

    /** 1.7.10 ItemJavelin / ItemIgla weaponDescriptionText: only recoil, fire rate and reload time. */
    public static List<String> launcherSmall(AGunBase gun, ItemStack stack) {
        List<String> list = new ArrayList<>();
        list.add(String.format("%s: %s", tr("weapon.gui.desc.recoilHorizontal"),
                RenderUtils.getModifiedValueBiggerWorse(gun.getRecoilHorizontal(), gun.collectModuleHorizontalRecoil(stack))));
        list.add(String.format("%s: %s", tr("weapon.gui.desc.recoilVertical"),
                RenderUtils.getModifiedValueBiggerWorse(gun.getRecoilVertical(), gun.collectModuleVerticalRecoil(stack))));
        list.add(String.format("%s: %s %s", tr("weapon.gui.desc.fireRate") + ChatFormatting.GRAY,
                1200 / gun.getFireRate(), tr("weapon.gui.desc.rate")));
        list.add(String.format("%s: %s %s", tr("weapon.gui.desc.reloadTime") + ChatFormatting.GRAY,
                gun.getCdReload() / 20.0F, tr("weapon.gui.desc.sec")));
        list.add("");
        return list;
    }

    /** 1.7.10 ItemRpg / ItemM79 / ItemFlare weaponDescriptionText: no damage or distance lines. */
    public static List<String> launcher(AGunBase gun, ItemStack stack) {
        List<String> list = new ArrayList<>();
        list.add(String.format("%s: %s", tr("weapon.gui.desc.inaccuracy"),
                gun.getInaccuracy() != gun.getInaccuracyInAim()
                        ? RenderUtils.getModifiedValueBiggerWorse(gun.getInaccuracy(), gun.collectModuleInaccuracy(stack))
                        + " / " + RenderUtils.getModifiedValueBiggerWorse(gun.getInaccuracyInAim(), gun.collectModuleInaccuracy(stack))
                        + " " + tr("weapon.gui.desc.inZoom")
                        : RenderUtils.getModifiedValueBiggerWorse(gun.getInaccuracy(), gun.collectModuleInaccuracy(stack))));
        list.add(String.format("%s: %s", tr("weapon.gui.desc.recoilHorizontal"),
                RenderUtils.getModifiedValueBiggerWorse(gun.getRecoilHorizontal(), gun.collectModuleHorizontalRecoil(stack))));
        list.add(String.format("%s: %s", tr("weapon.gui.desc.recoilVertical"),
                RenderUtils.getModifiedValueBiggerWorse(gun.getRecoilVertical(), gun.collectModuleVerticalRecoil(stack))));
        list.add(String.format("%s: %s %s", tr("weapon.gui.desc.fireRate") + ChatFormatting.GRAY,
                1200 / gun.getFireRate(), tr("weapon.gui.desc.rate")));
        list.add(String.format("%s: %s %s", tr("weapon.gui.desc.reloadTime") + ChatFormatting.GRAY,
                gun.getCdReload() / 20.0F, tr("weapon.gui.desc.sec")));
        list.add("");
        return list;
    }
}
