package net.weaver.api.game.event.player;

import net.minecraft.core.Holder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Instrument;
import net.minecraft.world.item.ItemStack;
import net.weaver.api.event.Event;

/**
 * Fired on the server when a player is about to play an instrument such as a goat horn
 * ({@code InstrumentItem#use}). Cancelable: no sound, no cooldown.
 *
 * <p>Not a NeoForge event.</p>
 */
public final class InstrumentPlayEvent extends Event {
    private final Player player;
    private final ItemStack item;
    private final Holder<Instrument> instrument;

    public InstrumentPlayEvent(Player player, ItemStack item, Holder<Instrument> instrument) {
        super(true);
        this.player = player;
        this.item = item;
        this.instrument = instrument;
    }

    public Player player() {
        return player;
    }

    public ItemStack item() {
        return item;
    }

    public Holder<Instrument> instrument() {
        return instrument;
    }
}
