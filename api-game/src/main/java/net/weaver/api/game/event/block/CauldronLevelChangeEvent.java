package net.weaver.api.game.event.block;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.weaver.api.event.Event;

/**
 * Fired when a cauldron is about to change by itself or lose a level
 * ({@link Cause#USE}: {@code LayeredCauldronBlock#lowerFillLevel}, which filling
 * a bottle, washing dye off armor and banners, and putting out a burning entity
 * use), when rain or snow fills it ({@link Cause#PRECIPITATION}), or when a
 * pointed dripstone drips into it ({@link Cause#DRIPSTONE}). Bucket fills and
 * empties are item interactions and are not reported here. Cancelable: the
 * cauldron stays as it is.
 *
 * <p>Not a NeoForge event.</p>
 */
public final class CauldronLevelChangeEvent extends Event {
    /** Why the cauldron changes. */
    public enum Cause {
        USE,
        PRECIPITATION,
        DRIPSTONE
    }

    private final Level level;
    private final BlockPos pos;
    private final BlockState state;
    private final BlockState newState;
    private final Cause cause;

    public CauldronLevelChangeEvent(Level level, BlockPos pos, BlockState state, BlockState newState, Cause cause) {
        super(true);
        this.level = level;
        this.pos = pos;
        this.state = state;
        this.newState = newState;
        this.cause = cause;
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

    /** The cauldron it would become (an empty cauldron when the last level goes). */
    public BlockState newState() {
        return newState;
    }

    public Cause cause() {
        return cause;
    }
}
