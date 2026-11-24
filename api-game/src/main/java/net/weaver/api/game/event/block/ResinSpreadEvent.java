package net.weaver.api.game.event.block;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.state.BlockState;
import net.weaver.api.event.Event;

/**
 * Fired when a creaking heart is about to grow resin on the logs around it after its creaking
 * was hurt ({@code CreakingHeartBlockEntity#spreadResin}). The new state is changeable.
 * Cancelable: no resin there.
 *
 * <p>Not a NeoForge event.</p>
 */
public final class ResinSpreadEvent extends Event {
    private final ServerLevel level;
    private final BlockPos pos;
    private BlockState newState;

    public ResinSpreadEvent(ServerLevel level, BlockPos pos, BlockState newState) {
        super(true);
        this.level = level;
        this.pos = pos;
        this.newState = newState;
    }

    public ServerLevel level() {
        return level;
    }

    /** Where the resin clump goes. */
    public BlockPos pos() {
        return pos;
    }

    /** The resin clump state. */
    public BlockState newState() {
        return newState;
    }

    /** Changes it; {@code null} is ignored. */
    public void setNewState(BlockState newState) {
        if (newState != null) {
            this.newState = newState;
        }
    }
}
