package net.weaver.api.game.event.player;

import com.mojang.authlib.GameProfile;
import java.util.UUID;
import net.minecraft.network.protocol.common.ServerboundResourcePackPacket;
import net.weaver.api.event.Event;

/**
 * Fired when a client answers a server resource pack: accepted, downloaded, loaded, declined or
 * failed ({@code ServerCommonPacketListenerImpl#handleResourcePackResponse}), during
 * configuration or play.
 *
 * <p>Not a NeoForge event.</p>
 */
public final class ResourcePackStatusEvent extends Event {
    private final GameProfile profile;
    private final UUID packId;
    private final ServerboundResourcePackPacket.Action action;

    public ResourcePackStatusEvent(GameProfile profile, UUID packId, ServerboundResourcePackPacket.Action action) {
        super(false);
        this.profile = profile;
        this.packId = packId;
        this.action = action;
    }

    /** The player who answered. */
    public GameProfile profile() {
        return profile;
    }

    public UUID packId() {
        return packId;
    }

    public ServerboundResourcePackPacket.Action action() {
        return action;
    }
}
