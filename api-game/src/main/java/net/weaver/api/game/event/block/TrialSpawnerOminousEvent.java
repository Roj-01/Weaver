package net.weaver.api.game.event.block;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.weaver.api.event.Event;

/**
 * Fired when a trial spawner is about to turn ominous because a player with Trial Omen is near
 * ({@code TrialSpawner#applyOminous}). Cancelable: it stays normal.
 *
 * <p>Not a NeoForge event.</p>
 */
public final class TrialSpawnerOminousEvent extends Event {
    private final ServerLevel level;
    private final BlockPos pos;

    public TrialSpawnerOminousEvent(ServerLevel level, BlockPos pos) {
        super(true);
        this.level = level;
        this.pos = pos;
    }

    public ServerLevel level() {
        return level;
    }

    /** The spawner. */
    public BlockPos pos() {
        return pos;
    }
}
