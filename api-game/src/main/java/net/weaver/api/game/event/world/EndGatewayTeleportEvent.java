package net.weaver.api.game.event.world;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.portal.TeleportTransition;
import net.weaver.api.event.Event;

/**
 * Fired when an entity in an end gateway is about to be teleported
 * ({@code EndGatewayBlock#getPortalDestination}). Cancelable: it is not teleported.
 *
 * <p>Not a NeoForge event.</p>
 */
public final class EndGatewayTeleportEvent extends Event {
    private final ServerLevel level;
    private final BlockPos pos;
    private final Entity entity;
    private final TeleportTransition destination;

    public EndGatewayTeleportEvent(ServerLevel level, BlockPos pos, Entity entity, TeleportTransition destination) {
        super(true);
        this.level = level;
        this.pos = pos;
        this.entity = entity;
        this.destination = destination;
    }

    public ServerLevel level() {
        return level;
    }

    /** The gateway. */
    public BlockPos pos() {
        return pos;
    }

    public Entity entity() {
        return entity;
    }

    /** Where it would go. */
    public TeleportTransition destination() {
        return destination;
    }
}
