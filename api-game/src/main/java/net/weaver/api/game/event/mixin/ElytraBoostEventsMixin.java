package net.weaver.api.game.event.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.FireworkRocketItem;
import net.weaver.api.game.event.player.ElytraBoostEvent;
import net.weaver.api.game.event.support.GameEvents;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** Firework boosts while gliding: {@link ElytraBoostEvent}; a canceled boost leaves the rocket unused. */
@Mixin(FireworkRocketItem.class)
public abstract class ElytraBoostEventsMixin {
    @WrapOperation(method = "use(Lnet/minecraft/world/level/Level;Lnet/minecraft/world/entity/player/Player;Lnet/minecraft/world/InteractionHand;)Lnet/minecraft/world/InteractionResult;",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/player/Player;isFallFlying()Z"))
    private boolean weaver$boost(Player player, Operation<Boolean> original, @Local(argsOnly = true) InteractionHand hand) {
        if (!original.call(player)) {
            return false;
        }
        return !GameEvents.hasListeners(ElytraBoostEvent.class)
                || !GameEvents.canceled(GameEvents.post(new ElytraBoostEvent(player, player.getItemInHand(hand)),
                player.level()));
    }
}
