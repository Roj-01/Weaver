package net.weaver.api.game.event.block;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.weaver.api.event.Event;

/**
 * Fired when a sculk catalyst is about to spread sculk from a mob that died near it, charged
 * with the experience the mob would have dropped
 * ({@code SculkCatalystBlockEntity.CatalystListener#handleGameEvent}). The charge is
 * changeable. Cancelable: no sculk spreads (the experience is still used up).
 *
 * <p>Not a NeoForge event.</p>
 */
public final class SculkCatalystEvent extends Event {
    private final ServerLevel level;
    private final BlockPos pos;
    private final LivingEntity entity;
    private int charge;

    public SculkCatalystEvent(ServerLevel level, BlockPos pos, LivingEntity entity, int charge) {
        super(true);
        this.level = level;
        this.pos = pos;
        this.entity = entity;
        this.charge = charge;
    }

    public ServerLevel level() {
        return level;
    }

    /** Where the sculk starts spreading. */
    public BlockPos pos() {
        return pos;
    }

    /** The mob that died. */
    public LivingEntity entity() {
        return entity;
    }

    public int charge() {
        return charge;
    }

    /** Changes it; values below 0 become 0. */
    public void setCharge(int charge) {
        this.charge = Math.max(0, charge);
    }
}
