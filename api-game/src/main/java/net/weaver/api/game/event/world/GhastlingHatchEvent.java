package net.weaver.api.game.event.world;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.state.BlockState;
import net.weaver.api.event.Event;

/**
 * Fired when a fully hydrated dried ghast block is about to turn into a ghastling (a baby happy
 * ghast) ({@code DriedGhastBlock#spawnGhastling}). Cancelable: no ghastling, the block stays.
 *
 * <p>Not a NeoForge event.</p>
 */
public final class GhastlingHatchEvent extends Event {
    private final ServerLevel level;
    private final BlockPos pos;
    private final BlockState state;

    public GhastlingHatchEvent(ServerLevel level, BlockPos pos, BlockState state) {
        super(true);
        this.level = level;
        this.pos = pos;
        this.state = state;
    }

    public ServerLevel level() {
        return level;
    }

    public BlockPos pos() {
        return pos;
    }

    public BlockState state() {
        return state;
    }
}
