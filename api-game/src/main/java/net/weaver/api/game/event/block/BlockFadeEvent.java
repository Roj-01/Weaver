package net.weaver.api.game.event.block;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.weaver.api.event.Event;

/**
 * Fired when a block is about to fade away on its own: ice melting
 * ({@code IceBlock#melt}), a snow layer melting ({@code SnowLayerBlock#randomTick}),
 * grass or mycelium dying back to dirt ({@code SpreadingSnowyBlock#randomTick}),
 * dry farmland turning back to dirt ({@code FarmlandBlock#randomTick}), and coral
 * blocks, plants and fans dying out of water ({@code CoralBlock#tick} and the coral
 * plant and fan blocks).
 * Cancelable: the block stays as it is.
 *
 * <p>Not a NeoForge event.</p>
 */
public final class BlockFadeEvent extends Event {
    /** What makes the block fade. */
    public enum Cause {
        ICE_MELT,
        SNOW_MELT,
        GRASS_DECAY,
        FARMLAND_DRY,
        /** Coral out of water turning into dead coral. */
        CORAL_DEATH
    }

    private final Level level;
    private final BlockPos pos;
    private final BlockState state;
    private final BlockState newState;
    private final Cause cause;

    public BlockFadeEvent(Level level, BlockPos pos, BlockState state, BlockState newState, Cause cause) {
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

    /** The block that fades. */
    public BlockState state() {
        return state;
    }

    /** What it becomes (air for melting snow). */
    public BlockState newState() {
        return newState;
    }

    public Cause cause() {
        return cause;
    }
}
