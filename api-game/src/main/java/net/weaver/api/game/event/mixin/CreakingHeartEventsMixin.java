package net.weaver.api.game.event.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.monster.creaking.Creaking;
import net.minecraft.world.level.block.entity.CreakingHeartBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.weaver.api.game.event.block.ResinSpreadEvent;
import net.weaver.api.game.event.support.GameEvents;
import net.weaver.api.game.event.world.CreakingSpawnEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Creaking hearts: {@link CreakingSpawnEvent} before the creaking spawns, {@link ResinSpreadEvent} per resin clump. */
@Mixin(CreakingHeartBlockEntity.class)
public abstract class CreakingHeartEventsMixin {
    @Inject(method = "spawnProtector(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/level/block/entity/CreakingHeartBlockEntity;)Lnet/minecraft/world/entity/monster/creaking/Creaking;",
            at = @At("HEAD"), cancellable = true)
    private static void weaver$spawn(ServerLevel level, CreakingHeartBlockEntity heart,
                                     CallbackInfoReturnable<Creaking> callback) {
        if (GameEvents.hasListeners(CreakingSpawnEvent.class)
                && GameEvents.canceled(GameEvents.post(new CreakingSpawnEvent(level, heart.getBlockPos()), level))) {
            callback.setReturnValue(null);
        }
    }

    @WrapOperation(method = "lambda$spreadResin$1(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/util/RandomSource;Lorg/apache/commons/lang3/mutable/Mutable;Lnet/minecraft/core/BlockPos;)Lnet/minecraft/core/BlockPos$TraversalNodeStatus;",
            at = @At(value = "INVOKE",
                    target = "Lnet/minecraft/server/level/ServerLevel;setBlockAndUpdate(Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;)Z"))
    private static boolean weaver$resin(ServerLevel level, BlockPos pos, BlockState resin, Operation<Boolean> original) {
        if (!GameEvents.hasListeners(ResinSpreadEvent.class)) {
            return original.call(level, pos, resin);
        }
        ResinSpreadEvent event = GameEvents.post(new ResinSpreadEvent(level, pos.immutable(), resin), level);
        return !GameEvents.canceled(event) && original.call(level, pos, event.newState());
    }
}
