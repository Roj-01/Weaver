package net.weaver.api.game.event.living;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.goat.Goat;
import net.weaver.api.event.Event;

/**
 * Fired when a charging goat is about to hit the entity it rams ({@code RamTarget#tick}).
 * Cancelable: no damage or knockback, and the ram ends.
 *
 * <p>Not a NeoForge event.</p>
 */
public final class GoatRamEvent extends Event {
    private final Goat goat;
    private final LivingEntity target;

    public GoatRamEvent(Goat goat, LivingEntity target) {
        super(true);
        this.goat = goat;
        this.target = target;
    }

    public Goat goat() {
        return goat;
    }

    public LivingEntity target() {
        return target;
    }
}
