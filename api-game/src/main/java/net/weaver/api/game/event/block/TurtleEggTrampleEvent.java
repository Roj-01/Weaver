package net.weaver.api.game.event.block;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.weaver.api.event.Event;

/**
 * Fired when an entity is about to break a turtle egg by walking or falling on it
 * ({@code TurtleEggBlock#destroyEgg}). Cancelable: the eggs stay.
 *
 * <p>Not a NeoForge event.</p>
 */
public final class TurtleEggTrampleEvent extends Event {
    private final Level level;
    private final BlockPos pos;
    private final BlockState state;
    private final Entity entity;

    public TurtleEggTrampleEvent(Level level, BlockPos pos, BlockState state, Entity entity) {
        super(true);
        this.level = level;
        this.pos = pos;
        this.state = state;
        this.entity = entity;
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

    public Entity entity() {
        return entity;
    }
}
