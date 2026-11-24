package net.weaver.api.game.event.block;

import net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity;
import net.weaver.api.event.Event;

/**
 * Fired when a furnace, smoker or blast furnace works out how long its current item
 * takes to cook ({@code AbstractFurnaceBlockEntity#getTotalCookTime}: when the input
 * changes and after each finished item). The time is changeable. Not cancelable.
 *
 * <p>Not a NeoForge event.</p>
 */
public final class FurnaceCookTimeEvent extends Event {
    private final AbstractFurnaceBlockEntity furnace;
    private int cookTime;

    public FurnaceCookTimeEvent(AbstractFurnaceBlockEntity furnace, int cookTime) {
        super(false);
        this.furnace = furnace;
        this.cookTime = cookTime;
    }

    public AbstractFurnaceBlockEntity furnace() {
        return furnace;
    }

    /** Ticks to cook one item. */
    public int cookTime() {
        return cookTime;
    }

    /** Changes the cook time; values below 1 become 1. */
    public void setCookTime(int cookTime) {
        this.cookTime = Math.max(1, cookTime);
    }
}
