package net.weaver.api.game.event.player;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.weaver.api.event.Event;

/**
 * Fired when a compass is about to be bound to a lodestone ({@code CompassItem#useOn}).
 * Cancelable: the compass stays as it is.
 *
 * <p>Not a NeoForge event.</p>
 */
public final class LodestoneBindEvent extends Event {
    private final Level level;
    private final BlockPos pos;
    private final Player player;
    private final ItemStack compass;

    public LodestoneBindEvent(Level level, BlockPos pos, Player player, ItemStack compass) {
        super(true);
        this.level = level;
        this.pos = pos;
        this.player = player;
        this.compass = compass;
    }

    public Level level() {
        return level;
    }

    /** The lodestone. */
    public BlockPos pos() {
        return pos;
    }

    public Player player() {
        return player;
    }

    public ItemStack compass() {
        return compass;
    }
}
