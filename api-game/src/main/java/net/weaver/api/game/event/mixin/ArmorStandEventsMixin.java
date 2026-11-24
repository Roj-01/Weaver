package net.weaver.api.game.event.mixin;

import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.weaver.api.game.event.player.ArmorStandManipulateEvent;
import net.weaver.api.game.event.support.GameEvents;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Armor stands: {@link ArmorStandManipulateEvent} before an item swap. */
@Mixin(ArmorStand.class)
public abstract class ArmorStandEventsMixin {
    @Inject(method = "swapItem(Lnet/minecraft/world/entity/player/Player;Lnet/minecraft/world/entity/EquipmentSlot;Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/InteractionHand;)Z",
            at = @At("HEAD"), cancellable = true)
    private void weaver$swap(Player player, EquipmentSlot slot, ItemStack playerItem, InteractionHand hand,
                             CallbackInfoReturnable<Boolean> callback) {
        ArmorStand self = (ArmorStand) (Object) this;
        if (GameEvents.hasListeners(ArmorStandManipulateEvent.class)
                && GameEvents.canceled(GameEvents.post(new ArmorStandManipulateEvent(self, player, slot,
                playerItem.copy(), self.getItemBySlot(slot).copy()), self.level()))) {
            callback.setReturnValue(false);
        }
    }
}
