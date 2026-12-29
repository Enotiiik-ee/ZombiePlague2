package ru.bouh.zombieplague2.items.gun.modules;

import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import ru.bouh.zombieplague2.items.gun.modules.base.EnumModule;
import ru.bouh.zombieplague2.items.gun.modules.base.ItemModule;

/**
 * 1.7.10 ItemSilencer: barrel module, removes muzzle flash and silences the shot.
 */
public class ItemSilencer extends ItemModule {

    public ItemSilencer(int id, String name) {
        super(name, id, EnumModule.BARREL);
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        super.appendHoverText(stack, level, tooltip, flag);
        tooltip.add(Component.literal(ChatFormatting.GREEN + Component.translatable("modifiers.description.disMuzFlash").getString()));
        tooltip.add(Component.literal(ChatFormatting.GREEN + Component.translatable("modifiers.description.silence").getString()));
    }
}
