package net.weaver.api.game.event.block;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.state.BlockState;
import net.weaver.api.event.Event;

/**
 * Fired when a redstone pulse is about to switch a copper bulb on or off
 * ({@code CopperBulbBlock#checkAndFlip}). Cancelable: the light stays as it was (the bulb still
 * records the signal).
 *
 * <p>Not a NeoForge event.</p>
 */
public final class CopperBulbToggleEvent extends Event {
    private final ServerLevel level;
    private final BlockPos pos;
    private final BlockState state;
    private final boolean lit;

    public CopperBulbToggleEvent(ServerLevel level, BlockPos pos, BlockState state, boolean lit) {
        super(true);
        this.level = level;
        this.pos = pos;
        this.state = state;
        this.lit = lit;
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

    /** Whether it turns on (true) or off (false). */
    public boolean lit() {
        return lit;
    }
}
