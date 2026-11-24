package net.weaver.api.game.event.block;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.state.BlockState;
import net.weaver.api.event.Event;

/**
 * Fired when a leaves block that is too far from a log is about to decay
 * ({@code LeavesBlock#randomTick}, before its drops and removal). Cancelable:
 * a canceled event keeps the leaves (they are checked again on a later random tick).
 *
 * <p>Not a NeoForge event.</p>
 */
public final class LeavesDecayEvent extends Event {
    private final ServerLevel level;
    private final BlockPos pos;
    private final BlockState state;

    public LeavesDecayEvent(ServerLevel level, BlockPos pos, BlockState state) {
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
