package net.weaver.api.game.event.world;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.state.BlockState;
import net.weaver.api.event.Event;

/**
 * Fired when the weather is about to form a block ({@code ServerLevel#tickPrecipitation}):
 * water freezing to ice in a cold biome ({@link Kind#ICE}), or snow falling as
 * a new layer or on top of one ({@link Kind#SNOW}). Cancelable: the block is not
 * placed. Fired only while a listener is registered.
 *
 * <p>Not a NeoForge event.</p>
 */
public final class PrecipitationFormEvent extends Event {
    /** What forms. */
    public enum Kind {
        ICE,
        SNOW
    }

    private final ServerLevel level;
    private final BlockPos pos;
    private final BlockState newState;
    private final Kind kind;

    public PrecipitationFormEvent(ServerLevel level, BlockPos pos, BlockState newState, Kind kind) {
        super(true);
        this.level = level;
        this.pos = pos;
        this.newState = newState;
        this.kind = kind;
    }

    public ServerLevel level() {
        return level;
    }

    public BlockPos pos() {
        return pos;
    }

    /** The block that would be placed. */
    public BlockState newState() {
        return newState;
    }

    public Kind kind() {
        return kind;
    }
}
