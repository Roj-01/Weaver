package net.weaver.api.game.event.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodData;
import net.weaver.api.game.event.player.PlayerExhaustionEvent;
import net.weaver.api.game.event.support.GameEvents;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** Exhaustion: {@link PlayerExhaustionEvent} before it is added to the food data. */
@Mixin(Player.class)
public abstract class PlayerExhaustionEventsMixin {
    @WrapOperation(method = "causeFoodExhaustion(F)V",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/food/FoodData;addExhaustion(F)V"))
    private void weaver$exhaust(FoodData data, float amount, Operation<Void> original) {
        if (!GameEvents.hasListeners(PlayerExhaustionEvent.class)) {
            original.call(data, amount);
            return;
        }
        Player self = (Player) (Object) this;
        PlayerExhaustionEvent event = GameEvents.post(new PlayerExhaustionEvent(self, amount), self.level());
        if (!GameEvents.canceled(event)) {
            original.call(data, event.amount());
        }
    }
}
