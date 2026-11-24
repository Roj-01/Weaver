package net.weaver.api.game.event.living;

import net.minecraft.world.entity.animal.sheep.Sheep;
import net.weaver.api.event.Event;

/**
 * Fired when a sheep has eaten grass and is about to regrow its wool
 * ({@code Sheep#ate}). Cancelable: the wool does not grow back (and a lamb does
 * not grow up faster).
 *
 * <p>Not a NeoForge event.</p>
 */
public final class SheepRegrowWoolEvent extends Event {
    private final Sheep sheep;

    public SheepRegrowWoolEvent(Sheep sheep) {
        super(true);
        this.sheep = sheep;
    }

    public Sheep sheep() {
        return sheep;
    }
}
