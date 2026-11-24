package net.weaver.api.game.event.world;

import net.minecraft.server.MinecraftServer;
import net.weaver.api.event.Event;

/**
 * Fired when rain or thunder is about to start or stop: the natural weather
 * cycle ({@code ServerLevel#advanceWeatherCycle}), everyone waking up after
 * sleeping through it ({@code ServerLevel#resetWeatherCycle}), and the
 * {@code /weather} command ({@code MinecraftServer#setWeatherParameters}).
 * Fired only when the state actually changes. Cancelable: the weather stays as
 * it is (the cycle tries again when its timer runs out).
 *
 * <p>Not a NeoForge event.</p>
 */
public final class WeatherChangeEvent extends Event {
    /** Which weather flag changes. */
    public enum Kind {
        RAIN,
        THUNDER
    }

    /** Why it changes. */
    public enum Cause {
        NATURAL,
        SLEEP,
        COMMAND
    }

    private final MinecraftServer server;
    private final Kind kind;
    private final boolean to;
    private final Cause cause;

    public WeatherChangeEvent(MinecraftServer server, Kind kind, boolean to, Cause cause) {
        super(true);
        this.server = server;
        this.kind = kind;
        this.to = to;
        this.cause = cause;
    }

    public MinecraftServer server() {
        return server;
    }

    public Kind kind() {
        return kind;
    }

    /** {@code true} when rain or thunder starts, {@code false} when it stops. */
    public boolean starting() {
        return to;
    }

    public Cause cause() {
        return cause;
    }
}
