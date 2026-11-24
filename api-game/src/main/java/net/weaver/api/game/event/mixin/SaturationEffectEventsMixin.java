package net.weaver.api.game.event.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodConstants;
import net.minecraft.world.food.FoodData;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.ItemStack;
import net.weaver.api.game.event.player.PlayerFoodGainEvent;
import net.weaver.api.game.event.support.FoodEvents;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** The Saturation effect: {@link PlayerFoodGainEvent} {@code EFFECT}. */
@Mixin(targets = "net.minecraft.world.effect.SaturationMobEffect")
public abstract class SaturationEffectEventsMixin {
    @WrapOperation(method = "applyEffectTick(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/entity/LivingEntity;I)Z",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/food/FoodData;eat(IF)V"))
    private void weaver$saturate(FoodData data, int nutrition, float modifier, Operation<Void> original,
                                 @Local(argsOnly = true) LivingEntity entity) {
        if (!(entity instanceof Player player)) {
            original.call(data, nutrition, modifier);
            return;
        }
        FoodProperties changed = FoodEvents.gain(player, PlayerFoodGainEvent.Source.EFFECT, ItemStack.EMPTY,
                nutrition, FoodConstants.saturationByModifier(nutrition, modifier), true);
        if (changed == FoodEvents.UNCHANGED) {
            original.call(data, nutrition, modifier);
        } else if (changed != null) {
            data.eat(changed);
        }
    }
}
