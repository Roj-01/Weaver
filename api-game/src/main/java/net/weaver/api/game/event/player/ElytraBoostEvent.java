package net.weaver.api.game.event.player;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.weaver.api.event.Event;

/**
 * Fired when a gliding player is about to boost with a firework rocket
 * ({@code FireworkRocketItem#use}). Cancelable: no boost and the rocket is kept.
 *
 * <p>Not a NeoForge event.</p>
 */
public final class ElytraBoostEvent extends Event {
    private final Player player;
    private final ItemStack rocket;

    public ElytraBoostEvent(Player player, ItemStack rocket) {
        super(true);
        this.player = player;
        this.rocket = rocket;
    }

    public Player player() {
        return player;
    }

    public ItemStack rocket() {
        return rocket;
    }
}
