package net.weaver.api.game.event.player;

import net.minecraft.world.entity.player.Player;
import net.weaver.api.event.Event;

/**
 * Fired when a player is about to gain exhaustion, the hidden value that drains
 * saturation and then food ({@code Player#causeFoodExhaustion}: sprinting,
 * jumping, swimming, attacking, mining, taking damage, healing from food).
 * The amount is changeable. Cancelable: no exhaustion. Fired only while a
 * listener is registered, and not for invulnerable (creative) players.
 *
 * <p>Not a NeoForge event.</p>
 */
public final class PlayerExhaustionEvent extends Event {
    private final Player player;
    private final float originalAmount;
    private float amount;

    public PlayerExhaustionEvent(Player player, float amount) {
        super(true);
        this.player = player;
        this.originalAmount = amount;
        this.amount = amount;
    }

    public Player player() {
        return player;
    }

    public float originalAmount() {
        return originalAmount;
    }

    public float amount() {
        return amount;
    }

    /** Changes the exhaustion; NaN, infinite and negative values are ignored. */
    public void setAmount(float amount) {
        if (Float.isFinite(amount) && amount >= 0.0F) {
            this.amount = amount;
        }
    }
}
