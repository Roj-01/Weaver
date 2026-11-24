package net.weaver.api.game.event.player;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.weaver.api.event.Event;

/**
 * Fired when a damageable item is about to lose durability
 * ({@code ItemStack#processDurabilityChange}, after Unbreaking and other
 * enchantments changed the amount, before it is applied). Covers tools,
 * weapons, armor, shields, elytra and fishing rods, for players and mobs.
 * Not fired for creative players (vanilla skips them). The amount is
 * changeable. Cancelable: the item loses no durability.
 *
 * <p>Not a NeoForge event (NeoForge only reports an item that broke).</p>
 */
public final class ItemDurabilityChangeEvent extends Event {
    private final ItemStack stack;
    private final ServerLevel level;
    private final ServerPlayer player;
    private final int requested;
    private final int originalAmount;
    private int amount;

    public ItemDurabilityChangeEvent(ItemStack stack, ServerLevel level, ServerPlayer player, int requested,
                                     int amount) {
        super(true);
        this.stack = stack;
        this.level = level;
        this.player = player;
        this.requested = requested;
        this.originalAmount = amount;
        this.amount = amount;
    }

    /** The item itself (do not change it here). */
    public ItemStack stack() {
        return stack;
    }

    public ServerLevel level() {
        return level;
    }

    /** The player using it, or {@code null} for a mob or no user. */
    public ServerPlayer player() {
        return player;
    }

    /** The damage asked for, before enchantments. */
    public int requested() {
        return requested;
    }

    /** The damage after enchantments. */
    public int originalAmount() {
        return originalAmount;
    }

    public int amount() {
        return amount;
    }

    /** Changes the damage; negative values become 0. */
    public void setAmount(int amount) {
        this.amount = Math.max(0, amount);
    }
}
