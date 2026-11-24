package net.weaver.api.game.event.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.core.Direction;
import net.minecraft.world.Container;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.Hopper;
import net.minecraft.world.level.block.entity.HopperBlockEntity;
import net.weaver.api.game.event.block.HopperTransferEvent;
import net.weaver.api.game.event.support.GameEvents;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Hopper moves: {@link HopperTransferEvent} for pushing one item into the facing container,
 * pulling one item from the container above, and picking up item entities on top.
 */
@Mixin(HopperBlockEntity.class)
public abstract class HopperBlockEntityEventsMixin {
    @WrapOperation(method = "ejectItems(Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/entity/HopperBlockEntity;)Z",
            at = @At(value = "INVOKE",
                    target = "Lnet/minecraft/world/level/block/entity/HopperBlockEntity;addItem(Lnet/minecraft/world/Container;Lnet/minecraft/world/Container;Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/core/Direction;)Lnet/minecraft/world/item/ItemStack;"))
    private static ItemStack weaver$push(Container from, Container into, ItemStack one, Direction direction,
                                         Operation<ItemStack> original, @Local(argsOnly = true) Level level) {
        if (!one.isEmpty() && GameEvents.hasListeners(HopperTransferEvent.class)
                && GameEvents.canceled(GameEvents.post(new HopperTransferEvent(level,
                HopperTransferEvent.Kind.PUSH, from, into, one.copy(), null), level))) {
            // A non-empty result makes ejectItems put the item back into its slot.
            return one;
        }
        return original.call(from, into, one, direction);
    }

    @WrapOperation(method = "suckInItems(Lnet/minecraft/world/level/Level;Lnet/minecraft/world/level/block/entity/Hopper;)Z",
            at = @At(value = "INVOKE",
                    target = "Lnet/minecraft/world/level/block/entity/HopperBlockEntity;tryTakeInItemFromSlot(Lnet/minecraft/world/level/block/entity/Hopper;Lnet/minecraft/world/Container;ILnet/minecraft/core/Direction;)Z"))
    private static boolean weaver$pull(Hopper hopper, Container source, int slot, Direction direction,
                                       Operation<Boolean> original, @Local(argsOnly = true) Level level) {
        if (GameEvents.hasListeners(HopperTransferEvent.class)) {
            ItemStack item = source.getItem(slot);
            if (!item.isEmpty() && GameEvents.canceled(GameEvents.post(new HopperTransferEvent(level,
                    HopperTransferEvent.Kind.PULL, source, hopper, item.copyWithCount(1), null), level))) {
                return false;
            }
        }
        return original.call(hopper, source, slot, direction);
    }

    @WrapOperation(method = "suckInItems(Lnet/minecraft/world/level/Level;Lnet/minecraft/world/level/block/entity/Hopper;)Z",
            at = @At(value = "INVOKE",
                    target = "Lnet/minecraft/world/level/block/entity/HopperBlockEntity;addItem(Lnet/minecraft/world/Container;Lnet/minecraft/world/entity/item/ItemEntity;)Z"))
    private static boolean weaver$pickup(Container into, ItemEntity item, Operation<Boolean> original,
                                         @Local(argsOnly = true) Level level) {
        if (GameEvents.hasListeners(HopperTransferEvent.class)
                && GameEvents.canceled(GameEvents.post(new HopperTransferEvent(level,
                HopperTransferEvent.Kind.PICKUP, null, into, item.getItem().copy(), item), level))) {
            return false;
        }
        return original.call(into, item);
    }
}
