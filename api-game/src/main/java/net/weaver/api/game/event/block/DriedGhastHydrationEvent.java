package net.weaver.api.game.event.block;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.state.BlockState;
import net.weaver.api.event.Event;

/**
 * Fired when a dried ghast block gets wetter in water or dries out of it
 * ({@code DriedGhastBlock#tick} and {@code #tickWaterlogged}). The new hydration level is
 * changeable (0 to 3). Cancelable: the block keeps its hydration.
 *
 * <p>Not a NeoForge event.</p>
 */
public final class DriedGhastHydrationEvent extends Event {
    private final ServerLevel level;
    private final BlockPos pos;
    private final BlockState state;
    private final int oldHydration;
    private int newHydration;

    public DriedGhastHydrationEvent(ServerLevel level, BlockPos pos, BlockState state, int oldHydration,
            int newHydration) {
        super(true);
        this.level = level;
        this.pos = pos;
        this.state = state;
        this.oldHydration = oldHydration;
        this.newHydration = newHydration;
    }

    public ServerLevel level() {
        return level;
    }

    public BlockPos pos() {
        return pos;
    }

    /** The block before the change. */
    public BlockState state() {
        return state;
    }

    public int oldHydration() {
        return oldHydration;
    }

    /** The hydration level it changes to. */
    public int newHydration() {
        return newHydration;
    }

    /** Changes it; clamped to 0..3. */
    public void setNewHydration(int newHydration) {
        this.newHydration = Math.max(0, Math.min(3, newHydration));
    }
}
