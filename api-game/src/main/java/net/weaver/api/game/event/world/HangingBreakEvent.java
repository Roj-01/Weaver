package net.weaver.api.game.event.world;

import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.decoration.BlockAttachedEntity;
import net.weaver.api.event.Event;

/**
 * Fired when a painting, item frame or leash knot is about to break
 * ({@code BlockAttachedEntity}): because the block it hangs on is gone or
 * something blocks it ({@link Cause#OBSTRUCTION}, checked every 100 ticks), or
 * because it was hit ({@link Cause#DAMAGE}). Cancelable: it stays and drops nothing.
 *
 * <p>Not a NeoForge event.</p>
 */
public final class HangingBreakEvent extends Event {
    /** Why it breaks. */
    public enum Cause {
        OBSTRUCTION,
        DAMAGE
    }

    private final BlockAttachedEntity entity;
    private final Cause cause;
    private final DamageSource source;

    public HangingBreakEvent(BlockAttachedEntity entity, Cause cause, DamageSource source) {
        super(true);
        this.entity = entity;
        this.cause = cause;
        this.source = source;
    }

    public BlockAttachedEntity entity() {
        return entity;
    }

    public Cause cause() {
        return cause;
    }

    /** The damage for {@link Cause#DAMAGE}, otherwise {@code null}. */
    public DamageSource source() {
        return source;
    }

    /** Who broke it, or {@code null}. */
    public Entity remover() {
        return source == null ? null : source.getEntity();
    }
}
