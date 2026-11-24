package net.weaver.api.game.event.block;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.properties.Tilt;
import net.weaver.api.event.Event;

/**
 * Fired when a big dripleaf is about to tilt, from an entity standing on it, a projectile, or
 * the next step of a tilt, or to spring back up
 * ({@code BigDripleafBlock#setTiltAndScheduleTick}, {@code #resetTilt}). Cancelable: it stays
 * as it is (a canceled spring-back leaves it tilted until a redstone signal or another tilt
 * resets it).
 *
 * <p>Not a NeoForge event.</p>
 */
public final class BigDripleafTiltEvent extends Event {
    private final Level level;
    private final BlockPos pos;
    private final Tilt from;
    private final Tilt to;

    public BigDripleafTiltEvent(Level level, BlockPos pos, Tilt from, Tilt to) {
        super(true);
        this.level = level;
        this.pos = pos;
        this.from = from;
        this.to = to;
    }

    public Level level() {
        return level;
    }

    public BlockPos pos() {
        return pos;
    }

    public Tilt from() {
        return from;
    }

    public Tilt to() {
        return to;
    }
}
