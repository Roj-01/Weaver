package net.weaver.api.game.event.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity;
import net.weaver.api.game.event.block.FurnaceBurnEvent;
import net.weaver.api.game.event.support.GameEvents;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** Furnaces lighting fuel: {@link FurnaceBurnEvent} at the burn duration lookup in {@code serverTick}. */
@Mixin(AbstractFurnaceBlockEntity.class)
public abstract class FurnaceEventsMixin {
    @WrapOperation(method = "serverTick(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/level/block/entity/AbstractFurnaceBlockEntity;)V",
            at = @At(value = "INVOKE",
                    target = "Lnet/minecraft/world/level/block/entity/AbstractFurnaceBlockEntity;getBurnDuration(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/item/ItemStack;)I"))
    private static int weaver$burn(AbstractFurnaceBlockEntity furnace, ServerLevel level, ItemStack fuel,
                                   Operation<Integer> original, @Local(argsOnly = true) BlockPos pos) {
        int burnTime = original.call(furnace, level, fuel);
        if (burnTime <= 0 || !GameEvents.hasListeners(FurnaceBurnEvent.class)) {
            return burnTime;
        }
        FurnaceBurnEvent event = GameEvents.post(new FurnaceBurnEvent(level, pos.immutable(), furnace, fuel.copy(),
                burnTime), level);
        // A burn time of 0 leaves the furnace unlit, and vanilla only uses fuel up when it lights.
        return GameEvents.canceled(event) ? 0 : event.burnTime();
    }
}
