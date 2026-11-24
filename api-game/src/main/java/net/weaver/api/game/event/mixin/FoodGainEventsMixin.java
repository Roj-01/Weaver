package net.weaver.api.game.event.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodData;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.ItemStack;
import net.weaver.api.game.event.player.PlayerFoodGainEvent;
import net.weaver.api.game.event.support.FoodEvents;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** Eating food items: {@link PlayerFoodGainEvent} {@code ITEM}. */
@Mixin(FoodProperties.class)
public abstract class FoodGainEventsMixin {
    @WrapOperation(method = "onConsume(Lnet/minecraft/world/level/Level;Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/item/component/Consumable;)V",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/food/FoodData;eat(Lnet/minecraft/world/food/FoodProperties;)V"))
    private void weaver$eat(FoodData data, FoodProperties food, Operation<Void> original,
                            @Local(argsOnly = true) LivingEntity entity, @Local(argsOnly = true) ItemStack stack) {
        if (!(entity instanceof Player player)) {
            original.call(data, food);
            return;
        }
        FoodProperties changed = FoodEvents.gain(player, PlayerFoodGainEvent.Source.ITEM, stack.copy(),
                food.nutrition(), food.saturation(), food.canAlwaysEat());
        if (changed == FoodEvents.UNCHANGED) {
            original.call(data, food);
        } else if (changed != null) {
            original.call(data, changed);
        }
    }
}
