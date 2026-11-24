package net.weaver.api.game.event.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.inventory.StonecutterMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.weaver.api.game.event.player.WorkstationResultEvent;
import net.weaver.api.game.event.support.GameEvents;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

/** Stonecutter results: {@link WorkstationResultEvent} {@code STONECUTTER}. */
@Mixin(StonecutterMenu.class)
public abstract class StonecutterResultEventsMixin {
    @Shadow
    @Final
    private Level level;

    @WrapOperation(method = "lambda$setupResultSlot$0(Lnet/minecraft/world/item/crafting/RecipeHolder;)V",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/inventory/Slot;set(Lnet/minecraft/world/item/ItemStack;)V"))
    private void weaver$result(Slot slot, ItemStack result, Operation<Void> original) {
        if (!GameEvents.hasListeners(WorkstationResultEvent.class)) {
            original.call(slot, result);
            return;
        }
        WorkstationResultEvent event = GameEvents.post(new WorkstationResultEvent((AbstractContainerMenu) (Object) this,
                WorkstationResultEvent.Kind.STONECUTTER, result), level);
        original.call(slot, GameEvents.canceled(event) ? ItemStack.EMPTY : event.result());
    }
}
