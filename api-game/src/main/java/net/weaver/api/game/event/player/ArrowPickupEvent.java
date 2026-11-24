package net.weaver.api.game.event.player;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.weaver.api.event.Event;

/**
 * Fired when a player touches an arrow or a trident stuck in the ground that they may pick up
 * ({@code AbstractArrow#playerTouch}). Cancelable: it stays where it is.
 *
 * <p>Not a NeoForge event.</p>
 */
public final class ArrowPickupEvent extends Event {
    private final Player player;
    private final AbstractArrow arrow;

    public ArrowPickupEvent(Player player, AbstractArrow arrow) {
        super(true);
        this.player = player;
        this.arrow = arrow;
    }

    public Player player() {
        return player;
    }

    /** The arrow or trident. */
    public AbstractArrow arrow() {
        return arrow;
    }
}
