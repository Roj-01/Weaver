package net.weaver.api.game.event.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.block.SculkSpreader;
import net.minecraft.world.level.gameevent.GameEvent;
import net.weaver.api.game.event.block.SculkCatalystEvent;
import net.weaver.api.game.event.support.GameEvents;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** Sculk catalysts charging from a death: {@link SculkCatalystEvent}. */
@Mixin(targets = "net.minecraft.world.level.block.entity.SculkCatalystBlockEntity$CatalystListener")
public abstract class SculkCatalystEventsMixin {
    @WrapOperation(method = "handleGameEvent(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/core/Holder;Lnet/minecraft/world/level/gameevent/GameEvent$Context;Lnet/minecraft/world/phys/Vec3;)Z",
            at = @At(value = "INVOKE",
                    target = "Lnet/minecraft/world/level/block/SculkSpreader;addCursors(Lnet/minecraft/core/BlockPos;I)V"))
    private void weaver$charge(SculkSpreader spreader, BlockPos pos, int charge, Operation<Void> original,
                               @Local(argsOnly = true) ServerLevel level,
                               @Local(argsOnly = true) GameEvent.Context context) {
        if (!GameEvents.hasListeners(SculkCatalystEvent.class)
                || !(context.sourceEntity() instanceof LivingEntity entity)) {
            original.call(spreader, pos, charge);
            return;
        }
        SculkCatalystEvent event = GameEvents.post(new SculkCatalystEvent(level, pos.immutable(), entity, charge), level);
        if (!GameEvents.canceled(event) && event.charge() > 0) {
            original.call(spreader, pos, event.charge());
        }
    }
}
