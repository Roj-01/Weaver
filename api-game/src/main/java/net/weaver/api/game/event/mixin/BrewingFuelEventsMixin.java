package net.weaver.api.game.event.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.BrewingFuel;
import net.minecraft.world.level.block.entity.BrewingStandBlockEntity;
import net.weaver.api.game.event.block.BrewingFuelEvent;
import net.weaver.api.game.event.support.GameEvents;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** Brewing fuel: {@link BrewingFuelEvent} at the uses lookup in {@code serverTick}. */
@Mixin(BrewingStandBlockEntity.class)
public abstract class BrewingFuelEventsMixin {
    @WrapOperation(method = "serverTick(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/level/block/entity/BrewingStandBlockEntity;)V",
            at = @At(value = "INVOKE",
                    target = "Lnet/minecraft/world/level/block/entity/BrewingStandBlockEntity;getUses(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/item/component/BrewingFuel;)I"))
    private static int weaver$fuel(BrewingStandBlockEntity stand, ServerLevel level, BrewingFuel fuel,
                                   Operation<Integer> original, @Local(argsOnly = true) BlockPos pos) {
        int uses = original.call(stand, level, fuel);
        if (!GameEvents.hasListeners(BrewingFuelEvent.class)) {
            return uses;
        }
        ItemStack item = stand.getItem(4).copy();
        return GameEvents.post(new BrewingFuelEvent(level, pos.immutable(), stand, item, uses), level).uses();
    }
}
