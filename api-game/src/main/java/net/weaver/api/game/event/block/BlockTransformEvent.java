package net.weaver.api.game.event.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.component.BlockTransformer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.weaver.api.event.Event;

/**
 * Fired when a tool is about to transform a block through its block transformer
 * ({@code BlockTransformer#transformBlock}): axes stripping logs, scraping copper and removing
 * wax, shovels making paths, hoes tilling, and any data-driven transform. The new state is
 * changeable. Cancelable: this transform is skipped and the tool is not used for it.
 *
 * <p>Not a NeoForge event.</p>
 */
public final class BlockTransformEvent extends Event {
    private final Level level;
    private final BlockPos pos;
    private final Player player;
    private final ItemStack item;
    private final BlockTransformer.BlockTransformData transform;
    private final BlockState state;
    private BlockState newState;

    public BlockTransformEvent(Level level, BlockPos pos, Player player, ItemStack item,
            BlockTransformer.BlockTransformData transform, BlockState state, BlockState newState) {
        super(true);
        this.level = level;
        this.pos = pos;
        this.player = player;
        this.item = item;
        this.transform = transform;
        this.state = state;
        this.newState = newState;
    }

    public Level level() {
        return level;
    }

    public BlockPos pos() {
        return pos;
    }

    /** The player, or {@code null}. */
    public Player player() {
        return player;
    }

    /** The tool. */
    public ItemStack item() {
        return item;
    }

    /** The transform being applied (its type, sound, loot and item use). */
    public BlockTransformer.BlockTransformData transform() {
        return transform;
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
}
