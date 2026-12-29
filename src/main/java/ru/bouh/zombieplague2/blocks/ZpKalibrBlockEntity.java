package ru.bouh.zombieplague2.blocks;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import ru.bouh.zombieplague2.fun.rockets.EntityKalibrGuidedRocket;
import ru.bouh.zombieplague2.registry.ZpBlockEntities;
import ru.bouh.zombieplague2.registry.ZpSounds;

/**
 * 1.7.10 TileKalibrBlock (portable missile system "Kalibr"): inherits the base tick (owner sync
 * packet every 21 ticks); startRocket spawns an EntityKalibrGuidedRocket above the block (y + 2),
 * shoots it up with speed 3.0, sets the target and owner and removes the block. Called by
 * ItemTransmitterTactic.
 */
public class ZpKalibrBlockEntity extends ZpTacticalBlockEntity {
    public ZpKalibrBlockEntity(BlockPos pos, BlockState state) {
        super(ZpBlockEntities.KALIBR.get(), pos, state);
    }

    public void startRocket(ServerPlayer player, double x, double y, double z) {
        Level level = this.getLevel();
        if (level == null || level.isClientSide) {
            return;
        }
        BlockPos pos = this.getBlockPos();
        EntityKalibrGuidedRocket rocket = EntityKalibrGuidedRocket.create(level, pos.getX() + 0.5, pos.getY() + 2.0, pos.getZ() + 0.5);
        level.playSound(null, rocket.getX(), rocket.getY(), rocket.getZ(), ZpSounds.RPG_S.get(),
                SoundSource.NEUTRAL, 5.0F, level.random.nextFloat() * 0.2F + 1.0F);
        rocket.shoot(0.0, 3.0, 0.0, 3.0F, 1.0F);
        level.addFreshEntity(rocket);
        rocket.setTarget(x, y, z);
        rocket.setOwner(player.getScoreboardName());
        level.destroyBlock(pos, false);
    }
}
