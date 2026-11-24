package net.weaver.api.game.event.block;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.weaver.api.event.Event;

/**
 * Fired when a conduit is about to turn on (its prismarine frame is complete and it is in
 * water) or off ({@code ConduitBlockEntity#serverTick}, checked every 40 ticks). Cancelable: it
 * stays as it was.
 *
 * <p>Not a NeoForge event.</p>
 */
public final class ConduitActivateEvent extends Event {
    private final Level level;
    private final BlockPos pos;
    private final boolean active;
    private final int frameBlocks;

    public ConduitActivateEvent(Level level, BlockPos pos, boolean active, int frameBlocks) {
        super(true);
        this.level = level;
        this.pos = pos;
        this.active = active;
        this.frameBlocks = frameBlocks;
    }

    public Level level() {
        return level;
    }

    public BlockPos pos() {
        return pos;
    }

    /** Whether it turns on (true) or off (false). */
    public boolean active() {
        return active;
    }

    /** How many frame blocks it found. */
    public int frameBlocks() {
        return frameBlocks;
    }
}
