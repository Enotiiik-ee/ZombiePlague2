package ru.bouh.zombieplague2.client;

import net.minecraft.client.renderer.entity.EntityRenderers;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import ru.bouh.zombieplague2.ZombiePlague2Mod;
import ru.bouh.zombieplague2.registry.ZpEntities;

/** Client entity renderers for the stage F projectiles (MOD bus). */
@OnlyIn(Dist.CLIENT)
@Mod.EventBusSubscriber(modid = ZombiePlague2Mod.MODID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD)
public final class ZpClientEntityRenderers {
    private ZpClientEntityRenderers() {
    }

    @SubscribeEvent
    public static void registerLayers(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(ZpZombieModel.STRONG_LAYER, ZpZombieModel::createStrongLayer);
        event.registerLayerDefinition(ZpWolfZombieModel.WOLF_LAYER, ZpWolfZombieModel::createLayer);
    }

    @SubscribeEvent
    public static void register(EntityRenderersEvent.RegisterRenderers event) {
        // 1.7.10 RenderItemZp: dropped items with fancyDrop (flat on the floor, tumble in the air,
        // per-type scale) and the green "[F] name" label over the selected item.
        event.registerEntityRenderer(net.minecraft.world.entity.EntityType.ITEM, ZpItemEntityRenderer::new);
        // 1.7.10 TileChestRenderer / BlockHook.renderChest: loot cases (18 tiers + safe) use the chest
        // model with the textures/blocks/case/tierN.png textures.
        event.registerBlockEntityRenderer(
                ru.bouh.zombieplague2.registry.ZpBlockEntities.LOOT_CASE.get(),
                ctx -> new ZpLootCaseRenderer<>(ctx));
        event.registerBlockEntityRenderer(
                ru.bouh.zombieplague2.registry.ZpBlockEntities.LOOT_SAFE.get(),
                ctx -> new ZpLootCaseRenderer<>(ctx));
        event.registerEntityRenderer(ZpEntities.JAVELIN_ROCKET.get(),
                ctx -> new ZpRocketRenderer<>(ctx, new ResourceLocation(ZombiePlague2Mod.MODID, "textures/entity/rocketjavelin.png"), true));
        event.registerEntityRenderer(ZpEntities.IGLA_ROCKET.get(),
                ctx -> new ZpRocketRenderer<>(ctx, new ResourceLocation(ZombiePlague2Mod.MODID, "textures/entity/rocketigla.png"), false));
        // 1.7.10 RenderProjectile("rocket"/"grenade"/"wog25"), RenderCustomRProjectile,
        // RenderFlareProjectile, RenderFlare2Projectile.
        event.registerEntityRenderer(ZpEntities.ROCKET.get(), ctx -> new ZpProjectileRenderer<>(ctx,
                new ResourceLocation(ZombiePlague2Mod.MODID, "textures/entity/rocket.png"),
                0.0675F, 0.0675F, 0.0675F, true, false));
        event.registerEntityRenderer(ZpEntities.CUSTOM_ROCKET.get(), ctx -> new ZpProjectileRenderer<>(ctx,
                new ResourceLocation(ZombiePlague2Mod.MODID, "textures/entity/rocketcustom.png"),
                0.3F, 0.125F, 0.125F, true, false));
        event.registerEntityRenderer(ZpEntities.FLARE.get(), ctx -> new ZpProjectileRenderer<>(ctx,
                new ResourceLocation(ZombiePlague2Mod.MODID, "textures/entity/flare.png"),
                0.0675F, 0.0675F, 0.0675F, true, true));
        event.registerEntityRenderer(ZpEntities.FLARE_2.get(), ctx -> new ZpProjectileRenderer<>(ctx,
                new ResourceLocation(ZombiePlague2Mod.MODID, "textures/entity/flare2.png"),
                0.1F, 0.05F, 0.05F, false, true));
        event.registerEntityRenderer(ZpEntities.GRENADE_40.get(), ctx -> new ZpProjectileRenderer<>(ctx,
                new ResourceLocation(ZombiePlague2Mod.MODID, "textures/entity/grenade.png"),
                0.0675F, 0.0675F, 0.0675F, true, false));
        event.registerEntityRenderer(ZpEntities.WOG_25.get(), ctx -> new ZpProjectileRenderer<>(ctx,
                new ResourceLocation(ZombiePlague2Mod.MODID, "textures/entity/wog25.png"),
                0.0675F, 0.0675F, 0.0675F, true, false));
        for (var zombie : ZpEntities.ZOMBIES.entrySet()) {
            if (zombie.getValue() == ru.bouh.zombieplague2.entity.zombie.ZpZombieKind.WOLF) {
                event.registerEntityRenderer(zombie.getKey().get(), ZpWolfZombieRenderer::new);
            } else {
                event.registerEntityRenderer(zombie.getKey().get(), ctx -> new ZpZombieRenderer(ctx, zombie.getValue()));
            }
        }
        event.registerEntityRenderer(ZpEntities.TRASH_ROCK.get(), ctx ->
                new ZpTrashRenderer(ctx, new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.COBBLESTONE)));
        event.registerEntityRenderer(ZpEntities.TRASH_BRICK.get(), ctx ->
                new ZpTrashRenderer(ctx, new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.BRICK)));
        event.registerEntityRenderer(ZpEntities.TRASH_BONE.get(), ctx ->
                new ZpTrashRenderer(ctx, new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.BONE)));
        event.registerEntityRenderer(ZpEntities.TRASH_FLESH.get(), ctx ->
                new ZpTrashRenderer(ctx, new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.ROTTEN_FLESH)));
        event.registerEntityRenderer(ZpEntities.ACID.get(), ctx -> new ZpSpriteRenderer<>(ctx,
                new ResourceLocation(ZombiePlague2Mod.MODID, "textures/item/acid.png"), 0.22F));
        event.registerEntityRenderer(ZpEntities.PLATE.get(), ctx -> new ZpSpriteRenderer<>(ctx,
                new ResourceLocation(ZombiePlague2Mod.MODID, "textures/item/plate.png"), 0.22F));
        event.registerEntityRenderer(ZpEntities.GLASS_BOTTLE.get(), ctx ->
                new ZpTrashRenderer(ctx, new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.GLASS_BOTTLE)));
        // 1.7.10 RenderThrowable(item): the thrown item rendered as its item sprite.
        event.registerEntityRenderer(ZpEntities.GRENADE.get(), ctx -> new ZpTrashRenderer<>(ctx,
                new net.minecraft.world.item.ItemStack(ru.bouh.zombieplague2.registry.ZpItems.FRAG_GRENADE.get())));
        event.registerEntityRenderer(ZpEntities.GRENADE_GAS.get(), ctx -> new ZpTrashRenderer<>(ctx,
                new net.minecraft.world.item.ItemStack(ru.bouh.zombieplague2.registry.ZpItems.GAS_GRENADE.get())));
        event.registerEntityRenderer(ZpEntities.GRENADE_SMOKE.get(), ctx -> new ZpTrashRenderer<>(ctx,
                new net.minecraft.world.item.ItemStack(ru.bouh.zombieplague2.registry.ZpItems.SMOKE_GRENADE.get())));
        event.registerEntityRenderer(ZpEntities.HOLYWATER.get(), ctx -> new ZpTrashRenderer<>(ctx,
                new net.minecraft.world.item.ItemStack(ru.bouh.zombieplague2.registry.ZpItems.HOLYWATER.get())));
        event.registerEntityRenderer(ZpEntities.TNT.get(), ctx -> new ZpTrashRenderer<>(ctx,
                new net.minecraft.world.item.ItemStack(ru.bouh.zombieplague2.registry.ZpItems.TNT.get())));
        event.registerEntityRenderer(ZpEntities.ROCK.get(), ctx -> new ZpTrashRenderer<>(ctx,
                new net.minecraft.world.item.ItemStack(ru.bouh.zombieplague2.registry.ZpItems.ROCK.get())));
        event.registerEntityRenderer(ZpEntities.ROT.get(), ctx -> new ZpTrashRenderer<>(ctx,
                new net.minecraft.world.item.ItemStack(ru.bouh.zombieplague2.registry.ZpItems.ROT_MASS.get())));
        event.registerEntityRenderer(ZpEntities.TRAP_GRENADE.get(), ctx -> new ZpTrashRenderer<>(ctx,
                new net.minecraft.world.item.ItemStack(ru.bouh.zombieplague2.registry.ZpItems.TRAP_GRENADE.get())));
        event.registerEntityRenderer(ZpEntities.PLATE_BAIT.get(), ctx -> new ZpTrashRenderer<>(ctx,
                new net.minecraft.world.item.ItemStack(ru.bouh.zombieplague2.registry.ZpItems.PLATE_MEAT.get())));
        // 1.7.10 Render*Projectile (glScalef(f11, f10, f10)); texture paths are lowercase in 1.20.1.
        event.registerEntityRenderer(ZpEntities.C300_ROCKET.get(), ctx -> new ZpProjectileRenderer<>(ctx,
                new ResourceLocation(ZombiePlague2Mod.MODID, "textures/entity/rocket.png"), 0.3F, 0.15F, 0.15F, true, false));
        event.registerEntityRenderer(ZpEntities.PANCIR_ROCKET.get(), ctx -> new ZpProjectileRenderer<>(ctx,
                new ResourceLocation(ZombiePlague2Mod.MODID, "textures/entity/rocketr27.png"), 0.325F, 0.08F, 0.08F, true, false));
        event.registerEntityRenderer(ZpEntities.KALIBR_ROCKET.get(), ctx -> new ZpProjectileRenderer<>(ctx,
                new ResourceLocation(ZombiePlague2Mod.MODID, "textures/entity/rocketkalibr.png"), 0.3F, 0.22F, 0.22F, true, false));
        event.registerEntityRenderer(ZpEntities.KALIBR_GUIDED_ROCKET.get(), ctx -> new ZpProjectileRenderer<>(ctx,
                new ResourceLocation(ZombiePlague2Mod.MODID, "textures/entity/rocketkalibr.png"), 0.3F, 0.22F, 0.22F, true, false));
        event.registerEntityRenderer(ZpEntities.GRAD_ROCKET.get(), ctx -> new ZpProjectileRenderer<>(ctx,
                new ResourceLocation(ZombiePlague2Mod.MODID, "textures/entity/rocket.png"), 0.18F, 0.0675F, 0.0675F, true, false));
        event.registerEntityRenderer(ZpEntities.URAGAN_ROCKET.get(), ctx -> new ZpProjectileRenderer<>(ctx,
                new ResourceLocation(ZombiePlague2Mod.MODID, "textures/entity/rocket.png"), 0.32F, 0.1F, 0.1F, true, false));
        event.registerEntityRenderer(ZpEntities.KATYUSHA_ROCKET.get(), ctx -> new ZpProjectileRenderer<>(ctx,
                new ResourceLocation(ZombiePlague2Mod.MODID, "textures/entity/rocketkatyusha.png"), 0.12F, 0.08F, 0.08F, true, false));
        event.registerEntityRenderer(ZpEntities.SOLNCEPEK_ROCKET.get(), ctx -> new ZpProjectileRenderer<>(ctx,
                new ResourceLocation(ZombiePlague2Mod.MODID, "textures/entity/rocketsolncepek.png"), 0.14F, 0.075F, 0.075F, true, false));
        event.registerEntityRenderer(ZpEntities.ISKANDER_ROCKET.get(), ctx -> new ZpProjectileRenderer<>(ctx,
                new ResourceLocation(ZombiePlague2Mod.MODID, "textures/entity/rocketiskander.png"), 0.8F, 0.3F, 0.3F, true, false));
        event.registerEntityRenderer(ZpEntities.KINZHAL_ROCKET.get(), ctx -> new ZpProjectileRenderer<>(ctx,
                new ResourceLocation(ZombiePlague2Mod.MODID, "textures/entity/rocketkinzhal.png"), 0.8F, 0.4F, 0.4F, true, false));
        event.registerEntityRenderer(ZpEntities.R27_ROCKET.get(), ctx -> new ZpProjectileRenderer<>(ctx,
                new ResourceLocation(ZombiePlague2Mod.MODID, "textures/entity/rocketr27.png"), 0.15F, 0.08F, 0.08F, true, false));
        event.registerEntityRenderer(ZpEntities.OVOD_ROCKET.get(), ctx -> new ZpProjectileRenderer<>(ctx,
                new ResourceLocation(ZombiePlague2Mod.MODID, "textures/entity/rocketovod.png"), 0.12F, 0.1F, 0.1F, true, false));
        event.registerEntityRenderer(ZpEntities.X101_ROCKET.get(), ctx -> new ZpProjectileRenderer<>(ctx,
                new ResourceLocation(ZombiePlague2Mod.MODID, "textures/entity/rocketx101.png"), 0.3F, 0.22F, 0.22F, true, false));
        event.registerEntityRenderer(ZpEntities.GERAN2.get(), ctx -> new ZpProjectileRenderer<>(ctx,
                new ResourceLocation(ZombiePlague2Mod.MODID, "textures/entity/geran2.png"), 0.26F, 0.22F, 0.22F, true, false));
        event.registerEntityRenderer(ZpEntities.BASTION_ROCKET.get(), ctx -> new ZpProjectileRenderer<>(ctx,
                new ResourceLocation(ZombiePlague2Mod.MODID, "textures/entity/rocketbastion.png"), 0.32F, 0.2F, 0.2F, true, false));
    }
}
