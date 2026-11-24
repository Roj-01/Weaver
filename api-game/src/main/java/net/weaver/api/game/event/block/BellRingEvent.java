package net.weaver.api.game.event.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.weaver.api.event.Event;

/**
 * Fired when a bell is about to ring ({@code BellBlock#attemptToRing}): hit by a
 * player or projectile, or by redstone. Cancelable: the bell stays silent and
 * raiders are not revealed.
 *
 * <p>Not a NeoForge event.</p>
 */
public final class BellRingEvent extends Event {
    private final Level level;
    private final BlockPos pos;
    private final Direction direction;
    private final Entity ringer;

    public BellRingEvent(Level level, BlockPos pos, Direction direction, Entity ringer) {
        super(true);
        this.level = level;
        this.pos = pos;
        this.direction = direction;
        this.ringer = ringer;
    }

    public Level level() {
        return level;
    }

    public BlockPos pos() {
        return pos;
    }

    /** The side that was hit, or {@code null} (the bell's facing is used). */
    public Direction direction() {
        return direction;
    }

    /** Who rang it, or {@code null} for redstone. */
    public Entity ringer() {
        return ringer;
    }
}
