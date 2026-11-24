package net.weaver.api.game.event.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodConstants;
import net.minecraft.world.food.FoodData;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.CakeBlock;
import net.weaver.api.game.event.player.PlayerFoodGainEvent;
import net.weaver.api.game.event.support.FoodEvents;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** Eating cake: {@link PlayerFoodGainEvent} {@code CAKE}. */
@Mixin(CakeBlock.class)
public abstract class CakeBlockEventsMixin {
    @WrapOperation(method = "eat(Lnet/minecraft/world/level/LevelAccessor;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/entity/player/Player;)Lnet/minecraft/world/InteractionResult;",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/food/FoodData;eat(IF)V"))
    private static void weaver$eat(FoodData data, int nutrition, float modifier, Operation<Void> original,
                                   @Local(argsOnly = true) Player player) {
        FoodProperties changed = FoodEvents.gain(player, PlayerFoodGainEvent.Source.CAKE, ItemStack.EMPTY,
                nutrition, FoodConstants.saturationByModifier(nutrition, modifier), true);
        if (changed == FoodEvents.UNCHANGED) {
            original.call(data, nutrition, modifier);
        } else if (changed != null) {
            data.eat(changed);
        }
    }
}
