package net.weaver.api.game.event.player;

import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.weaver.api.event.Event;

/**
 * Fired when a loom, stonecutter or cartography table is about to show its result
 * ({@code LoomMenu#setupResultSlot}, {@code StonecutterMenu#setupResultSlot},
 * {@code CartographyTableMenu#setupResultSlot}). The result is changeable. Cancelable: the
 * result slot stays empty.
 *
 * <p>Not a NeoForge event.</p>
 */
public final class WorkstationResultEvent extends Event {
    /** Which workstation. */
    public enum Kind {
        /** A loom. */
        LOOM,
        /** A stonecutter. */
        STONECUTTER,
        /** A cartography table. */
        CARTOGRAPHY_TABLE
    }

    private final AbstractContainerMenu menu;
    private final Kind kind;
    private ItemStack result;

    public WorkstationResultEvent(AbstractContainerMenu menu, Kind kind, ItemStack result) {
        super(true);
        this.menu = menu;
        this.kind = kind;
        this.result = result;
    }

    public AbstractContainerMenu menu() {
        return menu;
    }

    public Kind kind() {
        return kind;
    }

    /** The result; {@code ItemStack.EMPTY} for none. */
    public ItemStack result() {
        return result;
    }

    /** Changes it; {@code null} is ignored. */
    public void setResult(ItemStack result) {
        if (result != null) {
            this.result = result;
        }
    }
}
