package net.weaver.api.game.event.block;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.weaver.api.event.Event;

/**
 * Fired when an enchantment effect is about to replace a block near the entity wearing or
 * holding the item: Frost Walker turning water to frosted ice, and any data-driven
 * {@code replace_disk} or {@code replace_block} effect ({@code ReplaceDisk#apply},
 * {@code ReplaceBlock#apply}). The new state is changeable. Cancelable: the block stays.
 *
 * <p>Not a NeoForge event.</p>
 */
public final class EnchantmentReplaceBlockEvent extends Event {
    private final ServerLevel level;
    private final BlockPos pos;
    private final BlockState state;
    private BlockState newState;
    private final Entity entity;
    private final ItemStack item;

    public EnchantmentReplaceBlockEvent(ServerLevel level, BlockPos pos, BlockState state, BlockState newState,
            Entity entity, ItemStack item) {
        super(true);
        this.level = level;
        this.pos = pos;
        this.state = state;
        this.newState = newState;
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

    /** What it becomes. */
    public BlockState newState() {
        return newState;
    }

    /** Changes it; {@code null} is ignored. */
    public void setNewState(BlockState newState) {
        if (newState != null) {
            this.newState = newState;
        }
    }

    /** The entity the effect runs for. */
    public Entity entity() {
        return entity;
    }

    /** The enchanted item. */
    public ItemStack item() {
        return item;
    }
}
