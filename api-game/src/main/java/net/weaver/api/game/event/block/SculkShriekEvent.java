package net.weaver.api.game.event.block;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.weaver.api.event.Event;

/**
 * Fired when a sculk shrieker is about to shriek ({@code SculkShriekerBlockEntity#shriek}).
 * Cancelable: it stays quiet.
 *
 * <p>Not a NeoForge event.</p>
 */
public final class SculkShriekEvent extends Event {
    private final ServerLevel level;
    private final BlockPos pos;
    private final Entity source;
    private final int warningLevel;

    public SculkShriekEvent(ServerLevel level, BlockPos pos, Entity source, int warningLevel) {
        super(true);
        this.level = level;
        this.pos = pos;
        this.source = source;
        this.warningLevel = warningLevel;
    }

    public ServerLevel level() {
        return level;
    }

    public BlockPos pos() {
        return pos;
    }

    /** Who set it off, or {@code null}. */
    public Entity source() {
        return source;
    }

    /** The warning level (0 to 4). */
    public int warningLevel() {
        return warningLevel;
    }
}
