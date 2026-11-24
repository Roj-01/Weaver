package net.weaver.api.game.event.player;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.weaver.api.event.Event;

/**
 * Fired when a player is about to put an item into a bundle or take one out in an inventory
 * ({@code BundleItem#overrideStackedOnOther}, {@code #overrideOtherStackedOnMe}, and dropping
 * the contents while using it). Cancelable: the bundle stays as it is.
 *
 * <p>Not a NeoForge event.</p>
 */
public final class BundleChangeEvent extends Event {
    /** Which way the item moves. */
    public enum Kind {
        /** Into the bundle. */
        INSERT,
        /** Out of the bundle. */
        REMOVE
    }

    private final Player player;
    private final ItemStack bundle;
    private final ItemStack item;
    private final Kind kind;

    public BundleChangeEvent(Player player, ItemStack bundle, ItemStack item, Kind kind) {
        super(true);
        this.player = player;
        this.bundle = bundle;
        this.item = item;
        this.kind = kind;
    }

    public Player player() {
        return player;
    }

    public ItemStack bundle() {
        return bundle;
    }

    /** The item going in, or the one that would come out (a copy). */
    public ItemStack item() {
        return item;
    }

    public Kind kind() {
        return kind;
    }
}
