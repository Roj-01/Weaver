package net.weaver.api.game.event.player;

import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.weaver.api.event.Event;

/**
 * Fired when the server is about to disconnect a player who is in the world
 * ({@code ServerCommonPacketListenerImpl#disconnect} on the game connection):
 * {@code /kick}, bans, idle timeout, a duplicate login, illegal movement or
 * chat, and mods. Not fired while the server is stopping. The reason is
 * changeable. Cancelable: the player stays connected.
 *
 * <p>Not a NeoForge event.</p>
 */
public final class PlayerKickEvent extends Event {
    private final ServerPlayer player;
    private final Component originalReason;
    private Component reason;

    public PlayerKickEvent(ServerPlayer player, Component reason) {
        super(true);
        this.player = player;
        this.originalReason = reason;
        this.reason = reason;
    }

    public ServerPlayer player() {
        return player;
    }

    public Component originalReason() {
        return originalReason;
    }

    /** The message the player sees. */
    public Component reason() {
        return reason;
    }

    /** Changes the message; {@code null} is ignored. */
    public void setReason(Component reason) {
        if (reason != null) {
            this.reason = reason;
        }
    }
}
