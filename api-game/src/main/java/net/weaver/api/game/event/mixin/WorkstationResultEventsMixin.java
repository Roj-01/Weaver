package net.weaver.api.game.event.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.LoomMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.weaver.api.event.LogicalSide;
import net.weaver.api.game.event.player.WorkstationResultEvent;
import net.weaver.api.game.event.support.GameEvents;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

/** Loom results: {@link WorkstationResultEvent} {@code LOOM}. */
@Mixin(LoomMenu.class)
public abstract class WorkstationResultEventsMixin {
    @Shadow
    @Final
    private ContainerLevelAccess access;

    @WrapOperation(method = "setupResultSlot(Lnet/minecraft/core/Holder;)V",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/inventory/Slot;set(Lnet/minecraft/world/item/ItemStack;)V"))
    private void weaver$result(Slot slot, ItemStack result, Operation<Void> original) {
        if (!GameEvents.hasListeners(WorkstationResultEvent.class)) {
            original.call(slot, result);
            return;
        }
        Level level = access.evaluate((world, pos) -> world).orElse(null);
        WorkstationResultEvent event = new WorkstationResultEvent((AbstractContainerMenu) (Object) this,
                WorkstationResultEvent.Kind.LOOM, result);
        if (level != null) {
            GameEvents.post(event, level);
        } else {
            GameEvents.post(event, LogicalSide.CLIENT);
        }
        original.call(slot, GameEvents.canceled(event) ? ItemStack.EMPTY : event.result());
    }
}
