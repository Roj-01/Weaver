package net.weaver.api.game.event.world;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.weaver.api.event.Event;

/**
 * Fired when the wandering trader is about to spawn near a player
 * ({@code WanderingTraderSpawner#spawn}). Cancelable: no trader (and no llamas) this time.
 *
 * <p>Not a NeoForge event.</p>
 */
public final class WanderingTraderSpawnEvent extends Event {
    private final ServerLevel level;
    private final BlockPos pos;
    private final Player player;

    public WanderingTraderSpawnEvent(ServerLevel level, BlockPos pos, Player player) {
        super(true);
        this.level = level;
        this.pos = pos;
        this.player = player;
    }

    public ServerLevel level() {
        return level;
    }

    /** Where it would spawn. */
    public BlockPos pos() {
        return pos;
    }

    /** The player it comes to. */
    public Player player() {
        return player;
    }
}
