package net.weaver.api.game.event.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.CoralBlock;
import net.minecraft.world.level.block.CoralFanBlock;
import net.minecraft.world.level.block.CoralPlantBlock;
import net.minecraft.world.level.block.CoralWallFanBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.weaver.api.game.event.block.BlockFadeEvent;
import net.weaver.api.game.event.support.GameEvents;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** Coral dying out of water: {@link BlockFadeEvent} {@code CORAL_DEATH}. */
@Mixin({CoralBlock.class, CoralPlantBlock.class, CoralFanBlock.class, CoralWallFanBlock.class})
public abstract class CoralEventsMixin {
    @WrapOperation(method = "tick(Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/core/BlockPos;Lnet/minecraft/util/RandomSource;)V",
            at = @At(value = "INVOKE",
                    target = "Lnet/minecraft/server/level/ServerLevel;setBlock(Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;I)Z"))
    private boolean weaver$die(ServerLevel level, BlockPos pos, BlockState dead, int flags, Operation<Boolean> original) {
        if (GameEvents.hasListeners(BlockFadeEvent.class)
                && GameEvents.canceled(GameEvents.post(new BlockFadeEvent(level, pos.immutable(), level.getBlockState(pos),
                dead, BlockFadeEvent.Cause.CORAL_DEATH), level))) {
            return false;
        }
        return original.call(level, pos, dead, flags);
    }
}
