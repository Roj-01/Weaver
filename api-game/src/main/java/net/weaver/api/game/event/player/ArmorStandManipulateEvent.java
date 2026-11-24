package net.weaver.api.game.event.player;

import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.weaver.api.event.Event;

/**
 * Fired when a player is about to swap an item with an armor stand
 * ({@code ArmorStand#swapItem}): putting on, taking off or exchanging armor or a
 * held item. Cancelable: nothing is swapped.
 *
 * <p>Not a NeoForge event.</p>
 */
public final class ArmorStandManipulateEvent extends Event {
    private final ArmorStand stand;
    private final Player player;
    private final EquipmentSlot slot;
    private final ItemStack playerItem;
    private final ItemStack standItem;

    public ArmorStandManipulateEvent(ArmorStand stand, Player player, EquipmentSlot slot, ItemStack playerItem, ItemStack standItem) {
        super(true);
        this.stand = stand;
        this.player = player;
        this.slot = slot;
        this.playerItem = playerItem;
        this.standItem = standItem;
    }

    public ArmorStand stand() {
        return stand;
    }

    public Player player() {
        return player;
    }

    public EquipmentSlot slot() {
        return slot;
    }

    /** A copy of the player's item. */
    public ItemStack playerItem() {
        return playerItem;
    }

    /** A copy of the stand's item in that slot. */
    public ItemStack standItem() {
        return standItem;
    }
}
