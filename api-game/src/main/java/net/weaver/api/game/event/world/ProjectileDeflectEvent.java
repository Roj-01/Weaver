package net.weaver.api.game.event.world;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.projectile.Projectile;
import net.weaver.api.event.Event;

/**
 * Fired when a projectile is about to be deflected: turned back by a breeze or another entity
 * that deflects projectiles, or hit away by a player ({@code Projectile#deflect}). Cancelable:
 * it is not deflected.
 *
 * <p>Not a NeoForge event.</p>
 */
public final class ProjectileDeflectEvent extends Event {
    private final Projectile projectile;
    private final Entity deflector;
    private final boolean byAttack;

    public ProjectileDeflectEvent(Projectile projectile, Entity deflector, boolean byAttack) {
        super(true);
        this.projectile = projectile;
        this.deflector = deflector;
        this.byAttack = byAttack;
    }

    public Projectile projectile() {
        return projectile;
    }

    /** What deflects it, or {@code null}. */
    public Entity deflector() {
        return deflector;
    }

    /** Whether an attack (a player hitting it) deflects it. */
    public boolean byAttack() {
        return byAttack;
    }
}
