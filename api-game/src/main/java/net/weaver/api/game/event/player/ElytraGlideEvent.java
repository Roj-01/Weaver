package net.weaver.api.game.event.player;

import net.minecraft.world.entity.player.Player;
import net.weaver.api.event.Event;

/**
 * Fired when a player in the air is about to start gliding with an elytra or
 * another glider ({@code Player#tryToStartFallFlying}, after vanilla's checks).
 * Cancelable: the player keeps falling.
 *
 * <p>Not a NeoForge event.</p>
 */
public final class ElytraGlideEvent extends Event {
    private final Player player;

    public ElytraGlideEvent(Player player) {
        super(true);
        this.player = player;
    }

    public Player player() {
        return player;
    }
}
