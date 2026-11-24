package net.weaver.api.game.event.world;

import net.minecraft.world.entity.projectile.throwableitemprojectile.ThrownEgg;
import net.weaver.api.event.Event;

/**
 * Fired when a thrown egg lands, before vanilla decides whether chicks hatch
 * ({@code ThrownEgg#onHit}). The event carries vanilla's own roll (one chick in
 * eight throws, four chicks in one of 32 of those); listeners can force or
 * prevent hatching and change the number of chicks. Not cancelable: the egg
 * always breaks.
 *
 * <p>Not a NeoForge event.</p>
 */
public final class EggHatchEvent extends Event {
    /** The most chicks one egg may hatch. */
    public static final int MAX_CHICKS = 64;

    private final ThrownEgg egg;
    private boolean hatching;
    private int chicks;

    public EggHatchEvent(ThrownEgg egg, boolean hatching, int chicks) {
        super(false);
        this.egg = egg;
        this.hatching = hatching;
        this.chicks = chicks;
    }

    public ThrownEgg egg() {
        return egg;
    }

    public boolean hatching() {
        return hatching;
    }

    public void setHatching(boolean hatching) {
        this.hatching = hatching;
    }

    /** Chicks that hatch when {@link #hatching()} is true. */
    public int chicks() {
        return chicks;
    }

    /** Changes the chick count, kept in 0..{@value #MAX_CHICKS}. */
    public void setChicks(int chicks) {
        this.chicks = Math.max(0, Math.min(MAX_CHICKS, chicks));
    }
}
