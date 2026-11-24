package net.weaver.api.game.event.mixin;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.TurtleEggBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.weaver.api.game.event.block.BlockEggHatchEvent;
import net.weaver.api.game.event.block.TurtleEggTrampleEvent;
import net.weaver.api.game.event.support.GameEvents;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** Turtle eggs: {@link BlockEggHatchEvent} {@code TURTLE} when they crack or hatch, {@link TurtleEggTrampleEvent} when trampled. */
@Mixin(TurtleEggBlock.class)
public abstract class TurtleEggEventsMixin {
    /** The sand check runs only once the hatch roll passed, so a {@code true} here means the eggs change now. */
    @WrapOperation(method = "randomTick(Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/core/BlockPos;Lnet/minecraft/util/RandomSource;)V",
            at = @At(value = "INVOKE",
                    target = "Lnet/minecraft/world/level/block/TurtleEggBlock;onSand(Lnet/minecraft/world/level/BlockGetter;Lnet/minecraft/core/BlockPos;)Z"))
    private boolean weaver$hatch(BlockGetter getter, BlockPos sandCheck, Operation<Boolean> original,
                                 @Local(argsOnly = true) BlockState state, @Local(argsOnly = true) ServerLevel level,
                                 @Local(argsOnly = true) BlockPos pos) {
        if (!original.call(getter, sandCheck)) {
            return false;
        }
        if (!GameEvents.hasListeners(BlockEggHatchEvent.class)) {
            return true;
        }
        int stage = state.getValue(TurtleEggBlock.HATCH);
        return !GameEvents.canceled(GameEvents.post(new BlockEggHatchEvent(level, pos.immutable(), state, stage,
                stage >= TurtleEggBlock.MAX_HATCH_LEVEL, BlockEggHatchEvent.Kind.TURTLE), level));
    }

    @WrapWithCondition(method = "destroyEgg(Lnet/minecraft/world/level/Level;Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/entity/Entity;I)V",
            at = @At(value = "INVOKE",
                    target = "Lnet/minecraft/world/level/block/TurtleEggBlock;decreaseEggs(Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;)V"))
    private boolean weaver$trample(TurtleEggBlock self, Level level, BlockPos pos, BlockState state,
                                   @Local(argsOnly = true) Entity entity) {
        return !GameEvents.hasListeners(TurtleEggTrampleEvent.class)
                || !GameEvents.canceled(GameEvents.post(new TurtleEggTrampleEvent(level, pos.immutable(), state, entity),
                level));
    }
}
