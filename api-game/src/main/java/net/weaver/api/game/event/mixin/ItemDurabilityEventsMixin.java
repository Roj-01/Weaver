package net.weaver.api.game.event.mixin;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.weaver.api.game.event.player.ItemDurabilityChangeEvent;
import net.weaver.api.game.event.support.GameEvents;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Durability loss: {@link ItemDurabilityChangeEvent} with the amount after enchantments. */
@Mixin(ItemStack.class)
public abstract class ItemDurabilityEventsMixin {
    @Inject(method = "processDurabilityChange(ILnet/minecraft/server/level/ServerLevel;Lnet/minecraft/server/level/ServerPlayer;)I",
            at = @At("RETURN"), cancellable = true)
    private void weaver$durability(int requested, ServerLevel level, ServerPlayer player,
                                   CallbackInfoReturnable<Integer> callback) {
        ItemStack self = (ItemStack) (Object) this;
        if (!self.isDamageableItem() || (player != null && player.hasInfiniteMaterials())
                || !GameEvents.hasListeners(ItemDurabilityChangeEvent.class)) {
            return;
        }
        int amount = callback.getReturnValue();
        ItemDurabilityChangeEvent event = GameEvents.post(
                new ItemDurabilityChangeEvent(self, level, player, requested, amount), level);
        int result = GameEvents.canceled(event) ? 0 : event.amount();
        if (result != amount) {
            callback.setReturnValue(result);
        }
    }
}
