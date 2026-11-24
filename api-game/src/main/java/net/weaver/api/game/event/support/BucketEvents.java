package net.weaver.api.game.event.support;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.BucketPickup;
import net.minecraft.world.level.block.state.BlockState;
import net.weaver.api.game.event.player.BucketFillEvent;

/** Shared by the bucket mixins: {@link BucketFillEvent} around {@code BucketPickup#pickupBlock}. */
public final class BucketEvents {
    private BucketEvents() {
    }

    /** Posts the event, then picks up (or not); an empty stack means nothing was picked up. */
    public static ItemStack fill(BucketPickup pickup, LivingEntity entity, LevelAccessor accessor, BlockPos pos,
                                 BlockState state, Operation<ItemStack> original) {
        if (!(accessor instanceof Level level) || level.isClientSide()
                || !GameEvents.hasListeners(BucketFillEvent.class)) {
            return original.call(pickup, entity, accessor, pos, state);
        }
        BucketFillEvent event = GameEvents.post(new BucketFillEvent(level, pos.immutable(), state, entity, null), level);
        if (GameEvents.canceled(event)) {
            return ItemStack.EMPTY;
        }
        ItemStack filled = original.call(pickup, entity, accessor, pos, state);
        return event.result() != null && !filled.isEmpty() ? event.result() : filled;
    }
}
