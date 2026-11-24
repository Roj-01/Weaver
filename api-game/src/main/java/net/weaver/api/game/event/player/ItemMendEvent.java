package net.weaver.api.game.event.player;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.weaver.api.event.Event;

/**
 * Fired when an experience orb is about to repair an item with Mending (or any
 * enchantment with the repair-with-experience effect) ({@code ExperienceOrb#repairPlayerItems}).
 * The durability repaired is changeable. Cancelable: nothing is repaired and
 * the orb's experience goes to the player instead (a repair of 0 does the same).
 *
 * <p>Not a NeoForge event.</p>
 */
public final class ItemMendEvent extends Event {
    private final ServerPlayer player;
    private final ItemStack item;
    private final int experience;
    private final int originalRepair;
    private int repair;

    public ItemMendEvent(ServerPlayer player, ItemStack item, int experience, int repair) {
        super(true);
        this.player = player;
        this.item = item;
        this.experience = experience;
        this.originalRepair = repair;
        this.repair = repair;
    }

    public ServerPlayer player() {
        return player;
    }

    /** The item being repaired (do not change it here). */
    public ItemStack item() {
        return item;
    }

    /** The orb's experience. */
    public int experience() {
        return experience;
    }

    public int originalRepair() {
        return originalRepair;
    }

    /** Durability points repaired (vanilla never repairs past full). */
    public int repair() {
        return repair;
    }

    /** Changes the repair; negative values become 0. */
    public void setRepair(int repair) {
        this.repair = Math.max(0, repair);
    }
}
