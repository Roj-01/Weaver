package net.weaver.api.game.event.block;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.weaver.api.event.Event;

/**
 * Fired when a crafter, powered by redstone, has crafted an item and is about to
 * eject it ({@code CrafterBlock#dispenseFrom}, the recipe result). The result is
 * changeable. Cancelable: the crafter fails as with no matching recipe and keeps
 * its ingredients.
 *
 * <p>Not a NeoForge event.</p>
 */
public final class CrafterCraftEvent extends Event {
    private final ServerLevel level;
    private final BlockPos pos;
    private ItemStack result;

    public CrafterCraftEvent(ServerLevel level, BlockPos pos, ItemStack result) {
        super(true);
        this.level = level;
        this.pos = pos;
        this.result = result;
    }

    public ServerLevel level() {
        return level;
    }

    public BlockPos pos() {
        return pos;
    }

    /** The crafted item. */
    public ItemStack result() {
        return result;
    }

    /** Replaces the result; {@code null} is ignored, an empty stack fails the craft. */
    public void setResult(ItemStack result) {
        if (result != null) {
            this.result = result;
        }
    }
}
