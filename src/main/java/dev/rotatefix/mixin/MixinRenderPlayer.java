package dev.rotatefix.mixin;

import dev.rotatefix.RenderRotations;
import net.minecraft.client.entity.AbstractClientPlayer;
import net.minecraft.client.renderer.entity.RenderPlayer;
import net.minecraft.util.math.Vec3d;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(RenderPlayer.class)
public abstract class MixinRenderPlayer {
    @Unique
    private final float[] rotateFix$rotations = new float[6];

    @Unique
    private boolean rotateFix$saved;

    @Inject(method = "doRender(Lnet/minecraft/client/entity/AbstractClientPlayer;DDDFF)V",
            at = @At(value = "INVOKE",
                    target = "Lnet/minecraft/client/renderer/entity/RenderLivingBase;doRender(Lnet/minecraft/entity/EntityLivingBase;DDDFF)V",
                    shift = At.Shift.BEFORE))
    private void rotateFix$saveRotations(AbstractClientPlayer player, double x, double y, double z,
                                               float entityYaw, float partialTicks, CallbackInfo ci) {
        rotateFix$saved = RenderRotations.applies(player);
        if (rotateFix$saved) {
            rotateFix$rotations[0] = player.field_70760_ar;
            rotateFix$rotations[1] = player.field_70761_aq;
            rotateFix$rotations[2] = player.field_70758_at;
            rotateFix$rotations[3] = player.field_70759_as;
            rotateFix$rotations[4] = player.field_70127_C;
            rotateFix$rotations[5] = player.field_70125_A;
        }
    }

    @Inject(method = "doRender(Lnet/minecraft/client/entity/AbstractClientPlayer;DDDFF)V",
            at = @At(value = "INVOKE",
                    target = "Lnet/minecraft/client/renderer/entity/RenderLivingBase;doRender(Lnet/minecraft/entity/EntityLivingBase;DDDFF)V",
                    shift = At.Shift.AFTER))
    private void rotateFix$restoreRotations(AbstractClientPlayer player, double x, double y, double z,
                                                  float entityYaw, float partialTicks, CallbackInfo ci) {
        if (rotateFix$saved) {
            rotateFix$saved = false;
            player.field_70760_ar = rotateFix$rotations[0];
            player.field_70761_aq = rotateFix$rotations[1];
            player.field_70758_at = rotateFix$rotations[2];
            player.field_70759_as = rotateFix$rotations[3];
            player.field_70127_C = rotateFix$rotations[4];
            player.field_70125_A = rotateFix$rotations[5];
        }
    }

    @Redirect(method = "applyRotations(Lnet/minecraft/client/entity/AbstractClientPlayer;FFF)V",
            at = @At(value = "FIELD", target = "Lnet/minecraft/client/entity/AbstractClientPlayer;rotationPitch:F"))
    private float rotateFix$elytraPitch(AbstractClientPlayer player) {
        return RenderRotations.pitch(player);
    }

    @Redirect(method = "applyRotations(Lnet/minecraft/client/entity/AbstractClientPlayer;FFF)V",
            at = @At(value = "INVOKE",
                    target = "Lnet/minecraft/client/entity/AbstractClientPlayer;getLook(F)Lnet/minecraft/util/math/Vec3d;"))
    private Vec3d rotateFix$elytraLook(AbstractClientPlayer player, float partialTicks) {
        return RenderRotations.look(player, partialTicks);
    }
}
