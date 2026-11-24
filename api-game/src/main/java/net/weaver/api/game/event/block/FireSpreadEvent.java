package net.weaver.api.game.event.block;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.state.BlockState;
import net.weaver.api.event.Event;

/**
 * Fired when a fire block is about to light a new fire around it
 * ({@code FireBlock#tick}, before the new fire is placed). Cancelable: no fire
 * is placed there.
 *
 * <p>Not a NeoForge event.</p>
 */
public final class FireSpreadEvent extends Event {
    private final ServerLevel level;
    private final BlockPos source;
    private final BlockPos target;
    private final BlockState fire;

    public FireSpreadEvent(ServerLevel level, BlockPos source, BlockPos target, BlockState fire) {
        super(true);
        this.level = level;
        this.source = source;
        this.target = target;
        this.fire = fire;
    }

    public ServerLevel level() {
        return level;
    }

    /** The fire that spreads. */
    public BlockPos source() {
        return source;
    }

    /** Where the new fire would be placed. */
    public BlockPos target() {
        return target;
    }

    /** The fire state that would be placed. */
    public BlockState fire() {
        return fire;
    }
}
