package net.weaver.api.game.event.block;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.weaver.api.event.Event;

/**
 * Fired when a sponge is about to soak up the water around it
 * ({@code SpongeBlock#tryAbsorbWater}, when it is placed or a neighbor changes).
 * Cancelable: no water is removed and the sponge stays dry.
 *
 * <p>Not a NeoForge event.</p>
 */
public final class SpongeAbsorbEvent extends Event {
    private final Level level;
    private final BlockPos pos;

    public SpongeAbsorbEvent(Level level, BlockPos pos) {
        super(true);
        this.level = level;
        this.pos = pos;
    }

    public Level level() {
        return level;
    }

    public BlockPos pos() {
        return pos;
    }
}
