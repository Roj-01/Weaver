package net.weaver.api.game.event.block;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.weaver.api.event.Event;

/**
 * Fired when a player is about to put an item into a decorated pot
 * ({@code DecoratedPotBlock#useItemOn}). Cancelable: the item stays in hand and the pot wobbles
 * as if it were full.
 *
 * <p>Not a NeoForge event.</p>
 */
public final class DecoratedPotInsertEvent extends Event {
    private final Level level;
    private final BlockPos pos;
    private final Player player;
    private final ItemStack item;

    public DecoratedPotInsertEvent(Level level, BlockPos pos, Player player, ItemStack item) {
        super(true);
        this.level = level;
        this.pos = pos;
        this.player = player;
        this.item = item;
    }

    public Level level() {
        return level;
    }

    public BlockPos pos() {
        return pos;
    }

    public Player player() {
        return player;
    }

    /** The stack in hand. */
    public ItemStack item() {
        return item;
    }
}
