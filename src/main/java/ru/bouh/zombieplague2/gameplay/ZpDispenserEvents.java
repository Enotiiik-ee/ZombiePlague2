package ru.bouh.zombieplague2.gameplay;

import net.minecraft.world.level.block.DispenserBlock;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import ru.bouh.zombieplague2.ZombiePlague2Mod;
import ru.bouh.zombieplague2.fun.rockets.EntityBastionRocket;
import ru.bouh.zombieplague2.fun.rockets.EntityC300Rocket;
import ru.bouh.zombieplague2.fun.rockets.EntityGeran2;
import ru.bouh.zombieplague2.fun.rockets.EntityGradRocket;
import ru.bouh.zombieplague2.fun.rockets.EntityIskanderRocket;
import ru.bouh.zombieplague2.fun.rockets.EntityKalibrRocket;
import ru.bouh.zombieplague2.fun.rockets.EntityKatyushaRocket;
import ru.bouh.zombieplague2.fun.rockets.EntityKinzhalRocket;
import ru.bouh.zombieplague2.fun.rockets.EntityOvodRocket;
import ru.bouh.zombieplague2.fun.rockets.EntityPancirRocket;
import ru.bouh.zombieplague2.fun.rockets.EntityR27Rocket;
import ru.bouh.zombieplague2.fun.rockets.EntitySolncepekRocket;
import ru.bouh.zombieplague2.fun.rockets.EntityUraganRocket;
import ru.bouh.zombieplague2.fun.rockets.EntityX101Rocket;
import ru.bouh.zombieplague2.items.RocketDispenserBehavior;
import ru.bouh.zombieplague2.registry.ZpItems;

/**
 * 1.7.10 EntitiesZp: BlockDispenser.registerDispenseBehavior for every fun rocket item
 * (ProjectileGradRocket, ProjectileC300Rocket, ...). Registered once in common setup.
 */
@Mod.EventBusSubscriber(modid = ZombiePlague2Mod.MODID, bus = Mod.EventBusSubscriber.Bus.MOD)
public final class ZpDispenserEvents {
    private ZpDispenserEvents() {
    }

    @SubscribeEvent
    public static void onCommonSetup(FMLCommonSetupEvent event) {
        event.enqueueWork(() -> {
            DispenserBlock.registerBehavior(ZpItems.C300_ROCKET.get(), new RocketDispenserBehavior(EntityC300Rocket::create));
            DispenserBlock.registerBehavior(ZpItems.PANCIR_ROCKET.get(), new RocketDispenserBehavior(EntityPancirRocket::create));
            DispenserBlock.registerBehavior(ZpItems.KALIBR_ROCKET.get(), new RocketDispenserBehavior(EntityKalibrRocket::create));
            DispenserBlock.registerBehavior(ZpItems.SOLNCEPEK_ROCKET.get(), new RocketDispenserBehavior(EntitySolncepekRocket::create));
            DispenserBlock.registerBehavior(ZpItems.KATYUSHA_ROCKET.get(), new RocketDispenserBehavior(EntityKatyushaRocket::create));
            DispenserBlock.registerBehavior(ZpItems.GRAD_ROCKET.get(), new RocketDispenserBehavior(EntityGradRocket::create));
            DispenserBlock.registerBehavior(ZpItems.GERAN2.get(), new RocketDispenserBehavior(EntityGeran2::create));
            DispenserBlock.registerBehavior(ZpItems.ISKANDER_ROCKET.get(), new RocketDispenserBehavior(EntityIskanderRocket::create));
            DispenserBlock.registerBehavior(ZpItems.R27_ROCKET.get(), new RocketDispenserBehavior(EntityR27Rocket::create));
            DispenserBlock.registerBehavior(ZpItems.OVOD_ROCKET.get(), new RocketDispenserBehavior(EntityOvodRocket::create));
            DispenserBlock.registerBehavior(ZpItems.X101_ROCKET.get(), new RocketDispenserBehavior(EntityX101Rocket::create));
            DispenserBlock.registerBehavior(ZpItems.URAGAN_ROCKET.get(), new RocketDispenserBehavior(EntityUraganRocket::create));
            DispenserBlock.registerBehavior(ZpItems.BASTION_ROCKET.get(), new RocketDispenserBehavior(EntityBastionRocket::create));
            DispenserBlock.registerBehavior(ZpItems.KINZHAL_ROCKET.get(), new RocketDispenserBehavior(EntityKinzhalRocket::create));
        });
    }
}
