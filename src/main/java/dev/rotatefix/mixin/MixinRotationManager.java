package dev.rotatefix.mixin;

import dev.rotatefix.IRotationFollower;
import me.earth.earthhack.impl.managers.minecraft.movement.RotationManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(value = RotationManager.class, remap = false)
public abstract class MixinRotationManager implements IRotationFollower {
    @Shadow
    private float renderYaw;

    @Shadow
    private float renderPitch;

    @Shadow
    private float renderYawOffset;

    @Shadow
    private float prevRenderYawOffset;

    @Shadow
    private float rotationYawHead;

    @Shadow
    private float getRenderYawOffset(float yaw, float offsetIn) {
        throw new AbstractMethodError();
    }

    @Override
    public void rotateFix$follow(float yaw, float pitch) {
        renderYawOffset = getRenderYawOffset(yaw, prevRenderYawOffset);
        rotationYawHead = yaw;
        renderYaw = yaw;
        renderPitch = pitch;
    }
}
