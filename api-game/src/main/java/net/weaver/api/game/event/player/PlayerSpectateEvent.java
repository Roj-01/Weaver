package net.weaver.api.game.event.player;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.weaver.api.event.Event;

/**
 * Fired when a player is about to start spectating an entity, or to stop and see through their
 * own eyes again ({@code ServerPlayer#setCamera}). Cancelable: the camera stays.
 *
 * <p>Not a NeoForge event.</p>
 */
public final class PlayerSpectateEvent extends Event {
    private final ServerPlayer player;
    private final Entity camera;
    private final Entity target;

    public PlayerSpectateEvent(ServerPlayer player, Entity camera, Entity target) {
        super(true);
        this.player = player;
        this.camera = camera;
        this.target = target;
    }

    public ServerPlayer player() {
        return player;
    }

    /** What the player sees through now. */
    public Entity camera() {
        return camera;
    }

    /** The entity to see through; the player itself when they stop spectating. */
    public Entity target() {
        return target;
    }
}
