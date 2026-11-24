package net.weaver.api.game.event.support;

import net.minecraft.server.level.ServerLevel;

/**
 * Implemented on {@code WorldBorder} by Weaver's event mixins: the server level a border belongs to, set
 * when the level hands the border out, so {@code WorldBorderChangeEvent} fires only for real level borders.
 */
public interface WorldBorderOwner {
    /** The owning server level, or {@code null} for a client or detached border. */
    ServerLevel weaver$level();

    void weaver$setLevel(ServerLevel level);
}
