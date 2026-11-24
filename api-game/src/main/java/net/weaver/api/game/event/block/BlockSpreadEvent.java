package net.weaver.api.game.event.block;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.state.BlockState;
import net.weaver.api.event.Event;

/**
 * Fired when grass or mycelium is about to spread onto a nearby dirt block
 * ({@code SpreadingSnowyBlock#randomTick}). Cancelable: the dirt stays.
 *
 * <p>Not a NeoForge event.</p>
 */
public final class BlockSpreadEvent extends Event {
    private final ServerLevel level;
    private final BlockPos source;
    private final BlockPos target;
    private final BlockState newState;

    public BlockSpreadEvent(ServerLevel level, BlockPos source, BlockPos target, BlockState newState) {
        super(true);
        this.level = level;
        this.source = source;
        this.target = target;
        this.newState = newState;
    }

    public ServerLevel level() {
        return level;
    }

    /** The spreading block. */
    public BlockPos source() {
        return source;
    }

    /** The block that would change. */
    public BlockPos target() {
        return target;
    }

    /** What the target would become. */
    public BlockState newState() {
        return newState;
    }
}
