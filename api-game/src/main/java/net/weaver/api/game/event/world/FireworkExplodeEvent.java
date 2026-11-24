package net.weaver.api.game.event.world;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.projectile.FireworkRocketEntity;
import net.weaver.api.event.Event;

/**
 * Fired when a firework rocket is about to explode ({@code FireworkRocketEntity#explode}),
 * at the end of its flight or when it hits something. Cancelable: the rocket
 * is removed without its burst, sound or damage.
 *
 * <p>Not a NeoForge event.</p>
 */
public final class FireworkExplodeEvent extends Event {
    private final ServerLevel level;
    private final FireworkRocketEntity rocket;

    public FireworkExplodeEvent(ServerLevel level, FireworkRocketEntity rocket) {
        super(true);
        this.level = level;
        this.rocket = rocket;
    }

    public ServerLevel level() {
        return level;
    }

    public FireworkRocketEntity rocket() {
        return rocket;
    }
}
