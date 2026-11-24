package net.weaver.api.game.event.living;

import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.player.Player;
import net.weaver.api.event.Event;

/**
 * Fired when an animal is about to enter love mode ({@code Animal#setInLove}):
 * fed by a player, or put in love by a mod or a dispenser. Cancelable: the
 * animal does not look for a mate.
 *
 * <p>Not a NeoForge event (NeoForge fires only once a baby is made).</p>
 */
public final class AnimalLoveEvent extends Event {
    private final Animal animal;
    private final Player player;

    public AnimalLoveEvent(Animal animal, Player player) {
        super(true);
        this.animal = animal;
        this.player = player;
    }

    public Animal animal() {
        return animal;
    }

    /** The player who fed it, or {@code null}. */
    public Player player() {
        return player;
    }
}
