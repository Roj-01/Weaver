package net.weaver.api.game.event.block;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.weaver.api.event.Event;

/**
 * Fired when a block is about to form on its own: concrete powder hardening next to water
 * ({@code ConcretePowderBlock#onLand}, {@code #getStateForPlacement}, {@code #updateShape}) and
 * a snow golem leaving snow behind ({@code SnowGolem#aiStep}). The new state is changeable.
 * Cancelable: the block stays as it is.
 *
 * <p>Not a NeoForge event.</p>
 */
public final class BlockFormEvent extends Event {
    /** What forms the block. */
    public enum Cause {
        /** Concrete powder touching water. */
        CONCRETE_POWDER,
        /** A snow golem's trail. */
        SNOW_GOLEM
    }

    private final Level level;
    private final BlockPos pos;
    private final BlockState state;
    private BlockState newState;
    private final Entity entity;
    private final Cause cause;

    public BlockFormEvent(Level level, BlockPos pos, BlockState state, BlockState newState, Entity entity,
            Cause cause) {
        super(true);
        this.level = level;
        this.pos = pos;
        this.state = state;
        this.newState = newState;
        this.entity = entity;
        this.cause = cause;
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

    /** What forms. */
    public BlockState newState() {
        return newState;
    }

    /** Changes it; {@code null} is ignored. */
    public void setNewState(BlockState newState) {
        if (newState != null) {
            this.newState = newState;
        }
    }

    /** The snow golem, or {@code null}. */
    public Entity entity() {
        return entity;
    }

    public Cause cause() {
        return cause;
    }
}
