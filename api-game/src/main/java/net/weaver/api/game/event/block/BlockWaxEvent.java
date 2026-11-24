package net.weaver.api.game.event.block;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.weaver.api.event.Event;

/**
 * Fired when a block is about to be waxed with honeycomb ({@code HoneycombItem#useOn}). The
 * waxed state is changeable. Cancelable: nothing happens and the honeycomb is kept.
 *
 * <p>Not a NeoForge event.</p>
 */
public final class BlockWaxEvent extends Event {
    private final Level level;
    private final BlockPos pos;
    private final Player player;
    private final ItemStack item;
    private final BlockState state;
    private BlockState waxedState;

    public BlockWaxEvent(Level level, BlockPos pos, Player player, ItemStack item, BlockState state,
            BlockState waxedState) {
        super(true);
        this.level = level;
        this.pos = pos;
        this.player = player;
        this.item = item;
        this.state = state;
        this.waxedState = waxedState;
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

    /** The honeycomb. */
    public ItemStack item() {
        return item;
    }

    public BlockState state() {
        return state;
    }

    /** What it becomes. */
    public BlockState waxedState() {
        return waxedState;
    }

    /** Changes it; {@code null} is ignored. */
    public void setWaxedState(BlockState waxedState) {
        if (waxedState != null) {
            this.waxedState = waxedState;
        }
    }
}
