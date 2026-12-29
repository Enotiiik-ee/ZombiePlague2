package ru.bouh.zombieplague2.items.gun.modules;

import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

/**
 * 1.7.10 ItemNVScope: night-vision scope (adds the NV tooltip line).
 */
public class ItemNVScope extends ItemScope {

    public ItemNVScope(int id, String name, String textureName, float fov) {
        super(id, name, textureName, fov);
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        super.appendHoverText(stack, level, tooltip, flag);
        tooltip.add(Component.literal(ChatFormatting.GREEN + Component.translatable("modifiers.description.nv").getString()));
    }

    @Override
    public float getModifiedInaccuracy(Player player, boolean inZoom) {
        return inZoom ? inaccuracyModifier : 0.0F;
    }
}
