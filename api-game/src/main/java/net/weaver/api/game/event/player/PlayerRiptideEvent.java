package net.weaver.api.game.event.player;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.weaver.api.event.Event;

/**
 * Fired when a player releasing a Riptide trident is about to be launched
 * ({@code TridentItem#releaseUsing}). Cancelable: the player is not launched (the use still
 * counts).
 *
 * <p>Not a NeoForge event.</p>
 */
public final class PlayerRiptideEvent extends Event {
    private final Player player;
    private final ItemStack trident;
    private final float strength;

    public PlayerRiptideEvent(Player player, ItemStack trident, float strength) {
        super(true);
        this.player = player;
        this.trident = trident;
        this.strength = strength;
    }

    public Player player() {
        return player;
    }

    public ItemStack trident() {
        return trident;
    }

    /** The riptide strength. */
    public float strength() {
        return strength;
    }
}
