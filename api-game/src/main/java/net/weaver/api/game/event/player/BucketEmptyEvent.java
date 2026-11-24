package net.weaver.api.game.event.player;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import net.weaver.api.event.Event;

/**
 * Fired when a bucket is about to pour out its fluid or place its powder snow, used by a player
 * or a dispenser ({@code BucketItem#emptyContents}, {@code SolidBucketItem#emptyContents}).
 * Cancelable: nothing is placed and the bucket stays full.
 *
 * <p>Not a NeoForge event.</p>
 */
public final class BucketEmptyEvent extends Event {
    private final Level level;
    private final BlockPos pos;
    private final Item bucket;
    private final LivingEntity entity;

    public BucketEmptyEvent(Level level, BlockPos pos, Item bucket, LivingEntity entity) {
        super(true);
        this.level = level;
        this.pos = pos;
        this.bucket = bucket;
        this.entity = entity;
    }

    public Level level() {
        return level;
    }

    public BlockPos pos() {
        return pos;
    }

    /** The bucket item (a {@code BucketItem} or {@code SolidBucketItem}). */
    public Item bucket() {
        return bucket;
    }

    /** The player, or {@code null} for a dispenser. */
    public LivingEntity entity() {
        return entity;
    }
}
