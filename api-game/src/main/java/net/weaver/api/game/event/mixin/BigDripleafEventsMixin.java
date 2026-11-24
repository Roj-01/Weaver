package net.weaver.api.game.event.mixin;

import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BigDripleafBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.Tilt;
import net.weaver.api.game.event.block.BigDripleafTiltEvent;
import net.weaver.api.game.event.support.GameEvents;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Big dripleaves tilting and springing back: {@link BigDripleafTiltEvent}. */
@Mixin(BigDripleafBlock.class)
public abstract class BigDripleafEventsMixin {
    @Inject(method = "setTiltAndScheduleTick(Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/properties/Tilt;Lnet/minecraft/sounds/SoundEvent;)V",
            at = @At("HEAD"), cancellable = true)
    private void weaver$tilt(BlockState state, Level level, BlockPos pos, Tilt tilt, SoundEvent sound, CallbackInfo callback) {
        if (weaver$canceled(state, level, pos, tilt)) {
            callback.cancel();
        }
    }

    @Inject(method = "resetTilt(Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;)V",
            at = @At("HEAD"), cancellable = true)
    private static void weaver$reset(BlockState state, Level level, BlockPos pos, CallbackInfo callback) {
        if (weaver$canceled(state, level, pos, Tilt.NONE)) {
            callback.cancel();
        }
    }

    @Unique
    private static boolean weaver$canceled(BlockState state, Level level, BlockPos pos, Tilt to) {
        if (level.isClientSide() || !state.hasProperty(BlockStateProperties.TILT)
                || !GameEvents.hasListeners(BigDripleafTiltEvent.class)) {
            return false;
        }
        Tilt from = state.getValue(BlockStateProperties.TILT);
        if (from == to) {
            return false;
        }
        return GameEvents.canceled(GameEvents.post(new BigDripleafTiltEvent(level, pos, from, to), level));
    }
}
