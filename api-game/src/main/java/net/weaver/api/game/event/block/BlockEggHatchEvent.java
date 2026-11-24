package net.weaver.api.game.event.block;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.state.BlockState;
import net.weaver.api.event.Event;

/**
 * Fired when a turtle egg or a sniffer egg is about to crack one more stage or hatch
 * ({@code TurtleEggBlock#randomTick}, {@code SnifferEggBlock#tick}). Cancelable: nothing
 * happens this time; a sniffer egg tries again after its usual delay.
 *
 * <p>Not a NeoForge event.</p>
 */
public final class BlockEggHatchEvent extends Event {
    /** Which egg. */
    public enum Kind {
        /** Turtle eggs. */
        TURTLE,
        /** A sniffer egg. */
        SNIFFER
    }

    private final ServerLevel level;
    private final BlockPos pos;
    private final BlockState state;
    private final int stage;
    private final boolean hatching;
    private final Kind kind;

    public BlockEggHatchEvent(ServerLevel level, BlockPos pos, BlockState state, int stage, boolean hatching,
            Kind kind) {
        super(true);
        this.level = level;
        this.pos = pos;
        this.state = state;
        this.stage = stage;
        this.hatching = hatching;
        this.kind = kind;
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

    /** The hatch stage now (0 to 2). */
    public int stage() {
        return stage;
    }

    /** Whether the eggs hatch into animals this time. */
    public boolean hatching() {
        return hatching;
    }

    public Kind kind() {
        return kind;
    }
}
