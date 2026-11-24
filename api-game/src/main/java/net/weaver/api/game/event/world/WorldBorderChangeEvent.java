package net.weaver.api.game.event.world;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.border.WorldBorder;
import net.weaver.api.event.Event;

/**
 * Fired when a level's world border is about to move or resize ({@code WorldBorder#setCenter},
 * {@code #setSize}, {@code #lerpSizeBetween}), from the worldborder command or a mod.
 * Cancelable: the border stays.
 *
 * <p>Not a NeoForge event.</p>
 */
public final class WorldBorderChangeEvent extends Event {
    /** What changes. */
    public enum Kind {
        /** The center moves. */
        CENTER,
        /** The size changes at once. */
        SIZE,
        /** The size changes over time. */
        LERP
    }

    private final ServerLevel level;
    private final WorldBorder border;
    private final Kind kind;
    private final double centerX;
    private final double centerZ;
    private final double size;
    private final long time;

    public WorldBorderChangeEvent(ServerLevel level, WorldBorder border, Kind kind, double centerX, double centerZ,
            double size, long time) {
        super(true);
        this.level = level;
        this.border = border;
        this.kind = kind;
        this.centerX = centerX;
        this.centerZ = centerZ;
        this.size = size;
        this.time = time;
    }

    public ServerLevel level() {
        return level;
    }

    public WorldBorder border() {
        return border;
    }

    public Kind kind() {
        return kind;
    }

    /** The new center (CENTER) or the current one. */
    public double centerX() {
        return centerX;
    }

    public double centerZ() {
        return centerZ;
    }

    /** The new or target size, or the current one. */
    public double size() {
        return size;
    }

    /** For LERP, how long the change takes in milliseconds; otherwise 0. */
    public long time() {
        return time;
    }
}
