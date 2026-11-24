package net.weaver.api.game.event.world;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.weaver.api.event.Event;

/**
 * Fired when an active creaking heart is about to spawn its creaking at night
 * ({@code CreakingHeartBlockEntity#spawnProtector}). Cancelable: no creaking this time.
 *
 * <p>Not a NeoForge event.</p>
 */
public final class CreakingSpawnEvent extends Event {
    private final ServerLevel level;
    private final BlockPos heartPos;

    public CreakingSpawnEvent(ServerLevel level, BlockPos heartPos) {
        super(true);
        this.level = level;
        this.heartPos = heartPos;
    }

    public ServerLevel level() {
        return level;
    }

    public BlockPos heartPos() {
        return heartPos;
    }
}
