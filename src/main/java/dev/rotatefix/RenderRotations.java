package dev.rotatefix;

import me.earth.earthhack.api.cache.ModuleCache;
import me.earth.earthhack.impl.managers.Managers;
import me.earth.earthhack.impl.modules.Caches;
import me.earth.earthhack.impl.modules.player.spectate.Spectate;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

public final class RenderRotations {
    private static final ModuleCache<Spectate> SPECTATE = Caches.getModule(Spectate.class);

    private RenderRotations() {
    }

    public static boolean applies(Entity entity) {
        return entity instanceof EntityPlayerSP
                || SPECTATE.isEnabled() && entity.equals(SPECTATE.get().getFake());
    }

    public static float prevBodyYaw(EntityLivingBase entity) {
        return applies(entity) ? Managers.ROTATION.getPrevRenderYawOffset() : entity.field_70760_ar;
    }

    public static float bodyYaw(EntityLivingBase entity) {
        return applies(entity) ? Managers.ROTATION.getRenderYawOffset() : entity.field_70761_aq;
    }

    public static float prevHeadYaw(EntityLivingBase entity) {
        return applies(entity) ? Managers.ROTATION.getPrevRotationYawHead() : entity.field_70758_at;
    }

    public static float headYaw(EntityLivingBase entity) {
        return applies(entity) ? Managers.ROTATION.getRotationYawHead() : entity.field_70759_as;
    }

    public static float prevPitch(EntityLivingBase entity) {
        return applies(entity) ? Managers.ROTATION.getPrevPitch() : entity.field_70127_C;
    }

    public static float pitch(EntityLivingBase entity) {
        return applies(entity) ? Managers.ROTATION.getRenderPitch() : entity.field_70125_A;
    }

    public static Vec3d look(EntityLivingBase entity, float partialTicks) {
        if (!applies(entity)) {
            return entity.func_70676_i(partialTicks);
        }

        float yaw = prevHeadYaw(entity) + (headYaw(entity) - prevHeadYaw(entity)) * partialTicks;
        float pitch = prevPitch(entity) + (pitch(entity) - prevPitch(entity)) * partialTicks;
        float yawRad = -yaw * 0.017453292F - (float) Math.PI;
        float pitchRad = -pitch * 0.017453292F;
        float horizontal = -MathHelper.func_76134_b(pitchRad);
        return new Vec3d(MathHelper.func_76126_a(yawRad) * horizontal,
                MathHelper.func_76126_a(pitchRad),
                MathHelper.func_76134_b(yawRad) * horizontal);
    }

    public static boolean isSpoofed(EntityPlayerSP player, float yaw, float pitch) {
        return Math.abs(MathHelper.func_76142_g(yaw - player.field_70177_z)) > 0.01F
                || Math.abs(pitch - player.field_70125_A) > 0.01F;
    }
}
