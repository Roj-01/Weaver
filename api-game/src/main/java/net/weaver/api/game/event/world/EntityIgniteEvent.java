package net.weaver.api.game.event.world;

import net.minecraft.world.entity.Entity;
import net.weaver.api.event.Event;

/**
 * Fired when an entity is about to be set on fire for a number of seconds
 * ({@code Entity#igniteForSeconds}): lava, fire and soul fire blocks, burning
 * projectiles, Fire Aspect, undead burning in daylight, and every other
 * caller. Cancelable: the entity is not set on fire this time.
 *
 * <p>Not a NeoForge event.</p>
 */
public final class EntityIgniteEvent extends Event {
    private final Entity entity;
    private final float originalSeconds;
    private float seconds;

    public EntityIgniteEvent(Entity entity, float seconds) {
        super(true);
        this.entity = entity;
        this.originalSeconds = seconds;
        this.seconds = seconds;
    }

    public Entity entity() {
        return entity;
    }

    public float originalSeconds() {
        return originalSeconds;
    }

    /** How long the entity burns, in seconds. */
    public float seconds() {
        return seconds;
    }

    /** Changes how long the entity burns; NaN, infinite and negative values are ignored. */
    public void setSeconds(float seconds) {
        if (Float.isFinite(seconds) && seconds >= 0.0F) {
            this.seconds = seconds;
        }
    }
}
