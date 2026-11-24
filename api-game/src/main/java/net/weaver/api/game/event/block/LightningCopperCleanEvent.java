package net.weaver.api.game.event.block;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.weaver.api.event.Event;

/**
 * Fired when lightning is about to scrape the oxidation off a copper block: the block it
 * strikes (or the one under a struck lightning rod) back to unaffected
 * ({@code LightningBolt#clearCopperOnLightningStrike}), and each copper block its random walk
 * then cleans one step ({@code LightningBolt#randomStepCleaningCopper}). The new state is
 * changeable. Cancelable: the block keeps its oxidation.
 *
 * <p>Not a NeoForge event.</p>
 */
public final class LightningCopperCleanEvent extends Event {
    private final Level level;
    private final BlockPos pos;
    private final BlockState state;
    private BlockState newState;
    private final boolean struck;

    public LightningCopperCleanEvent(Level level, BlockPos pos, BlockState state, BlockState newState, boolean struck) {
        super(true);
        this.level = level;
        this.pos = pos;
        this.state = state;
        this.newState = newState;
        this.struck = struck;
    }

    public Level level() {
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

    /** Whether this is the struck block ({@code false}: the random walk). */
    public boolean struck() {
        return struck;
    }
}
