package net.weaver.api.game.event.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity;
import net.weaver.api.game.event.block.ItemCookEvent;
import net.weaver.api.game.event.support.GameEvents;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** Furnace results: {@link ItemCookEvent} {@code FURNACE} around {@code burn} in {@code serverTick}. */
@Mixin(AbstractFurnaceBlockEntity.class)
public abstract class FurnaceCookEventsMixin {
    @WrapOperation(method = "serverTick(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/level/block/entity/AbstractFurnaceBlockEntity;)V",
            at = @At(value = "INVOKE",
                    target = "Lnet/minecraft/world/level/block/entity/AbstractFurnaceBlockEntity;burn(Lnet/minecraft/core/NonNullList;Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/item/ItemStack;)V"))
    private static void weaver$cook(NonNullList<ItemStack> items, ItemStack input, ItemStack result,
                                    Operation<Void> original, @Local(argsOnly = true) ServerLevel level,
                                    @Local(argsOnly = true) BlockPos pos) {
        if (!GameEvents.hasListeners(ItemCookEvent.class)) {
            original.call(items, input, result);
            return;
        }
        ItemCookEvent event = GameEvents.post(new ItemCookEvent(level, pos.immutable(), ItemCookEvent.Source.FURNACE,
                input.copy(), result.copy()), level);
        if (GameEvents.canceled(event) || event.result().isEmpty()) {
            return;
        }
        ItemStack chosen = event.result();
        ItemStack output = items.get(2);
        boolean fits = output.isEmpty() || (ItemStack.isSameItemSameComponents(output, chosen)
                && output.getCount() + chosen.getCount() <= output.getMaxStackSize());
        original.call(items, input, fits ? chosen : result);
    }
}
