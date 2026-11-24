package net.weaver.api.game.event.world;

import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.clock.ClockTimeMarker;
import net.minecraft.world.clock.WorldClock;
import net.weaver.api.event.Event;

/**
 * Fired when a world clock (the time of day) is about to be set, moved, jumped to a time
 * marker, paused or sped up ({@code ServerClockManager#setTotalTicks}, {@code #addTicks},
 * {@code #moveToTimeMarker}, {@code #setPaused}, {@code #setRate}): the time command, sleeping
 * through the night and mods. Cancelable: the clock stays as it is.
 *
 * <p>Not a NeoForge event.</p>
 */
public final class WorldClockChangeEvent extends Event {
    /** What changes. */
    public enum Kind {
        /** The total ticks are set. */
        SET,
        /** Ticks are added. */
        ADD,
        /** The clock jumps to a time marker. */
        MARKER,
        /** The clock is paused or resumed. */
        PAUSE,
        /** The clock speed changes. */
        RATE
    }

    private final Holder<WorldClock> clock;
    private final Kind kind;
    private final long ticks;
    private final ResourceKey<ClockTimeMarker> marker;
    private final boolean paused;
    private final float rate;

    public WorldClockChangeEvent(Holder<WorldClock> clock, Kind kind, long ticks,
            ResourceKey<ClockTimeMarker> marker, boolean paused, float rate) {
        super(true);
        this.clock = clock;
        this.kind = kind;
        this.ticks = ticks;
        this.marker = marker;
        this.paused = paused;
        this.rate = rate;
    }

    public Holder<WorldClock> clock() {
        return clock;
    }

    public Kind kind() {
        return kind;
    }

    /** For SET the new total, for ADD the ticks added. */
    public long ticks() {
        return ticks;
    }

    /** For MARKER the time marker, otherwise {@code null}. */
    public ResourceKey<ClockTimeMarker> marker() {
        return marker;
    }

    /** For PAUSE whether it pauses. */
    public boolean paused() {
        return paused;
    }

    /** For RATE the new speed. */
    public float rate() {
        return rate;
    }
}
