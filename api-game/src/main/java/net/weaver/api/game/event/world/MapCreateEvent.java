package net.weaver.api.game.event.world;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.maps.MapId;
import net.minecraft.world.level.saveddata.maps.MapItemSavedData;
import net.weaver.api.event.Event;

/**
 * Fired when map data is created: a new map ({@code MapItem#create}), a zoomed-out copy or a
 * locked copy from a cartography table ({@code MapItem#scaleMap}, {@code #lockMap}).
 *
 * <p>Not a NeoForge event.</p>
 */
public final class MapCreateEvent extends Event {
    /** Why the map data is made. */
    public enum Cause {
        /** A new map. */
        NEW,
        /** A zoomed-out copy. */
        SCALE,
        /** A locked copy. */
        LOCK
    }

    private final ServerLevel level;
    private final MapId mapId;
    private final MapItemSavedData data;
    private final Cause cause;

    public MapCreateEvent(ServerLevel level, MapId mapId, MapItemSavedData data, Cause cause) {
        super(false);
        this.level = level;
        this.mapId = mapId;
        this.data = data;
        this.cause = cause;
    }

    public ServerLevel level() {
        return level;
    }

    public MapId mapId() {
        return mapId;
    }

    public MapItemSavedData data() {
        return data;
    }

    public Cause cause() {
        return cause;
    }
}
