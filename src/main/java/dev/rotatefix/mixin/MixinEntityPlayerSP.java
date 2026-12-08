package dev.rotatefix.mixin;

import dev.rotatefix.IRotationFollower;
import dev.rotatefix.RenderRotations;
import dev.rotatefix.FutureRotateCompatibility;
import me.earth.earthhack.api.event.bus.instance.Bus;
import me.earth.earthhack.api.event.events.Stage;
import me.earth.earthhack.impl.core.ducks.entity.IEntityPlayerSP;
import me.earth.earthhack.impl.event.events.network.MotionUpdateEvent;
import me.earth.earthhack.impl.managers.Managers;
import me.earth.earthhack.pingbypass.PingBypass;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.network.play.client.CPacketPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(EntityPlayerSP.class)
public abstract class MixinEntityPlayerSP {
    @Shadow(aliases = {"positionUpdateTicks", "cm"}, remap = false)
    private int field_175168_bP;

    @Shadow(aliases = {"prevOnGround", "cj"}, remap = false)
    private boolean field_184841_cd;

    @Shadow(aliases = {"autoJumpEnabled", "cu"}, remap = false)
    private boolean field_189811_cr;

    @Inject(method = "onUpdateWalkingPlayer",
            at = @At(value = "INVOKE",
                    target = "Lnet/minecraft/client/entity/EntityPlayerSP;getEntityBoundingBox()Lnet/minecraft/util/math/AxisAlignedBB;"),
            cancellable = true, require = 1)
    private void rotateFix$sendWalkingMotion(CallbackInfo ci) {
        MotionUpdateEvent event = FutureRotateCompatibility.takeWalkingEvent();
        if (event == null) {
            return;
        }

        EntityPlayerSP player = (EntityPlayerSP) (Object) this;
        if (!event.isModified()) {
            FutureRotateCompatibility.applyFutureMotion(player, event);
            return;
        }

        rotateFix$sendMovementPacket(player, (IEntityPlayerSP) player, event);
        Bus.EVENT_BUS.postReversed(new MotionUpdateEvent(Stage.POST, event), null);
        ci.cancel();
    }

    @Inject(method = "onUpdateWalkingPlayer", at = @At("RETURN"))
    private void rotateFix$followReported(CallbackInfo ci) {
        if (PingBypass.isConnected()) {
            return;
        }

        EntityPlayerSP player = (EntityPlayerSP) (Object) this;
        IEntityPlayerSP state = (IEntityPlayerSP) player;
        float yaw = state.getLastReportedYaw();
        float pitch = state.getLastReportedPitch();
        if (RenderRotations.isSpoofed(player, yaw, pitch)) {
            ((IRotationFollower) Managers.ROTATION).rotateFix$follow(yaw, pitch);
        }
    }

    @Unique
    private void rotateFix$sendMovementPacket(EntityPlayerSP player, IEntityPlayerSP state,
                                                     MotionUpdateEvent event) {
        double x = event.getX();
        double y = event.getY();
        double z = event.getZ();
        double dx = x - state.getLastReportedX();
        double dy = y - state.getLastReportedY();
        double dz = z - state.getLastReportedZ();
        float yaw = event.getYaw();
        float pitch = event.getPitch();
        boolean onGround = event.isOnGround();

        ++field_175168_bP;
        boolean moved = dx * dx + dy * dy + dz * dz > 9.0E-4D || field_175168_bP >= 20;
        boolean rotated = yaw != state.getLastReportedYaw() || pitch != state.getLastReportedPitch();
        if (player.func_184218_aH()) {
            player.field_71174_a.func_147297_a(new CPacketPlayer.PositionRotation(
                    player.field_70159_w, -999.0D, player.field_70179_y, yaw, pitch, onGround));
            moved = false;
        } else if (moved && rotated) {
            player.field_71174_a.func_147297_a(new CPacketPlayer.PositionRotation(x, y, z, yaw, pitch, onGround));
        } else if (moved) {
            player.field_71174_a.func_147297_a(new CPacketPlayer.Position(x, y, z, onGround));
        } else if (rotated) {
            player.field_71174_a.func_147297_a(new CPacketPlayer.Rotation(yaw, pitch, onGround));
        } else if (field_184841_cd != onGround) {
            player.field_71174_a.func_147297_a(new CPacketPlayer(onGround));
        }

        if (moved) {
            state.setLastReportedX(x);
            state.setLastReportedY(y);
            state.setLastReportedZ(z);
            field_175168_bP = 0;
        }
        if (rotated) {
            state.setLastReportedYaw(yaw);
            state.setLastReportedPitch(pitch);
        }

        field_184841_cd = onGround;
        field_189811_cr = Minecraft.func_71410_x().field_71474_y.field_189989_R;
    }
}
