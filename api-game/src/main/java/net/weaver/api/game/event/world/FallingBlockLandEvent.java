package net.weaver.api.game.event.world;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.item.FallingBlockEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.weaver.api.event.Event;

/**
 * Fired when a falling block entity is about to turn back into a block where it
 * landed ({@code FallingBlockEntity#tick}, before the block is placed).
 * Cancelable: the block is not placed; the entity then breaks as it does when
 * it cannot land (it drops as an item when the game rules allow it).
 *
 * <p>Not a NeoForge event.</p>
 */
public final class FallingBlockLandEvent extends Event {
    private final Level level;
    private final FallingBlockEntity entity;
    private final BlockPos pos;
    private final BlockState state;

    public FallingBlockLandEvent(Level level, FallingBlockEntity entity, BlockPos pos, BlockState state) {
        super(true);
        this.level = level;
        this.entity = entity;
        this.pos = pos;
        this.state = state;
    }

    public Level level() {
        return level;
    }

    public FallingBlockEntity entity() {
        return entity;
    }

    public BlockPos pos() {
        return pos;
    }

    /** The block that would be placed. */
    public BlockState state() {
        return state;
    }
}
