package net.weaver.api.game.event.mixin;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.FarmlandBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.weaver.api.game.event.block.BlockFadeEvent;
import net.weaver.api.game.event.support.GameEvents;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

/** Dry farmland with nothing planted turning back to dirt: {@link BlockFadeEvent} {@code FARMLAND_DRY}. */
@Mixin(FarmlandBlock.class)
public abstract class FarmlandDryEventsMixin {
    @Shadow
    @Final
    private Block baseBlock;

    @WrapWithCondition(method = "randomTick(Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/core/BlockPos;Lnet/minecraft/util/RandomSource;)V",
            at = @At(value = "INVOKE",
                    target = "Lnet/minecraft/world/level/block/FarmlandBlock;turnToBaseBlock(Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;)V"))
    private boolean weaver$dry(FarmlandBlock self, Entity entity, BlockState state, Level level, BlockPos pos) {
        return !GameEvents.hasListeners(BlockFadeEvent.class)
                || !GameEvents.canceled(GameEvents.post(new BlockFadeEvent(level, pos.immutable(), state,
                baseBlock.defaultBlockState(), BlockFadeEvent.Cause.FARMLAND_DRY), level));
    }
}
