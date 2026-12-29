package ru.bouh.zombieplague2.items;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import javax.annotation.Nullable;
import java.util.List;

/**
 * 1.7.10 ru.BouH_.items.misc.ItemRocket (rocket items of the fun blocks):
 * when carried by a player the stack gets the compound "zombieplague2" with "owner" = player name;
 * the client tooltip shows "Owner: &lt;name&gt;" once that tag exists.
 */
public class ItemRocket extends Item {
    public ItemRocket(Properties properties) {
        super(properties);
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        if (stack.hasTag()) {
            tooltip.add(Component.literal("Owner: " + stack.getTag().getCompound("zombieplague2").getString("owner")));
        }
    }

    @Override
    public void inventoryTick(ItemStack stack, Level level, Entity entity, int slotId, boolean isSelected) {
        if (entity instanceof Player player && !stack.hasTag()) {
            CompoundTag ownerTag = new CompoundTag();
            ownerTag.putString("owner", player.getScoreboardName());
            stack.getOrCreateTag().put("zombieplague2", ownerTag);
        }
    }
}
