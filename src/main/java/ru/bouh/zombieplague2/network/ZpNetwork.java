package ru.bouh.zombieplague2.network;

import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.simple.SimpleChannel;
import ru.bouh.zombieplague2.ZombiePlague2Mod;

/**
 * Network channel of the port (1.7.10 NetworkHandler / SimplePacket equivalents).
 * Messages are added as their gameplay subsystems are ported.
 */
public final class ZpNetwork {
    private static final String PROTOCOL = "1";
    public static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
            new ResourceLocation(ZombiePlague2Mod.MODID, "main"), () -> PROTOCOL, PROTOCOL::equals, PROTOCOL::equals);
    private static int nextId = 0;

    public static void register() {
        // 1.7.10 PacketTacticBlockOwner
        CHANNEL.registerMessage(nextId++, TacticBlockOwnerMsg.class,
                TacticBlockOwnerMsg::encode, TacticBlockOwnerMsg::decode, TacticBlockOwnerMsg::handle);
        // 1.7.10 PacketNausea (sent to all around at the episode threshold)
        CHANNEL.registerMessage(nextId++, NauseaMsg.class,
                NauseaMsg::encode, NauseaMsg::decode, NauseaMsg::handle);
        // 1.7.10 gun packets (PacketShooting/PacketShootingC, PacketReloading/PacketReloadingC,
        // PacketReloadFinishC, PacketReloadInterrupt, PacketResetGun, PacketSwitchFireMode,
        // PacketHitscanBlockC, PacketHitscanEntC)
        CHANNEL.registerMessage(nextId++, GunMessages.Shooting.class,
                GunMessages.Shooting::encode, GunMessages.Shooting::decode, GunMessages.Shooting::handle);
        CHANNEL.registerMessage(nextId++, GunMessages.ShootingC.class,
                GunMessages.ShootingC::encode, GunMessages.ShootingC::decode, GunMessages.ShootingC::handle);
        CHANNEL.registerMessage(nextId++, GunMessages.Reloading.class,
                GunMessages.Reloading::encode, GunMessages.Reloading::decode, GunMessages.Reloading::handle);
        CHANNEL.registerMessage(nextId++, GunMessages.ReloadingC.class,
                GunMessages.ReloadingC::encode, GunMessages.ReloadingC::decode, GunMessages.ReloadingC::handle);
        CHANNEL.registerMessage(nextId++, GunMessages.ReloadFinishC.class,
                GunMessages.ReloadFinishC::encode, GunMessages.ReloadFinishC::decode, GunMessages.ReloadFinishC::handle);
        CHANNEL.registerMessage(nextId++, GunMessages.ReloadInterrupt.class,
                GunMessages.ReloadInterrupt::encode, GunMessages.ReloadInterrupt::decode, GunMessages.ReloadInterrupt::handle);
        CHANNEL.registerMessage(nextId++, GunMessages.ResetGun.class,
                GunMessages.ResetGun::encode, GunMessages.ResetGun::decode, GunMessages.ResetGun::handle);
        CHANNEL.registerMessage(nextId++, GunMessages.SwitchFireMode.class,
                GunMessages.SwitchFireMode::encode, GunMessages.SwitchFireMode::decode, GunMessages.SwitchFireMode::handle);
        CHANNEL.registerMessage(nextId++, GunMessages.HitscanBlockC.class,
                GunMessages.HitscanBlockC::encode, GunMessages.HitscanBlockC::decode, GunMessages.HitscanBlockC::handle);
        CHANNEL.registerMessage(nextId++, GunMessages.HitscanEntC.class,
                GunMessages.HitscanEntC::encode, GunMessages.HitscanEntC::decode, GunMessages.HitscanEntC::handle);
        // 1.7.10 PacketShootingLauncher / PacketShootingLauncherC (rocket / grenade launchers)
        CHANNEL.registerMessage(nextId++, GunMessages.ShootingLauncher.class,
                GunMessages.ShootingLauncher::encode, GunMessages.ShootingLauncher::decode, GunMessages.ShootingLauncher::handle);
        CHANNEL.registerMessage(nextId++, GunMessages.ShootingLauncherC.class,
                GunMessages.ShootingLauncherC::encode, GunMessages.ShootingLauncherC::decode, GunMessages.ShootingLauncherC::handle);
        // 1.7.10 PacketJavelinInfoC / PacketIglaInfoC (rocket target info for the clients)
        CHANNEL.registerMessage(nextId++, GunMessages.JavelinInfoC.class,
                GunMessages.JavelinInfoC::encode, GunMessages.JavelinInfoC::decode, GunMessages.JavelinInfoC::handle);
        CHANNEL.registerMessage(nextId++, GunMessages.IglaInfoC.class,
                GunMessages.IglaInfoC::encode, GunMessages.IglaInfoC::decode, GunMessages.IglaInfoC::handle);
        // 1.7.10 PacketTriggerAchievement (achievement chat notification on the client)
        CHANNEL.registerMessage(nextId++, AchievementMessages.TriggerAchievement.class,
                AchievementMessages.TriggerAchievement::encode, AchievementMessages.TriggerAchievement::decode,
                AchievementMessages.TriggerAchievement::handle);
        // 1.7.10 PacketAddSkillPoints / PacketSkillProgressData / PacketAchSkillData (skills)
        CHANNEL.registerMessage(nextId++, SkillMessages.AddSkillPoints.class,
                SkillMessages.AddSkillPoints::encode, SkillMessages.AddSkillPoints::decode,
                SkillMessages.AddSkillPoints::handle);
        CHANNEL.registerMessage(nextId++, SkillMessages.ProgressData.class,
                SkillMessages.ProgressData::encode, SkillMessages.ProgressData::decode,
                SkillMessages.ProgressData::handle);
        CHANNEL.registerMessage(nextId++, SkillMessages.AchSkillData.class,
                SkillMessages.AchSkillData::encode, SkillMessages.AchSkillData::decode,
                SkillMessages.AchSkillData::handle);
        // 1.7.10 PacketDay / PacketSound (WorldManager day counter and ambient sounds)
        CHANNEL.registerMessage(nextId++, WorldMessages.Day.class,
                WorldMessages.Day::encode, WorldMessages.Day::decode, WorldMessages.Day::handle);
        CHANNEL.registerMessage(nextId++, WorldMessages.Sound.class,
                WorldMessages.Sound::encode, WorldMessages.Sound::decode, WorldMessages.Sound::handle);
        // 1.7.10 ParticleExplosion / ParticleExplosionThermobaric / ParticleCloud
        CHANNEL.registerMessage(nextId++, ParticleMessages.Explosion.class,
                ParticleMessages.Explosion::encode, ParticleMessages.Explosion::decode,
                ParticleMessages.Explosion::handle);
        CHANNEL.registerMessage(nextId++, ParticleMessages.Cloud.class,
                ParticleMessages.Cloud::encode, ParticleMessages.Cloud::decode,
                ParticleMessages.Cloud::handle);
        // 1.7.10 ParticleSpark / ParticleBlood2 / ParticleItemCrack / ParticleZombieBlockCrack /
        // ParticleBookExplode / ParticleCowReloading
        CHANNEL.registerMessage(nextId++, ParticleMessages.Spark.class,
                ParticleMessages.Spark::encode, ParticleMessages.Spark::decode,
                ParticleMessages.Spark::handle);
        CHANNEL.registerMessage(nextId++, ParticleMessages.Blood2.class,
                ParticleMessages.Blood2::encode, ParticleMessages.Blood2::decode,
                ParticleMessages.Blood2::handle);
        CHANNEL.registerMessage(nextId++, ParticleMessages.ItemCrack.class,
                ParticleMessages.ItemCrack::encode, ParticleMessages.ItemCrack::decode,
                ParticleMessages.ItemCrack::handle);
        CHANNEL.registerMessage(nextId++, ParticleMessages.ZombieBlockCrack.class,
                ParticleMessages.ZombieBlockCrack::encode, ParticleMessages.ZombieBlockCrack::decode,
                ParticleMessages.ZombieBlockCrack::handle);
        CHANNEL.registerMessage(nextId++, ParticleMessages.BookExplode.class,
                ParticleMessages.BookExplode::encode, ParticleMessages.BookExplode::decode,
                ParticleMessages.BookExplode::handle);
        CHANNEL.registerMessage(nextId++, ParticleMessages.CowReloading.class,
                ParticleMessages.CowReloading::encode, ParticleMessages.CowReloading::decode,
                ParticleMessages.CowReloading::handle);
        // 1.7.10 PacketFogCheck / PacketRainCheck (weather fog/rain start, stop, check on login)
        CHANNEL.registerMessage(nextId++, WeatherMessages.FogCheck.class,
                WeatherMessages.FogCheck::encode, WeatherMessages.FogCheck::decode,
                WeatherMessages.FogCheck::handle);
        CHANNEL.registerMessage(nextId++, WeatherMessages.RainCheck.class,
                WeatherMessages.RainCheck::encode, WeatherMessages.RainCheck::decode,
                WeatherMessages.RainCheck::handle);
        // 1.7.10 PacketLying (client -> server) / PacketLyingC (server -> tracking clients)
        CHANNEL.registerMessage(nextId++, LyingMsg.C2S.class,
                LyingMsg.C2S::encode, LyingMsg.C2S::decode, LyingMsg.C2S::handle);
        CHANNEL.registerMessage(nextId++, LyingMsg.S2C.class,
                LyingMsg.S2C::encode, LyingMsg.S2C::decode, LyingMsg.S2C::handle);
        // 1.7.10 PacketHoly / PacketAcid (client-side entity counter overlays)
        CHANNEL.registerMessage(nextId++, MiscMsg.Holy.class,
                MiscMsg.Holy::encode, MiscMsg.Holy::decode, MiscMsg.Holy::handle);
        CHANNEL.registerMessage(nextId++, MiscMsg.Acid.class,
                MiscMsg.Acid::encode, MiscMsg.Acid::decode, MiscMsg.Acid::handle);
        // 1.7.10 PacketGuidedTarget (Kalibr guided missile target)
        CHANNEL.registerMessage(nextId++, MiscMsg.GuidedTarget.class,
                MiscMsg.GuidedTarget::encode, MiscMsg.GuidedTarget::decode, MiscMsg.GuidedTarget::handle);
        // 1.7.10 PacketSetModule / PacketClearModule (gun modules)
        CHANNEL.registerMessage(nextId++, ModuleMessages.SetModule.class,
                ModuleMessages.SetModule::encode, ModuleMessages.SetModule::decode, ModuleMessages.SetModule::handle);
        CHANNEL.registerMessage(nextId++, ModuleMessages.ClearModule.class,
                ModuleMessages.ClearModule::encode, ModuleMessages.ClearModule::decode, ModuleMessages.ClearModule::handle);
        // 1.7.10 PacketPickUp / PacketClientSettings (pick-up on F)
        CHANNEL.registerMessage(nextId++, PickUpMsg.PickUp.class,
                PickUpMsg.PickUp::encode, PickUpMsg.PickUp::decode, PickUpMsg.PickUp::handle);
        CHANNEL.registerMessage(nextId++, PickUpMsg.ClientSettings.class,
                PickUpMsg.ClientSettings::encode, PickUpMsg.ClientSettings::decode, PickUpMsg.ClientSettings::handle);
    }

    private ZpNetwork() {
    }
}
