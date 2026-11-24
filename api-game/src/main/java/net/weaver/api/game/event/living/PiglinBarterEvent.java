package net.weaver.api.game.event.living;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.world.entity.monster.piglin.Piglin;
import net.minecraft.world.item.ItemStack;
import net.weaver.api.event.Event;

/**
 * Fired when an adult piglin finishes looking at the gold it was given and is
 * about to throw back what it bartered ({@code PiglinAi#stopHoldingOffHandItem},
 * after the barter loot table rolled). The outcome list is editable. Cancelable:
 * the piglin throws nothing back (the gold is still used up).
 *
 * <p>Not a NeoForge event.</p>
 */
public final class PiglinBarterEvent extends Event {
    private final Piglin piglin;
    private final ItemStack input;
    private final List<ItemStack> outcome;

    public PiglinBarterEvent(Piglin piglin, ItemStack input, List<ItemStack> outcome) {
        super(true);
        this.piglin = piglin;
        this.input = input;
        this.outcome = new ArrayList<>(outcome);
    }

    public Piglin piglin() {
        return piglin;
    }

    /** A copy of the item the piglin was given. */
    public ItemStack input() {
        return input;
    }

    /** What the piglin throws, editable; empty stacks and {@code null} are dropped. */
    public List<ItemStack> outcome() {
        return outcome;
    }
}
