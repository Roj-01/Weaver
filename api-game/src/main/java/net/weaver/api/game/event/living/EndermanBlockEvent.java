package net.weaver.api.game.event.living;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.monster.Enderman;
import net.minecraft.world.level.block.state.BlockState;
import net.weaver.api.event.Event;

/**
 * Fired when an enderman is about to pick up a block ({@link Kind#TAKE},
 * {@code Enderman.EndermanTakeBlockGoal#tick}) or put down the block it carries
 * ({@link Kind#PLACE}, {@code Enderman.EndermanLeaveBlockGoal#tick}).
 * Cancelable: the block and the enderman's hands stay as they are.
 *
 * <p>Not a NeoForge event.</p>
 */
public final class EndermanBlockEvent extends Event {
    private final Enderman enderman;
    private final BlockPos pos;
    private final BlockState state;
    private final Kind kind;

    public EndermanBlockEvent(Enderman enderman, BlockPos pos, BlockState state, Kind kind) {
        super(true);
        this.enderman = enderman;
        this.pos = pos;
        this.state = state;
        this.kind = kind;
    }

    public Enderman enderman() {
        return enderman;
    }

    public BlockPos pos() {
        return pos;
    }

    /** The block taken or placed. */
    public BlockState state() {
        return state;
    }

    public Kind kind() {
        return kind;
    }

    /** What the enderman does. */
    public enum Kind {
        TAKE,
        PLACE
    }
}
