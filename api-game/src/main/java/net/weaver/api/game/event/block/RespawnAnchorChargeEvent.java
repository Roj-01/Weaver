package net.weaver.api.game.event.block;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.weaver.api.event.Event;

/**
 * Fired when a respawn anchor is about to gain a charge ({@code RespawnAnchorBlock#charge}),
 * from glowstone used by a player or a dispenser. Cancelable: the charge stays.
 *
 * <p>Not a NeoForge event.</p>
 */
public final class RespawnAnchorChargeEvent extends Event {
    private final Level level;
    private final BlockPos pos;
    private final BlockState state;
    private final Entity entity;
    private final int charge;

    public RespawnAnchorChargeEvent(Level level, BlockPos pos, BlockState state, Entity entity, int charge) {
        super(true);
        this.level = level;
        this.pos = pos;
        this.state = state;
        this.entity = entity;
        this.charge = charge;
    }

    public Level level() {
        return level;
    }

    public BlockPos pos() {
        return pos;
    }

    public BlockState state() {
        return state;
    }

    /** Who charges it, or {@code null}. */
    public Entity entity() {
        return entity;
    }

    /** The charge it would have (1 to 4). */
    public int charge() {
        return charge;
    }
}
