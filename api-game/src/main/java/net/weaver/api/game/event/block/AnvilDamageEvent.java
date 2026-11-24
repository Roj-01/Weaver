package net.weaver.api.game.event.block;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.weaver.api.event.Event;

/**
 * Fired when an anvil is about to be damaged a step or break, after use
 * ({@code AnvilMenu#onTake}) or when it lands from a fall
 * ({@code FallingBlockEntity#causeFallDamage}). The new state is changeable. Cancelable: the
 * anvil stays as it is.
 *
 * <p>Not a NeoForge event.</p>
 */
public final class AnvilDamageEvent extends Event {
    /** What damages the anvil. */
    public enum Cause {
        /** Repairing or renaming on it. */
        USE,
        /** Landing from a fall. */
        FALL
    }

    private final Level level;
    private final BlockPos pos;
    private final BlockState state;
    private BlockState newState;
    private final Entity entity;
    private final Cause cause;

    public AnvilDamageEvent(Level level, BlockPos pos, BlockState state, BlockState newState, Entity entity,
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

    public BlockState state() {
        return state;
    }

    /** The damaged anvil, or {@code null} when it breaks. */
    public BlockState newState() {
        return newState;
    }

    /** Changes it; {@code null} is allowed. */
    public void setNewState(BlockState newState) {
        this.newState = newState;
    }

    /** The player or the falling anvil. */
    public Entity entity() {
        return entity;
    }

    public Cause cause() {
        return cause;
    }
}
