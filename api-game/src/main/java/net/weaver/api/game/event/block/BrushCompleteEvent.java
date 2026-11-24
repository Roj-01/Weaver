package net.weaver.api.game.event.block;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.weaver.api.event.Event;

/**
 * Fired when a player finishes brushing suspicious sand or gravel, before the item drops and
 * the block turns back into sand or gravel ({@code BrushableBlockEntity#brushingCompleted}).
 * The found item is changeable. Cancelable: nothing drops and the block stays suspicious.
 *
 * <p>Not a NeoForge event.</p>
 */
public final class BrushCompleteEvent extends Event {
    private final ServerLevel level;
    private final BlockPos pos;
    private final BlockState state;
    private final LivingEntity entity;
    private ItemStack item;

    public BrushCompleteEvent(ServerLevel level, BlockPos pos, BlockState state, LivingEntity entity, ItemStack item) {
        super(true);
        this.level = level;
        this.pos = pos;
        this.state = state;
        this.entity = entity;
        this.item = item;
    }

    public ServerLevel level() {
        return level;
    }

    public BlockPos pos() {
        return pos;
    }

    public BlockState state() {
        return state;
    }

    /** Who brushed it. */
    public LivingEntity entity() {
        return entity;
    }

    /** The item that drops; {@code ItemStack.EMPTY} for none. */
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
