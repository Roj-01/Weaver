package net.weaver.api.game.event.living;

import net.minecraft.world.entity.monster.Creeper;
import net.weaver.api.event.Event;

/**
 * Fired when a creeper is about to be lit with flint and steel or a fire charge, or
 * by a mod ({@code Creeper#ignite}). Cancelable: the creeper is not lit.
 *
 * <p>Not a NeoForge event.</p>
 */
public final class CreeperIgniteEvent extends Event {
    private final Creeper creeper;

    public CreeperIgniteEvent(Creeper creeper) {
        super(true);
        this.creeper = creeper;
    }

    public Creeper creeper() {
        return creeper;
    }
}
