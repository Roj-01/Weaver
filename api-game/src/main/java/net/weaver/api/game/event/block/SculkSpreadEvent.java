package net.weaver.api.game.event.block;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.weaver.api.event.Event;

/**
 * Fired when sculk spreading from a charge is about to change a block, outside world
 * generation: a block turned into sculk under a vein ({@code SculkVeinBlock#attemptPlaceSculk})
 * or a sculk sensor or shrieker growing on sculk ({@code SculkBlock#attemptUseCharge}). The new
 * state is changeable. Cancelable: the block stays (the charge is still used).
 *
 * <p>Not a NeoForge event.</p>
 */
public final class SculkSpreadEvent extends Event {
    /** What spreads. */
    public enum Kind {
        /** A block becomes sculk. */
        SCULK,
        /** A sensor or shrieker grows. */
        GROWTH
    }

    private final Level level;
    private final BlockPos pos;
    private final BlockState state;
    private BlockState newState;
    private final Kind kind;

    public SculkSpreadEvent(Level level, BlockPos pos, BlockState state, BlockState newState, Kind kind) {
        super(true);
        this.level = level;
        this.pos = pos;
        this.state = state;
        this.newState = newState;
        this.kind = kind;
    }

    public Level level() {
        return level;
    }

    public BlockPos pos() {
        return pos;
    }

    /** What is there now. */
    public BlockState state() {
        return state;
    }

    /** What it becomes. */
    public BlockState newState() {
        return newState;
    }

    /** Changes it; {@code null} is ignored. */
    public void setNewState(BlockState newState) {
        if (newState != null) {
            this.newState = newState;
        }
    }

    public Kind kind() {
        return kind;
    }
}
