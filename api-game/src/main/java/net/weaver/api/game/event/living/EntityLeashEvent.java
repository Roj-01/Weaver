package net.weaver.api.game.event.living;

import net.minecraft.world.entity.Entity;
import net.weaver.api.event.Event;

/**
 * Fired when an entity is about to be leashed to a holder (a player, a fence knot, a happy
 * ghast), untied, or have its leash snap from being pulled too far
 * ({@code Leashable#setLeashedTo}, {@code #dropLeash}, {@code #tickLeash}). Not fired when a
 * saved leash is restored on load. Cancelable: the leash is not tied, or it holds.
 *
 * <p>Not a NeoForge event.</p>
 */
public final class EntityLeashEvent extends Event {
    /** What happens to the leash. */
    public enum Kind {
        /** The entity is leashed. */
        ATTACH,
        /** The leash is taken off. */
        DETACH,
        /** The leash snaps (too far from its holder). */
        BREAK
    }

    private final Entity entity;
    private final Entity holder;
    private final Kind kind;
    private final boolean dropsLead;

    public EntityLeashEvent(Entity entity, Entity holder, Kind kind, boolean dropsLead) {
        super(true);
        this.entity = entity;
        this.holder = holder;
        this.kind = kind;
        this.dropsLead = dropsLead;
    }

    /** The leashed entity (a mob, a boat). */
    public Entity entity() {
        return entity;
    }

    /** The new holder for {@code ATTACH}, the current one otherwise; may be {@code null}. */
    public Entity holder() {
        return holder;
    }

    public Kind kind() {
        return kind;
    }

    /** Whether a lead item drops ({@code DETACH} and {@code BREAK}). */
    public boolean dropsLead() {
        return dropsLead;
    }
}
