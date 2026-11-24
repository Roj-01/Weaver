package net.weaver.api.game.event.mixin;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.BucketItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.SolidBucketItem;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.weaver.api.game.event.player.BucketEmptyEvent;
import net.weaver.api.game.event.support.GameEvents;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Pouring a bucket out (players and dispensers): {@link BucketEmptyEvent}. */
@Mixin({BucketItem.class, SolidBucketItem.class})
public abstract class BucketEmptyEventsMixin {
    @Inject(method = "emptyContents(Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/phys/BlockHitResult;)Z",
            at = @At("HEAD"), cancellable = true)
    private void weaver$empty(LivingEntity entity, Level level, BlockPos pos, BlockHitResult hit,
                              CallbackInfoReturnable<Boolean> callback) {
        if (!level.isClientSide() && GameEvents.hasListeners(BucketEmptyEvent.class)
                && GameEvents.canceled(GameEvents.post(new BucketEmptyEvent(level, pos.immutable(), (Item) (Object) this,
                entity), level))) {
            callback.setReturnValue(false);
        }
    }
}
