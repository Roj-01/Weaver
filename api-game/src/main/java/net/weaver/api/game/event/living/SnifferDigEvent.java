package net.weaver.api.game.event.living;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.animal.sniffer.Sniffer;
import net.minecraft.world.item.ItemStack;
import net.weaver.api.event.Event;

/**
 * Fired when a sniffer finishes digging and a seed is about to pop out of the ground, once per
 * item its digging loot table gives ({@code Sniffer#dropSeed}). The item is changeable.
 * Cancelable: nothing pops out.
 *
 * <p>Not a NeoForge event.</p>
 */
public final class SnifferDigEvent extends Event {
    private final Sniffer sniffer;
    private final ServerLevel level;
    private final BlockPos pos;
    private ItemStack item;

    public SnifferDigEvent(Sniffer sniffer, ServerLevel level, BlockPos pos, ItemStack item) {
        super(true);
        this.sniffer = sniffer;
        this.level = level;
        this.pos = pos;
        this.item = item;
    }

    public Sniffer sniffer() {
        return sniffer;
    }

    public ServerLevel level() {
        return level;
    }

    /** Where the item appears (in front of the sniffer's head). */
    public BlockPos pos() {
        return pos;
    }

    /** What pops out; {@code ItemStack.EMPTY} for nothing. */
    public ItemStack item() {
        return item;
    }

    /** Changes it; {@code null} is ignored. */
    public void setItem(ItemStack item) {
        if (item != null) {
            this.item = item;
        }
    }
}
