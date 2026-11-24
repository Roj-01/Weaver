package net.weaver.api.game.event.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.BucketPickup;
import net.minecraft.world.level.block.state.BlockState;
import net.weaver.api.game.event.support.BucketEvents;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** A dispenser filling an empty bucket: {@link net.weaver.api.game.event.player.BucketFillEvent}. */
@Mixin(targets = "net.minecraft.core.dispenser.DispenseItemBehavior$4")
public abstract class DispenserBucketEventsMixin {
    @WrapOperation(method = "execute(Lnet/minecraft/core/dispenser/BlockSource;Lnet/minecraft/world/item/ItemStack;)Lnet/minecraft/world/item/ItemStack;",
            at = @At(value = "INVOKE",
                    target = "Lnet/minecraft/world/level/block/BucketPickup;pickupBlock(Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/level/LevelAccessor;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;)Lnet/minecraft/world/item/ItemStack;"))
    private ItemStack weaver$fill(BucketPickup pickup, LivingEntity entity, LevelAccessor level, BlockPos pos,
                                  BlockState state, Operation<ItemStack> original) {
        return BucketEvents.fill(pickup, entity, level, pos, state, original);
    }
}
