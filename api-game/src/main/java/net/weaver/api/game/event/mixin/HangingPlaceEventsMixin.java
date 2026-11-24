package net.weaver.api.game.event.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.world.entity.decoration.HangingEntity;
import net.minecraft.world.item.HangingEntityItem;
import net.minecraft.world.item.context.UseOnContext;
import net.weaver.api.game.event.support.GameEvents;
import net.weaver.api.game.event.world.HangingPlaceEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** Hanging paintings and frames: {@link HangingPlaceEvent} once the entity fits. */
@Mixin(HangingEntityItem.class)
public abstract class HangingPlaceEventsMixin {
    @WrapOperation(method = "useOn(Lnet/minecraft/world/item/context/UseOnContext;)Lnet/minecraft/world/InteractionResult;",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/decoration/HangingEntity;survives()Z"))
    private boolean weaver$place(HangingEntity entity, Operation<Boolean> original,
                                 @Local(argsOnly = true) UseOnContext context) {
        boolean survives = original.call(entity);
        if (survives && !context.getLevel().isClientSide() && GameEvents.hasListeners(HangingPlaceEvent.class)
                && GameEvents.canceled(GameEvents.post(new HangingPlaceEvent(entity, context.getPlayer(),
                context.getItemInHand().copy()), context.getLevel()))) {
            return false;
        }
        return survives;
    }
}
