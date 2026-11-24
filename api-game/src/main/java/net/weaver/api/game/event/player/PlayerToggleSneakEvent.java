package net.weaver.api.game.event.player;

import net.minecraft.server.level.ServerPlayer;
import net.weaver.api.event.Event;

/**
 * Fired when a player's client starts or stops sneaking
 * ({@code ServerGamePacketListenerImpl#handlePlayerInput}), only when it changes.
 * Cancelable: the server keeps the old state (the player's own client may still
 * show the change until it resyncs).
 *
 * <p>Not a NeoForge event.</p>
 */
public final class PlayerToggleSneakEvent extends Event {
    private final ServerPlayer player;
    private final boolean sneaking;

    public PlayerToggleSneakEvent(ServerPlayer player, boolean sneaking) {
        super(true);
        this.player = player;
        this.sneaking = sneaking;
    }

    public ServerPlayer player() {
        return player;
    }

    /** The state asked for. */
    public boolean sneaking() {
        return sneaking;
    }
}
