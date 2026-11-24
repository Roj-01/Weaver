package net.weaver.api.game.event.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.CauldronBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.weaver.api.game.event.block.CauldronLevelChangeEvent;
import net.weaver.api.game.event.support.GameEvents;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

/** Empty cauldrons filled by weather or dripstone: {@link CauldronLevelChangeEvent}. */
@Mixin(CauldronBlock.class)
public abstract class EmptyCauldronEventsMixin {
    private static final String SET_BLOCK = "Lnet/minecraft/world/level/Level;setBlockAndUpdate(Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;)Z";

    @WrapOperation(method = "handlePrecipitation(Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/biome/Biome$Precipitation;)V",
            at = @At(value = "INVOKE", target = SET_BLOCK))
    private boolean weaver$rain(Level level, BlockPos pos, BlockState state, Operation<Boolean> original) {
        return weaver$allowed(level, pos, state, CauldronLevelChangeEvent.Cause.PRECIPITATION)
                && original.call(level, pos, state);
    }

    @WrapOperation(method = "receiveStalactiteDrip(Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/material/Fluid;)V",
            at = @At(value = "INVOKE", target = SET_BLOCK))
    private boolean weaver$drip(Level level, BlockPos pos, BlockState state, Operation<Boolean> original) {
        return weaver$allowed(level, pos, state, CauldronLevelChangeEvent.Cause.DRIPSTONE) && original.call(level, pos, state);
    }

    @Unique
    private static boolean weaver$allowed(Level level, BlockPos pos, BlockState newState, CauldronLevelChangeEvent.Cause cause) {
        return !GameEvents.hasListeners(CauldronLevelChangeEvent.class)
                || !GameEvents.canceled(GameEvents.post(new CauldronLevelChangeEvent(level, pos.immutable(),
                level.getBlockState(pos), newState, cause), level));
    }
}
