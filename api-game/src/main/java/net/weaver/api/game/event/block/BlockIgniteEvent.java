package net.weaver.api.game.event.block;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.weaver.api.event.Event;

/**
 * Fired when fire is about to be placed, or a campfire, candle or candle cake lit, by flint and
 * steel or a fire charge ({@code FlintAndSteelItem#useOn}, {@code FireChargeItem#useOn}), lava
 * setting things alight ({@code LavaFluid#randomTick}) or lightning
 * ({@code LightningBolt#spawnFire}). Cancelable: the block is not lit; an item that lights a
 * campfire or candle is still used.
 *
 * <p>Not a NeoForge event.</p>
 */
public final class BlockIgniteEvent extends Event {
    /** What lights the block. */
    public enum Cause {
        /** Flint and steel. */
        FLINT_AND_STEEL,
        /** A fire charge used on a block. */
        FIRE_CHARGE,
        /** Lava next to something that burns. */
        LAVA,
        /** A lightning bolt. */
        LIGHTNING
    }

    private final Level level;
    private final BlockPos pos;
    private final BlockState newState;
    private final Entity igniter;
    private final Cause cause;

    public BlockIgniteEvent(Level level, BlockPos pos, BlockState newState, Entity igniter, Cause cause) {
        super(true);
        this.level = level;
        this.pos = pos;
        this.newState = newState;
        this.igniter = igniter;
        this.cause = cause;
    }

    public Level level() {
        return level;
    }

    public BlockPos pos() {
        return pos;
    }

    /** The fire or the lit block. */
    public BlockState newState() {
        return newState;
    }

    /** The player or the lightning bolt, or {@code null}. */
    public Entity igniter() {
        return igniter;
    }

    public Cause cause() {
        return cause;
    }
}
