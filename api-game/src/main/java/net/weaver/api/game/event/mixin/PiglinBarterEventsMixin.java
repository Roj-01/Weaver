package net.weaver.api.game.event.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.world.entity.monster.piglin.Piglin;
import net.minecraft.world.entity.monster.piglin.PiglinAi;
import net.minecraft.world.item.ItemStack;
import net.weaver.api.game.event.living.PiglinBarterEvent;
import net.weaver.api.game.event.support.GameEvents;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** Piglin bartering: {@link PiglinBarterEvent} with the rolled outcome, before it is thrown. */
@Mixin(PiglinAi.class)
public abstract class PiglinBarterEventsMixin {
    @WrapOperation(method = "stopHoldingOffHandItem(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/entity/monster/piglin/Piglin;Z)V",
            at = @At(value = "INVOKE",
                    target = "Lnet/minecraft/world/entity/monster/piglin/PiglinAi;getBarterResponseItems(Lnet/minecraft/world/entity/monster/piglin/Piglin;)Ljava/util/List;"))
    private static List<ItemStack> weaver$barter(Piglin piglin, Operation<List<ItemStack>> original,
                                                 @Local(ordinal = 0) ItemStack given) {
        List<ItemStack> outcome = original.call(piglin);
        if (!GameEvents.hasListeners(PiglinBarterEvent.class)) {
            return outcome;
        }
        PiglinBarterEvent event = GameEvents.post(new PiglinBarterEvent(piglin, given.copy(), outcome),
                piglin.level());
        if (GameEvents.canceled(event)) {
            return new ArrayList<>();
        }
        List<ItemStack> thrown = new ArrayList<>(event.outcome().size());
        for (ItemStack stack : event.outcome()) {
            if (stack != null && !stack.isEmpty()) {
                thrown.add(stack);
            }
        }
        return thrown;
    }
}
