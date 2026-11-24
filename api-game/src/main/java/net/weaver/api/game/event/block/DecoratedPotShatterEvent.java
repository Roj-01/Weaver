package net.weaver.api.game.event.block;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.Level;
import net.weaver.api.event.Event;

/**
 * Fired when a projectile is about to shatter a decorated pot
 * ({@code DecoratedPotBlock#onProjectileHit}). Cancelable: the pot stays whole.
 *
 * <p>Not a NeoForge event.</p>
 */
public final class DecoratedPotShatterEvent extends Event {
    private final Level level;
    private final BlockPos pos;
    private final Projectile projectile;

    public DecoratedPotShatterEvent(Level level, BlockPos pos, Projectile projectile) {
        super(true);
        this.level = level;
        this.pos = pos;
        this.projectile = projectile;
    }

    public Level level() {
        return level;
    }

    public BlockPos pos() {
        return pos;
    }

    public Projectile projectile() {
        return projectile;
    }
}
