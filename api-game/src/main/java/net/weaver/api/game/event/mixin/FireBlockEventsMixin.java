package net.weaver.api.game.event.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.FireBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.weaver.api.game.event.block.BlockBurnEvent;
import net.weaver.api.game.event.block.FireSpreadEvent;
import net.weaver.api.game.event.support.GameEvents;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Fire: {@link BlockBurnEvent} when a neighbor burns away, {@link FireSpreadEvent} when fire spreads. */
@Mixin(FireBlock.class)
public abstract class FireBlockEventsMixin {
    /** The second {@code getBlockState} in {@code checkBurnOut} runs only once the burn chance passed. */
    @Inject(method = "checkBurnOut(Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;ILnet/minecraft/util/RandomSource;I)V",
            at = @At(value = "INVOKE",
                    target = "Lnet/minecraft/world/level/Level;getBlockState(Lnet/minecraft/core/BlockPos;)Lnet/minecraft/world/level/block/state/BlockState;",
                    ordinal = 1),
            cancellable = true)
    private void weaver$burn(Level level, BlockPos pos, int chance, RandomSource random, int age,
                             CallbackInfo callback) {
        if (!GameEvents.hasListeners(BlockBurnEvent.class)) {
            return;
        }
        BlockBurnEvent event = new BlockBurnEvent(level, pos.immutable(), level.getBlockState(pos));
        if (GameEvents.canceled(GameEvents.post(event, level))) {
            callback.cancel();
        }
    }

    @WrapOperation(method = "tick(Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/core/BlockPos;Lnet/minecraft/util/RandomSource;)V",
            at = @At(value = "INVOKE",
                    target = "Lnet/minecraft/server/level/ServerLevel;setBlockAndUpdate(Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;)Z"))
    private boolean weaver$spread(ServerLevel level, BlockPos target, BlockState fire, Operation<Boolean> original,
                                  @Local(argsOnly = true) BlockPos source) {
        if (GameEvents.hasListeners(FireSpreadEvent.class)) {
            FireSpreadEvent event = new FireSpreadEvent(level, source.immutable(), target.immutable(), fire);
            if (GameEvents.canceled(GameEvents.post(event, level))) {
                return false;
            }
        }
        return original.call(level, target, fire);
    }
}
