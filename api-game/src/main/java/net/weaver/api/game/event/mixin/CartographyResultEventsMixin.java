package net.weaver.api.game.event.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.CartographyTableMenu;
import net.minecraft.world.inventory.ResultContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.weaver.api.game.event.player.WorkstationResultEvent;
import net.weaver.api.game.event.support.GameEvents;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** Cartography table results: {@link WorkstationResultEvent} {@code CARTOGRAPHY_TABLE}. */
@Mixin(CartographyTableMenu.class)
public abstract class CartographyResultEventsMixin {
    @WrapOperation(method = "lambda$setupResultSlot$0(Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;)V",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/inventory/ResultContainer;setItem(ILnet/minecraft/world/item/ItemStack;)V"))
    private void weaver$result(ResultContainer container, int slot, ItemStack result, Operation<Void> original,
                               @Local(argsOnly = true) Level level) {
        if (!GameEvents.hasListeners(WorkstationResultEvent.class)) {
            original.call(container, slot, result);
            return;
        }
        WorkstationResultEvent event = GameEvents.post(new WorkstationResultEvent((AbstractContainerMenu) (Object) this,
                WorkstationResultEvent.Kind.CARTOGRAPHY_TABLE, result), level);
        if (GameEvents.canceled(event)) {
            if (!container.getItem(slot).isEmpty()) {
                original.call(container, slot, ItemStack.EMPTY);
            }
            return;
        }
        original.call(container, slot, event.result());
    }
}
