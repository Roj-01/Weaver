package net.weaver.api.game.event.block;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.weaver.api.event.Event;

/**
 * Fired when a sculk shrieker is about to try to summon a warden at warning level 4
 * ({@code SculkShriekerBlockEntity#trySummonWarden}). Cancelable: no warden comes.
 *
 * <p>Not a NeoForge event.</p>
 */
public final class WardenSummonEvent extends Event {
    private final ServerLevel level;
    private final BlockPos pos;
    private final int warningLevel;

    public WardenSummonEvent(ServerLevel level, BlockPos pos, int warningLevel) {
        super(true);
        this.level = level;
        this.pos = pos;
        this.warningLevel = warningLevel;
    }

    public ServerLevel level() {
        return level;
    }

    /** The shrieker. */
    public BlockPos pos() {
        return pos;
    }

    public int warningLevel() {
        return warningLevel;
    }
}
