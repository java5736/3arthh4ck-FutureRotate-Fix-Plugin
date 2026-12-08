package dev.rotatefix;

import me.earth.earthhack.api.event.bus.EventListener;
import me.earth.earthhack.api.event.bus.SubscriberImpl;
import me.earth.earthhack.api.event.bus.instance.Bus;
import me.earth.earthhack.api.event.events.Stage;
import me.earth.earthhack.api.plugin.Plugin;
import me.earth.earthhack.impl.event.events.network.MotionUpdateEvent;
import me.earth.earthhack.pingbypass.PingBypass;
import net.minecraft.client.entity.EntityPlayerSP;

import java.lang.reflect.Field;

public final class FutureRotateCompatibility extends SubscriberImpl implements Plugin {
    private static final String FUTURE_MOTION = "net.futureclient.client.event.player.MotionUpdateEvent";
    private static final ThreadLocal<MotionUpdateEvent> WALKING_EVENT = new ThreadLocal<>();

    private static boolean futureResolved;
    private static Field futureMotion;
    private static Field futureYaw;
    private static Field futurePitch;
    private static Field futureX;
    private static Field futureY;
    private static Field futureZ;
    private static Field futureOnGround;

    @Override
    public void load() {
        listeners.add(new EventListener<MotionUpdateEvent>(MotionUpdateEvent.class) {
            @Override
            public void invoke(MotionUpdateEvent event) {
                if (event.getStage() == Stage.PRE && !event.isPingBypass()) {
                    WALKING_EVENT.set(event);
                } else {
                    WALKING_EVENT.remove();
                }
            }
        });
        Bus.EVENT_BUS.subscribe(this);
    }

    public static MotionUpdateEvent takeWalkingEvent() {
        MotionUpdateEvent event = WALKING_EVENT.get();
        WALKING_EVENT.remove();
        if (event == null || event.isCancelled() || PingBypass.isConnected()) {
            return null;
        }
        return event;
    }

    public static void applyFutureMotion(EntityPlayerSP player, MotionUpdateEvent event) {
        resolveFuture();
        if (futureMotion == null) {
            return;
        }

        try {
            Object motion = futureMotion.get(player);
            if (motion == null) {
                return;
            }

            float yaw = futureYaw.getFloat(motion);
            float pitch = futurePitch.getFloat(motion);
            double x = futureX.getDouble(motion);
            double y = futureY.getDouble(motion);
            double z = futureZ.getDouble(motion);
            boolean onGround = futureOnGround.getBoolean(motion);
            if (yaw != event.getYaw()) {
                event.setYaw(yaw);
            }
            if (pitch != event.getPitch()) {
                event.setPitch(pitch);
            }
            if (x != event.getX()) {
                event.setX(x);
            }
            if (y != event.getY()) {
                event.setY(y);
            }
            if (z != event.getZ()) {
                event.setZ(z);
            }
            if (onGround != event.isOnGround()) {
                event.setOnGround(onGround);
            }
        } catch (ReflectiveOperationException | RuntimeException e) {
            futureMotion = null;
        }
    }

    private static void resolveFuture() {
        if (futureResolved) {
            return;
        }

        futureResolved = true;
        for (Class<?> type = EntityPlayerSP.class; type != null; type = type.getSuperclass()) {
            for (Field field : type.getDeclaredFields()) {
                if (!FUTURE_MOTION.equals(field.getType().getName())) {
                    continue;
                }

                try {
                    Class<?> motion = field.getType();
                    futureYaw = motion.getField("yaw");
                    futurePitch = motion.getField("pitch");
                    futureX = motion.getField("posX");
                    futureY = motion.getField("posY");
                    futureZ = motion.getField("posZ");
                    futureOnGround = motion.getField("onGround");
                    field.setAccessible(true);
                    futureMotion = field;
                } catch (ReflectiveOperationException | RuntimeException e) {
                    futureMotion = null;
                }
                return;
            }
        }
    }
}
