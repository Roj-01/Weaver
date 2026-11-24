package net.weaver.api.game.event.player;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.weaver.api.event.Event;

/**
 * Fired when an empty bucket is about to scoop up a fluid or powder snow, used by a player
 * ({@code BucketItem#use}) or a dispenser. The filled item is changeable. Cancelable: nothing
 * is picked up.
 *
 * <p>Not a NeoForge event.</p>
 */
public final class BucketFillEvent extends Event {
    private final Level level;
    private final BlockPos pos;
    private final BlockState state;
    private final LivingEntity entity;
    private ItemStack result;

    public BucketFillEvent(Level level, BlockPos pos, BlockState state, LivingEntity entity, ItemStack result) {
        super(true);
        this.level = level;
        this.pos = pos;
        this.state = state;
        this.entity = entity;
        this.result = result;
    }

    public Level level() {
        return level;
    }

    public BlockPos pos() {
        return pos;
    }

    /** What is scooped up. */
    public BlockState state() {
        return state;
    }

    /** The player, or {@code null} for a dispenser. */
    public LivingEntity entity() {
        return entity;
    }

    /** The filled item to give instead, or {@code null} for the vanilla one. */
    public ItemStack result() {
        return result;
    }

    /** Changes it; {@code null} is allowed. */
    public void setResult(ItemStack result) {
        this.result = result;
    }
}
