package net.weaver.api.game.event.block;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.weaver.api.event.Event;

/**
 * Fired when a dispenser or dropper is about to dispense the item in one of its
 * slots ({@code DispenserBlock#dispenseFrom}, before the dispense behavior runs).
 * Cancelable: nothing is dispensed and the slot keeps its item.
 *
 * <p>Not a NeoForge event.</p>
 */
public final class DispenseItemEvent extends Event {
    private final ServerLevel level;
    private final BlockPos pos;
    private final BlockState state;
    private final int slot;
    private final ItemStack item;

    public DispenseItemEvent(ServerLevel level, BlockPos pos, BlockState state, int slot, ItemStack item) {
        super(true);
        this.level = level;
        this.pos = pos;
        this.state = state;
        this.slot = slot;
        this.item = item;
    }

    public ServerLevel level() {
        return level;
    }

    public BlockPos pos() {
        return pos;
    }

    /** The dispenser or dropper. */
    public BlockState state() {
        return state;
    }

    /** The slot the item comes from. */
    public int slot() {
        return slot;
    }

    /** A copy of the stack in that slot; changing it changes nothing. */
    public ItemStack item() {
        return item;
    }
}
