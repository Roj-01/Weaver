package net.weaver.api.game.event.block;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.state.BlockState;
import net.weaver.api.event.Event;

/**
 * Fired when a weathering block is about to age one step on a random tick
 * ({@code ChangeOverTimeBlock#changeOverTime}): copper blocks, stairs, slabs, doors, trapdoors,
 * grates, bulbs, chests, golem statues, bars, chains, lanterns and lightning rods. The new
 * state is changeable. Cancelable: the block stays as it is.
 *
 * <p>Not a NeoForge event.</p>
 */
public final class BlockWeatheringEvent extends Event {
    private final ServerLevel level;
    private final BlockPos pos;
    private final BlockState state;
    private BlockState newState;

    public BlockWeatheringEvent(ServerLevel level, BlockPos pos, BlockState state, BlockState newState) {
        super(true);
        this.level = level;
        this.pos = pos;
        this.state = state;
        this.newState = newState;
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
}
