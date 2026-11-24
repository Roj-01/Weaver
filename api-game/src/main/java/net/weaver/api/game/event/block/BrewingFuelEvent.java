package net.weaver.api.game.event.block;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BrewingStandBlockEntity;
import net.weaver.api.event.Event;

/**
 * Fired when a brewing stand takes a new piece of fuel (blaze powder or any item with
 * the brewing fuel component) ({@code BrewingStandBlockEntity#serverTick}, the uses
 * lookup). The number of brews it gives is changeable; 0 uses the item up for
 * nothing. Not cancelable.
 *
 * <p>Not a NeoForge event.</p>
 */
public final class BrewingFuelEvent extends Event {
    private final ServerLevel level;
    private final BlockPos pos;
    private final BrewingStandBlockEntity stand;
    private final ItemStack fuel;
    private int uses;

    public BrewingFuelEvent(ServerLevel level, BlockPos pos, BrewingStandBlockEntity stand, ItemStack fuel, int uses) {
        super(false);
        this.level = level;
        this.pos = pos;
        this.stand = stand;
        this.fuel = fuel;
        this.uses = uses;
    }

    public ServerLevel level() {
        return level;
    }

    public BlockPos pos() {
        return pos;
    }

    public BrewingStandBlockEntity stand() {
        return stand;
    }

    /** A copy of the fuel item. */
    public ItemStack fuel() {
        return fuel;
    }

    /** Brews this fuel gives. */
    public int uses() {
        return uses;
    }

    /** Changes the brews; negative values become 0. */
    public void setUses(int uses) {
        this.uses = Math.max(0, uses);
    }
}
