package net.weaver.api.game.event.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.weaver.api.game.event.block.LightningCopperCleanEvent;
import net.weaver.api.game.event.support.GameEvents;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

/** Lightning scraping copper: {@link LightningCopperCleanEvent} for the struck block and each random-walk step. */
@Mixin(LightningBolt.class)
public abstract class LightningCopperEventsMixin {
    @WrapOperation(method = "clearCopperOnLightningStrike(Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;)V",
            at = @At(value = "INVOKE",
                    target = "Lnet/minecraft/world/level/Level;setBlockAndUpdate(Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;)Z"))
    private static boolean weaver$struck(Level level, BlockPos pos, BlockState cleaned, Operation<Boolean> original) {
        BlockState state = level.getBlockState(pos);
        BlockState result = weaver$clean(level, pos, state, cleaned, true);
        return result != null && original.call(level, pos, result);
    }

    @ModifyExpressionValue(method = "randomStepCleaningCopper(Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;)Ljava/util/Optional;",
            at = @At(value = "INVOKE",
                    target = "Lnet/minecraft/world/level/block/WeatheringCopper;getPrevious(Lnet/minecraft/world/level/block/state/BlockState;)Ljava/util/Optional;"))
    private static Optional<BlockState> weaver$step(Optional<BlockState> previous, @Local(argsOnly = true) Level level,
                                                    @Local(ordinal = 1) BlockPos pos) {
        if (previous.isEmpty()) {
            return previous;
        }
        return Optional.ofNullable(weaver$clean(level, pos, level.getBlockState(pos), previous.get(), false));
    }

    /** Posts the event; the state to set, or {@code null} when canceled. */
    @Unique
    private static BlockState weaver$clean(Level level, BlockPos pos, BlockState state, BlockState cleaned, boolean struck) {
        if (level.isClientSide() || !GameEvents.hasListeners(LightningCopperCleanEvent.class)) {
            return cleaned;
        }
        LightningCopperCleanEvent event = GameEvents.post(new LightningCopperCleanEvent(level, pos.immutable(), state,
                cleaned, struck), level);
        return GameEvents.canceled(event) ? null : event.newState();
    }
}
