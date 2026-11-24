package net.weaver.api.game.event.support;

import net.minecraft.server.MinecraftServer;
import net.weaver.api.event.LogicalSide;
import net.weaver.api.game.event.world.WeatherChangeEvent;

/** Posts {@link WeatherChangeEvent} for the weather hooks. Internal. */
public final class WeatherEvents {
    private WeatherEvents() {
    }

    /**
     * Whether the weather flag may change from {@code from} to {@code to}. Posts only when the
     * value actually changes and someone listens.
     */
    public static boolean allowed(MinecraftServer server, WeatherChangeEvent.Kind kind, boolean from, boolean to,
                                  WeatherChangeEvent.Cause cause) {
        if (from == to || !GameEvents.hasListeners(WeatherChangeEvent.class)) {
            return true;
        }
        return !GameEvents.canceled(GameEvents.post(new WeatherChangeEvent(server, kind, to, cause), LogicalSide.SERVER));
    }
}
