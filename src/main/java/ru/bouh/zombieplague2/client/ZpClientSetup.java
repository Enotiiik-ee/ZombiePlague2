package ru.bouh.zombieplague2.client;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import ru.bouh.zombieplague2.ZombiePlague2Mod;
import ru.bouh.zombieplague2.achievements.AchievementManager;
import ru.bouh.zombieplague2.player.skills.SkillManager;

/** Client setup: assigns the item icons of the skills and achievements (1.7.10 initIcons). */
@Mod.EventBusSubscriber(modid = ZombiePlague2Mod.MODID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD)
public final class ZpClientSetup {
    private ZpClientSetup() {
    }

    @SubscribeEvent
    public static void onClientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> {
            SkillManager.instance.initIcons();
            AchievementManager.instance.initIcons();
            // 1.7.10 ItemCrossbow.getActualIcon: icon2 (crossbow_1) when gun ammo == 1.
            net.minecraft.client.renderer.item.ItemProperties.register(
                    ru.bouh.zombieplague2.items.gun.ZpGuns.CROSSBOW.get(),
                    new net.minecraft.resources.ResourceLocation(ZombiePlague2Mod.MODID, "loaded"),
                    (stack, level, entity, seed) -> {
                        net.minecraft.nbt.CompoundTag tag = stack.getTag();
                        return tag != null && tag.getCompound("zombieplague2").getInt("ammo") == 1 ? 1.0F : 0.0F;
                    });
        });
    }
}
