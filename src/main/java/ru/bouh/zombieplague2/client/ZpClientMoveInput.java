package ru.bouh.zombieplague2.client;

import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Options;
import net.minecraft.client.player.Input;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.client.event.MovementInputUpdateEvent;
import net.minecraftforge.client.event.RenderPlayerEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import com.mojang.blaze3d.vertex.PoseStack;
import ru.bouh.zombieplague2.ZombiePlague2Mod;
import ru.bouh.zombieplague2.moving.MovingUtils;
import ru.bouh.zombieplague2.network.LyingMsg;
import ru.bouh.zombieplague2.network.ZpNetwork;
import ru.bouh.zombieplague2.player.Hunger;
import ru.bouh.zombieplague2.player.PlayerMiscData;
import ru.bouh.zombieplague2.player.Thirst;
import ru.bouh.zombieplague2.registry.ZpEffects;

/**
 * 1.7.10 ru.BouH_.moving.MovingInput (client input override) + LivingMovingEvents client part.
 * Shift + Sprint toggles prone; while prone the player cannot sprint, moves at 20% speed (30%
 * while sneaking), can swim on the surface and is forced prone or sneaking under low ceilings.
 * The server gets PacketLying and keeps the 0.6 x 0.8 hitbox (see ZpMoveEvents).
 */
@OnlyIn(Dist.CLIENT)
@Mod.EventBusSubscriber(modid = ZombiePlague2Mod.MODID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class ZpClientMoveInput {
    private static boolean lastJump;
    private static boolean lastSneak;
    private static boolean wasSprintPressed;
    private static boolean wasSwimming;
    private static int lieCd;
    private static int nonGroundTicks;
    private static int lastSentLying = -1;
    private static int packetCd;
    private static boolean localLying;
    public static float speedRec;
    public static int jumpTms;
    public static int jumpCd;

    private ZpClientMoveInput() {
    }

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }
        if (Minecraft.getInstance().player == null) {
            lastJump = false;
            lastSneak = false;
            wasSprintPressed = false;
            wasSwimming = false;
            lieCd = 0;
            nonGroundTicks = 0;
            lastSentLying = -1;
            packetCd = 0;
            localLying = false;
            return;
        }
        if (jumpCd > 0) {
            --jumpCd;
        }
        if (packetCd > 0) {
            --packetCd;
        }
    }

    @SubscribeEvent
    public static void onMovementInput(MovementInputUpdateEvent event) {
        if (!(event.getEntity() instanceof LocalPlayer pl)) {
            return;
        }
        Options settings = Minecraft.getInstance().options;
        Input input = event.getInput();
        boolean sprintKey = settings.keySprint.isDown();
        boolean sneakKey = settings.keyShift.isDown();
        boolean jumpKey = settings.keyJump.isDown();

        // 1.7.10 MovingInput.tick()
        boolean lie = !wasSprintPressed && !lastJump && !pl.onClimbable() && sneakKey && sprintKey;
        float forward = 0.0F;
        float strafe = 0.0F;
        if (settings.keyUp.isDown()) {
            ++forward;
        }
        if (settings.keyDown.isDown()) {
            --forward;
        }
        if (settings.keyLeft.isDown()) {
            ++strafe;
        }
        if (settings.keyRight.isDown()) {
            --strafe;
        }

        boolean swimming = MovingUtils.isSwimming(pl);
        boolean sneak = !swimming && !lie && sneakKey;
        if (sneak && pl.onClimbable()) {
            Vec3 motion = pl.getDeltaMovement();
            pl.setDeltaMovement(motion.x, 0.0D, motion.z);
            sneak = false;
        }

        if (!lie && lieCd > 0) {
            --lieCd;
        } else if (wasSprintPressed) {
            if (MovingUtils.canSwim(pl)) {
                lie = true;
            }
        } else if (lie || pl.hurtTime <= 0) {
            lie = lie || (lie && sprintKey);
        }
        wasSprintPressed = !lie && sprintKey;

        if (!pl.onGround() && !pl.isInWater()) {
            ++nonGroundTicks;
        } else {
            nonGroundTicks = 0;
        }

        if (!swimming) {
            if (pl.onClimbable() || Math.abs(pl.getDeltaMovement().y) >= 0.5D || nonGroundTicks > 3) {
                lie = false;
            }
        } else {
            pl.setSprinting(true);
        }

        if ((!wasSwimming && !swimming && Math.abs(pl.getDeltaMovement().y) >= 0.15F)
                || (wasSwimming && !swimming && lie)
                || pl.getAbilities().instabuild) {
            lie = false;
        }

        if (!lie) {
            if (MovingUtils.forceLie(pl)) {
                lie = true;
            } else if (MovingUtils.forceSneak(pl)) {
                sneak = true;
            }
        }

        boolean jump;
        if (!lie) {
            jump = !swimming && (!sneak || pl.getAbilities().instabuild) && jumpKey;
        } else {
            lieCd = 30;
            jump = false;
        }

        boolean flag = lie;
        if (lastSentLying != (flag ? 1 : 0) || packetCd <= 0) {
            ZpNetwork.CHANNEL.sendToServer(new LyingMsg.C2S(flag));
            lastSentLying = flag ? 1 : 0;
            packetCd = 20;
        }
        wasSwimming = swimming;
        PlayerMiscData.getPlayerData(pl).setLying(flag);
        if (localLying != flag) {
            localLying = flag;
            pl.refreshDimensions();
        }

        if (!swimming) {
            if (lie) {
                if (!pl.isInWater()) {
                    strafe *= 0.2F;
                    forward *= 0.2F;
                }
            } else if (sneak) {
                strafe *= 0.3F;
                forward *= 0.3F;
            }
        }

        if (stopPlayerRun(pl)) {
            forward = Math.min(forward, 0.7925F);
            strafe = Math.min(strafe, 0.7925F);
        }
        if (speedRec > 0.0F) {
            forward *= (1.0F - speedRec);
            strafe *= (1.0F - speedRec);
            speedRec -= 0.1F;
        }

        lastJump = jump;
        lastSneak = sneak;
        input.leftImpulse = strafe;
        input.forwardImpulse = forward;
        input.jumping = jump;
        input.shiftKeyDown = sneak;
        if (lie) {
            pl.setSprinting(false);
        }
    }

    private static boolean stopPlayerRun(Player player) {
        return player.hasEffect(ZpEffects.BROKEN_LEG.get())
                || Thirst.getThirst(player).getThirst() <= 20
                || Hunger.getHunger(player).getHunger() <= 20;
    }

    /**
     * Prone third-person pose: the 1.7.10 RenderPlayerZp replaced the player renderer with a
     * model rotated to lie horizontally. The port rotates the render matrix around the body yaw
     * so the body lies along its facing direction (approximate: no custom arm animation).
     */
    @SubscribeEvent
    public static void onRenderPlayer(RenderPlayerEvent.Pre event) {
        Player player = event.getEntity();
        if (!PlayerMiscData.getPlayerData(player).isLying()) {
            return;
        }
        PoseStack poseStack = event.getPoseStack();
        float partial = event.getPartialTick();
        float bodyYaw = Mth.rotLerp(partial, player.yBodyRotO, player.yBodyRot);
        poseStack.translate(0.0D, 0.8D, 0.0D);
        poseStack.mulPose(Axis.YP.rotationDegrees(bodyYaw));
        poseStack.mulPose(Axis.XP.rotationDegrees(90.0F));
        poseStack.mulPose(Axis.YP.rotationDegrees(-bodyYaw));
    }
}
