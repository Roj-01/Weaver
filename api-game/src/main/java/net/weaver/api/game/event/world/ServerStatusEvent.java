package net.weaver.api.game.event.world;

import java.util.Optional;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.status.ServerStatus;
import net.minecraft.server.MinecraftServer;
import net.weaver.api.event.Event;

/**
 * Fired when the server builds the status it answers server-list pings with
 * ({@code MinecraftServer#buildServerStatus}; vanilla rebuilds it at most every
 * five seconds, {@code MinecraftServer#invalidateStatus} forces a rebuild).
 * Listeners can replace the message of the day, the player counts and sample,
 * or the whole status. Not cancelable.
 *
 * <p>Not a NeoForge event.</p>
 */
public final class ServerStatusEvent extends Event {
    private final MinecraftServer server;
    private ServerStatus status;

    public ServerStatusEvent(MinecraftServer server, ServerStatus status) {
        super(false);
        this.server = server;
        this.status = status;
    }

    public MinecraftServer server() {
        return server;
    }

    public ServerStatus status() {
        return status;
    }

    /** Replaces the whole status; {@code null} is ignored. */
    public void setStatus(ServerStatus status) {
        if (status != null) {
            this.status = status;
        }
    }

    /** Replaces the message of the day. */
    public void setDescription(Component description) {
        if (description != null) {
            ServerStatus s = this.status;
            this.status = new ServerStatus(description, s.players(), s.version(), s.favicon(), s.enforcesSecureChat());
        }
    }

    /** Replaces the player counts and sample; an empty value hides them ("???" in the list). */
    public void setPlayers(Optional<ServerStatus.Players> players) {
        if (players != null) {
            ServerStatus s = this.status;
            this.status = new ServerStatus(s.description(), players, s.version(), s.favicon(), s.enforcesSecureChat());
        }
    }
}
