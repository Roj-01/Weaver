package net.weaver.api.game.event.block;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.state.BlockState;
import net.weaver.api.event.Event;

/**
 * Fired when sand, gravel, an anvil, concrete powder or any other falling block
 * is about to start falling ({@code FallingBlock#tick}, before the falling
 * entity is created). Cancelable: the block stays where it is.
 *
 * <p>Not a NeoForge event.</p>
 */
public final class BlockFallEvent extends Event {
    private final ServerLevel level;
    private final BlockPos pos;
    private final BlockState state;

    public BlockFallEvent(ServerLevel level, BlockPos pos, BlockState state) {
        super(true);
        this.level = level;
        this.pos = pos;
        this.state = state;
    }

    public ServerLevel level() {
        return level;
    }

    public BlockPos pos() {
        return pos;
    }

    public BlockState state() {
        return state;
    }
}
