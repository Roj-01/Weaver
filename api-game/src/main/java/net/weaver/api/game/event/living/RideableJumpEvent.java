package net.weaver.api.game.event.living;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.weaver.api.event.Event;

/**
 * Fired on the server when a rider makes a horse, donkey, mule, llama, camel or nautilus jump
 * or dash ({@code handleStartJump} of the mount). The jump itself moves on the client;
 * canceling stops the server side of it (rearing, the dash and its sound).
 *
 * <p>Not a NeoForge event.</p>
 */
public final class RideableJumpEvent extends Event {
    private final Entity vehicle;
    private final Player rider;
    private final int power;

    public RideableJumpEvent(Entity vehicle, Player rider, int power) {
        super(true);
        this.vehicle = vehicle;
        this.rider = rider;
        this.power = power;
    }

    /** The mount. */
    public Entity vehicle() {
        return vehicle;
    }

    /** The controlling rider, or {@code null}. */
    public Player rider() {
        return rider;
    }

    /** The jump power the client sent (0 to 100). */
    public int power() {
        return power;
    }
}
