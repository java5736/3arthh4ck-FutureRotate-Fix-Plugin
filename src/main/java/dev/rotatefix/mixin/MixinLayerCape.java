package dev.rotatefix.mixin;

import dev.rotatefix.RenderRotations;
import net.minecraft.client.entity.AbstractClientPlayer;
import net.minecraft.client.renderer.entity.layers.LayerCape;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(LayerCape.class)
public abstract class MixinLayerCape {
    @Redirect(method = "doRenderLayer(Lnet/minecraft/client/entity/AbstractClientPlayer;FFFFFFF)V",
            at = @At(value = "FIELD", target = "Lnet/minecraft/client/entity/AbstractClientPlayer;prevRenderYawOffset:F"))
    private float rotateFix$prevBodyYaw(AbstractClientPlayer player) {
        return RenderRotations.prevBodyYaw(player);
    }

    @Redirect(method = "doRenderLayer(Lnet/minecraft/client/entity/AbstractClientPlayer;FFFFFFF)V",
            at = @At(value = "FIELD", target = "Lnet/minecraft/client/entity/AbstractClientPlayer;renderYawOffset:F"))
    private float rotateFix$bodyYaw(AbstractClientPlayer player) {
        return RenderRotations.bodyYaw(player);
    }
}
