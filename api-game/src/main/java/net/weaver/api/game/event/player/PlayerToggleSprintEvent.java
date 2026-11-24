package net.weaver.api.game.event.player;

import net.minecraft.server.level.ServerPlayer;
import net.weaver.api.event.Event;

/**
 * Fired when a player's client asks to start or stop sprinting
 * ({@code ServerGamePacketListenerImpl#handlePlayerCommand}), only when it changes.
 * Cancelable: the server keeps the old state (the player's own client may still
 * show the change until it resyncs).
 *
 * <p>Not a NeoForge event.</p>
 */
public final class PlayerToggleSprintEvent extends Event {
    private final ServerPlayer player;
    private final boolean sprinting;

    public PlayerToggleSprintEvent(ServerPlayer player, boolean sprinting) {
        super(true);
        this.player = player;
        this.sprinting = sprinting;
    }

    public ServerPlayer player() {
        return player;
    }

    /** The state asked for. */
    public boolean sprinting() {
        return sprinting;
    }
}
