package net.weaver.api.game.event.block;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.weaver.api.event.Event;

/**
 * Fired when a dragon egg is about to teleport after a player hits or uses it
 * ({@code DragonEggBlock#teleport}). Cancelable: it stays.
 *
 * <p>Not a NeoForge event.</p>
 */
public final class DragonEggTeleportEvent extends Event {
    private final Level level;
    private final BlockPos pos;
    private final BlockPos target;

    public DragonEggTeleportEvent(Level level, BlockPos pos, BlockPos target) {
        super(true);
        this.level = level;
        this.pos = pos;
        this.target = target;
    }

    public Level level() {
        return level;
    }

    public BlockPos pos() {
        return pos;
    }

    /** Where it would go. */
    public BlockPos target() {
        return target;
    }
}
