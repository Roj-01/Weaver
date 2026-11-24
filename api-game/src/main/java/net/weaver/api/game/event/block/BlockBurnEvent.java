package net.weaver.api.game.event.block;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.weaver.api.event.Event;

/**
 * Fired when fire is about to destroy a flammable block next to it
 * ({@code FireBlock#checkBurnOut}, after the burn chance passed and before the
 * block is replaced by fire or removed, and before TNT there is primed).
 * Cancelable: a canceled event keeps the block.
 *
 * <p>Not a NeoForge event.</p>
 */
public final class BlockBurnEvent extends Event {
    private final Level level;
    private final BlockPos pos;
    private final BlockState state;

    public BlockBurnEvent(Level level, BlockPos pos, BlockState state) {
        super(true);
        this.level = level;
        this.pos = pos;
        this.state = state;
    }

    public Level level() {
        return level;
    }

    /** The burning block's position. */
    public BlockPos pos() {
        return pos;
    }

    /** The block about to burn away. */
    public BlockState state() {
        return state;
    }
}
