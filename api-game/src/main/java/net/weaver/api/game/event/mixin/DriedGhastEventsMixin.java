package net.weaver.api.game.event.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.DriedGhastBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.weaver.api.game.event.block.DriedGhastHydrationEvent;
import net.weaver.api.game.event.support.GameEvents;
import net.weaver.api.game.event.world.GhastlingHatchEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Dried ghast blocks getting wetter or drying out ({@link DriedGhastHydrationEvent}) and hatching a ghastling
 * ({@link GhastlingHatchEvent}).
 */
@Mixin(DriedGhastBlock.class)
public abstract class DriedGhastEventsMixin {
    @WrapOperation(method = {
            "tick(Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/core/BlockPos;Lnet/minecraft/util/RandomSource;)V",
            "tickWaterlogged(Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/core/BlockPos;Lnet/minecraft/util/RandomSource;)V"},
            at = @At(value = "INVOKE",
                    target = "Lnet/minecraft/server/level/ServerLevel;setBlock(Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;I)Z"))
    private boolean weaver$hydration(ServerLevel level, BlockPos pos, BlockState changed, int flags,
            Operation<Boolean> original, BlockState state, ServerLevel tickLevel, BlockPos tickPos, RandomSource random) {
        if (!GameEvents.hasListeners(DriedGhastHydrationEvent.class) || !changed.hasProperty(DriedGhastBlock.HYDRATION_LEVEL)
                || !state.hasProperty(DriedGhastBlock.HYDRATION_LEVEL)) {
            return original.call(level, pos, changed, flags);
        }
        int before = state.getValue(DriedGhastBlock.HYDRATION_LEVEL);
        int after = changed.getValue(DriedGhastBlock.HYDRATION_LEVEL);
        DriedGhastHydrationEvent event = GameEvents.post(new DriedGhastHydrationEvent(level, pos, state, before, after),
                level);
        if (GameEvents.canceled(event)) {
            return false;
        }
        int wanted = Mth.clamp(event.newHydration(), 0, DriedGhastBlock.MAX_HYDRATION_LEVEL);
        BlockState result = wanted == after ? changed : changed.setValue(DriedGhastBlock.HYDRATION_LEVEL, wanted);
        return original.call(level, pos, result, flags);
    }

    @Inject(method = "spawnGhastling(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;)V",
            at = @At("HEAD"), cancellable = true)
    private void weaver$hatch(ServerLevel level, BlockPos pos, BlockState state, CallbackInfo callback) {
        if (GameEvents.hasListeners(GhastlingHatchEvent.class)
                && GameEvents.canceled(GameEvents.post(new GhastlingHatchEvent(level, pos, state), level))) {
            callback.cancel();
        }
    }
}
