package net.weaver.api.game.event.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.core.Direction;
import net.minecraft.core.dispenser.BlockSource;
import net.minecraft.core.dispenser.DispenseItemBehavior;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.DropperBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.core.BlockPos;
import net.weaver.api.game.event.block.DispenseItemEvent;
import net.weaver.api.game.event.support.DispenseEvents;
import net.weaver.api.game.event.support.GameEvents;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** Droppers: {@link DispenseItemEvent} before dropping into the world or into a container in front. */
@Mixin(DropperBlock.class)
public abstract class DropperBlockEventsMixin {
    private static final String DISPENSE_FROM = "dispenseFrom(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/core/BlockPos;)V";

    @WrapOperation(method = DISPENSE_FROM,
            at = @At(value = "INVOKE",
                    target = "Lnet/minecraft/core/dispenser/DispenseItemBehavior;dispense(Lnet/minecraft/core/dispenser/BlockSource;Lnet/minecraft/world/item/ItemStack;)Lnet/minecraft/world/item/ItemStack;"))
    private ItemStack weaver$drop(DispenseItemBehavior behavior, BlockSource source, ItemStack stack,
                                  Operation<ItemStack> original, @Local(ordinal = 0) int slot) {
        if (DispenseEvents.canceled(source, slot, stack)) {
            return stack;
        }
        return original.call(behavior, source, stack);
    }

    @WrapOperation(method = DISPENSE_FROM,
            at = @At(value = "INVOKE",
                    target = "Lnet/minecraft/world/level/block/entity/HopperBlockEntity;addItem(Lnet/minecraft/world/Container;Lnet/minecraft/world/Container;Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/core/Direction;)Lnet/minecraft/world/item/ItemStack;"))
    private ItemStack weaver$insert(Container from, Container into, ItemStack one, Direction direction,
                                    Operation<ItemStack> original, @Local(argsOnly = true) ServerLevel level,
                                    @Local(argsOnly = true) BlockState state, @Local(argsOnly = true) BlockPos pos,
                                    @Local(ordinal = 0) int slot) {
        if (GameEvents.hasListeners(DispenseItemEvent.class)
                && GameEvents.canceled(GameEvents.post(new DispenseItemEvent(level, pos.immutable(), state, slot,
                one.copy()), level))) {
            // A non-empty result keeps the slot as it was.
            return one;
        }
        return original.call(from, into, one, direction);
    }
}
