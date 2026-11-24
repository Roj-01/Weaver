package net.weaver.api.game.event.mixin;

import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.DragonEggBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.weaver.api.game.event.block.DragonEggTeleportEvent;
import net.weaver.api.game.event.support.GameEvents;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Dragon egg teleports: {@link DragonEggTeleportEvent}, once vanilla found a free spot. */
@Mixin(DragonEggBlock.class)
public abstract class DragonEggEventsMixin {
    @Inject(method = "teleport(Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;)V",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/Level;levelEvent(ILnet/minecraft/core/BlockPos;I)V"),
            cancellable = true)
    private void weaver$teleport(BlockState state, Level level, BlockPos pos, CallbackInfo callback,
                                 @Local(ordinal = 1) BlockPos target) {
        if (GameEvents.hasListeners(DragonEggTeleportEvent.class)
                && GameEvents.canceled(GameEvents.post(new DragonEggTeleportEvent(level, pos.immutable(), target.immutable()),
                level))) {
            callback.cancel();
        }
    }
}
