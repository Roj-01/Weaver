package net.weaver.api.game.event.player;

import java.util.List;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.FishingHook;
import net.minecraft.world.item.ItemStack;
import net.weaver.api.event.Event;

/**
 * Fired when a player reels in a catch and the fishing loot has been rolled
 * ({@code FishingHook#retrieve}). The item list can be changed. Cancelable: nothing is caught
 * (no items and no experience); the rod still takes its damage.
 *
 * <p>Not a NeoForge event.</p>
 */
public final class FishingCatchEvent extends Event {
    private final FishingHook hook;
    private final Player angler;
    private final ItemStack rod;
    private final List<ItemStack> items;

    public FishingCatchEvent(FishingHook hook, Player angler, ItemStack rod, List<ItemStack> items) {
        super(true);
        this.hook = hook;
        this.angler = angler;
        this.rod = rod;
        this.items = items;
    }

    public FishingHook hook() {
        return hook;
    }

    public Player angler() {
        return angler;
    }

    public ItemStack rod() {
        return rod;
    }

    /** The caught items; add, remove or change them. */
    public List<ItemStack> items() {
        return items;
    }
}
