package net.weaver.api.game.event.mixin;

import net.minecraft.world.entity.item.ItemEntity;
import net.weaver.api.game.event.support.GameEvents;
import net.weaver.api.game.event.world.ItemMergeEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Dropped items stacking: {@link ItemMergeEvent}. */
@Mixin(ItemEntity.class)
public abstract class ItemMergeEventsMixin {
    @Inject(method = "tryToMerge(Lnet/minecraft/world/entity/item/ItemEntity;)V", at = @At("HEAD"), cancellable = true)
    private void weaver$merge(ItemEntity other, CallbackInfo callback) {
        ItemEntity self = (ItemEntity) (Object) this;
        if (GameEvents.hasListeners(ItemMergeEvent.class)
                && GameEvents.canceled(GameEvents.post(new ItemMergeEvent(self, other), self.level()))) {
            callback.cancel();
        }
    }
}
