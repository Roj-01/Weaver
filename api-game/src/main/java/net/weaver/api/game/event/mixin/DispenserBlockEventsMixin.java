package net.weaver.api.game.event.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.core.dispenser.BlockSource;
import net.minecraft.core.dispenser.DispenseItemBehavior;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.DispenserBlock;
import net.weaver.api.game.event.support.DispenseEvents;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** Dispensers: {@link DispenseItemEvent} before the dispense behavior runs. */
@Mixin(DispenserBlock.class)
public abstract class DispenserBlockEventsMixin {
    @WrapOperation(method = "dispenseFrom(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/core/BlockPos;)V",
            at = @At(value = "INVOKE",
                    target = "Lnet/minecraft/core/dispenser/DispenseItemBehavior;dispense(Lnet/minecraft/core/dispenser/BlockSource;Lnet/minecraft/world/item/ItemStack;)Lnet/minecraft/world/item/ItemStack;"))
    private ItemStack weaver$dispense(DispenseItemBehavior behavior, BlockSource source, ItemStack stack,
                                      Operation<ItemStack> original, @Local(ordinal = 0) int slot) {
        if (DispenseEvents.canceled(source, slot, stack)) {
            // The block entity puts the returned stack back into the slot.
            return stack;
        }
        return original.call(behavior, source, stack);
    }
}
