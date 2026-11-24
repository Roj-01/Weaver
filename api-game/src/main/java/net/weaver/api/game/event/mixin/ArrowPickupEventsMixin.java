package net.weaver.api.game.event.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.weaver.api.game.event.player.ArrowPickupEvent;
import net.weaver.api.game.event.support.GameEvents;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** Picking up arrows and tridents: {@link ArrowPickupEvent}, for the ones the player may pick up. */
@Mixin(AbstractArrow.class)
public abstract class ArrowPickupEventsMixin {
    @WrapOperation(method = "playerTouch(Lnet/minecraft/world/entity/player/Player;)V",
            at = @At(value = "INVOKE",
                    target = "Lnet/minecraft/world/entity/projectile/arrow/AbstractArrow;tryPickup(Lnet/minecraft/world/entity/player/Player;)Z"))
    private boolean weaver$pickup(AbstractArrow arrow, Player player, Operation<Boolean> original) {
        boolean allowed = arrow.pickup == AbstractArrow.Pickup.ALLOWED
                || arrow.pickup == AbstractArrow.Pickup.CREATIVE_ONLY && player.hasInfiniteMaterials();
        if (allowed && GameEvents.hasListeners(ArrowPickupEvent.class)
                && GameEvents.canceled(GameEvents.post(new ArrowPickupEvent(player, arrow), arrow.level()))) {
            return false;
        }
        return original.call(arrow, player);
    }
}
