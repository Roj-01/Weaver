package net.weaver.api.game.event.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.ComposterBlock;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.providers.number.ints.ResolvableInt;
import net.weaver.api.game.event.block.ComposterFillEvent;
import net.weaver.api.game.event.support.GameEvents;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** Composters: {@link ComposterFillEvent} with the rolled layer count. */
@Mixin(ComposterBlock.class)
public abstract class ComposterEventsMixin {
    @WrapOperation(method = "addLayer(Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/item/component/Compostable;)Lnet/minecraft/world/level/block/state/BlockState;",
            at = @At(value = "INVOKE",
                    target = "Lnet/minecraft/world/level/storage/loot/providers/number/ints/ResolvableInt;get(Lnet/minecraft/world/level/storage/loot/LootContext;I)I"))
    private static int weaver$layers(ResolvableInt layers, LootContext context, int fallback,
                                     Operation<Integer> original, @Local(argsOnly = true) Entity entity,
                                     @Local(argsOnly = true) ServerLevel level, @Local(argsOnly = true) BlockPos pos) {
        int rolled = original.call(layers, context, fallback);
        if (!GameEvents.hasListeners(ComposterFillEvent.class)) {
            return rolled;
        }
        ComposterFillEvent event = GameEvents.post(new ComposterFillEvent(level, pos.immutable(), entity, rolled),
                level);
        return GameEvents.canceled(event) ? 0 : event.layers();
    }
}
