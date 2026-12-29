package ru.bouh.zombieplague2.entity.zombie;

import java.util.Map;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.RegistryObject;
import ru.bouh.zombieplague2.ZombiePlague2Mod;
import ru.bouh.zombieplague2.registry.ZpEntities;

/** Registers the attribute suppliers for the 13 1.7.10 addEntityZombieMob entity types. */
@Mod.EventBusSubscriber(modid = ZombiePlague2Mod.MODID, bus = Mod.EventBusSubscriber.Bus.MOD)
public final class ZpZombieAttributes {
    private ZpZombieAttributes() {
    }

    @SubscribeEvent
    public static void onAttributes(EntityAttributeCreationEvent event) {
        for (Map.Entry<RegistryObject<EntityType<AZombieBase>>, ZpZombieKind> entry : ZpEntities.ZOMBIES.entrySet()) {
            ZpZombieKind kind = entry.getValue();
            event.put(entry.getKey().get(), Mob.createMobAttributes()
                    .add(Attributes.MAX_HEALTH, kind.health)
                    .add(Attributes.ATTACK_DAMAGE, kind.damage)
                    .add(Attributes.MOVEMENT_SPEED, kind.speed)
                    .add(Attributes.FOLLOW_RANGE, 48.0D)
                    .add(Attributes.ARMOR, 2.0D)
                    .build());
        }
    }
}
