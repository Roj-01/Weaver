package net.weaver.api.game.event.block;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.weaver.api.event.Event;

/**
 * Fired when a furnace, smoker or blast furnace finishes cooking an item
 * ({@code AbstractFurnaceBlockEntity#serverTick}, before the result goes into
 * the output slot) or a campfire finishes one ({@code CampfireBlockEntity#cookTick},
 * before the result drops). The result is changeable; for a furnace a
 * replacement that does not fit the output slot is ignored. Cancelable: no
 * result. A furnace keeps the input and cooks it again; a campfire's input is
 * used up.
 *
 * <p>Not a NeoForge event (NeoForge only reports a player taking the result).</p>
 */
public final class ItemCookEvent extends Event {
    /** What cooked it. */
    public enum Source {
        FURNACE,
        CAMPFIRE
    }

    private final ServerLevel level;
    private final BlockPos pos;
    private final Source source;
    private final ItemStack input;
    private final ItemStack originalResult;
    private ItemStack result;

    public ItemCookEvent(ServerLevel level, BlockPos pos, Source source, ItemStack input, ItemStack result) {
        super(true);
        this.level = level;
        this.pos = pos;
        this.source = source;
        this.input = input;
        this.originalResult = result.copy();
        this.result = result;
    }

    public ServerLevel level() {
        return level;
    }

    public BlockPos pos() {
        return pos;
    }

    public Source source() {
        return source;
    }

    /** A copy of the item being cooked. */
    public ItemStack input() {
        return input;
    }

    public ItemStack originalResult() {
        return originalResult;
    }

    public ItemStack result() {
        return result;
    }

    /** Replaces the result; {@code null} is ignored, an empty stack means no result. */
    public void setResult(ItemStack result) {
        if (result != null) {
            this.result = result;
        }
    }
}
