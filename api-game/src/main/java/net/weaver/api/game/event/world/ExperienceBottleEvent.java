package net.weaver.api.game.event.world;

import net.minecraft.world.entity.projectile.throwableitemprojectile.ThrownExperienceBottle;
import net.weaver.api.event.Event;

/**
 * Fired when a thrown Bottle o' Enchanting breaks and is about to release its
 * experience ({@code ThrownExperienceBottle#onHit}). The amount is changeable.
 * Cancelable: no experience (the bottle still breaks).
 *
 * <p>Not a NeoForge event.</p>
 */
public final class ExperienceBottleEvent extends Event {
    private final ThrownExperienceBottle bottle;
    private final int originalExperience;
    private int experience;

    public ExperienceBottleEvent(ThrownExperienceBottle bottle, int experience) {
        super(true);
        this.bottle = bottle;
        this.originalExperience = experience;
        this.experience = experience;
    }

    public ThrownExperienceBottle bottle() {
        return bottle;
    }

    public int originalExperience() {
        return originalExperience;
    }

    public int experience() {
        return experience;
    }

    /** Changes the experience; negative values become 0. */
    public void setExperience(int experience) {
        this.experience = Math.max(0, experience);
    }
}
