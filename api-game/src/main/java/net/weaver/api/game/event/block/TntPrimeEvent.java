package net.weaver.api.game.event.block;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.weaver.api.event.Event;

/**
 * Fired when a TNT block is about to be primed ({@code TntBlock#prime}): by
 * redstone, flint and steel, fire charges, burning projectiles, fire, or an
 * explosion-free call. Cancelable: no primed TNT is created and the block stays.
 *
 * <p>Not a NeoForge event (NeoForge only has the later explosion events).</p>
 */
public final class TntPrimeEvent extends Event {
    private final Level level;
    private final BlockPos pos;
    private final LivingEntity igniter;

    public TntPrimeEvent(Level level, BlockPos pos, LivingEntity igniter) {
        super(true);
        this.level = level;
        this.pos = pos;
        this.igniter = igniter;
    }

    public Level level() {
        return level;
    }

    public BlockPos pos() {
        return pos;
    }

    /** Who lit it, or {@code null} (redstone, fire). */
    public LivingEntity igniter() {
        return igniter;
    }
}
