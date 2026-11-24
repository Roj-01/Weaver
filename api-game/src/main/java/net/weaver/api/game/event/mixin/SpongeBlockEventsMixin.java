package net.weaver.api.game.event.mixin;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.SpongeBlock;
import net.weaver.api.game.event.block.SpongeAbsorbEvent;
import net.weaver.api.game.event.support.GameEvents;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Sponges soaking up water: {@link SpongeAbsorbEvent}. */
@Mixin(SpongeBlock.class)
public abstract class SpongeBlockEventsMixin {
    @Inject(method = "tryAbsorbWater(Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;)V",
            at = @At("HEAD"), cancellable = true)
    private void weaver$absorb(Level level, BlockPos pos, CallbackInfo callback) {
        if (GameEvents.hasListeners(SpongeAbsorbEvent.class)
                && GameEvents.canceled(GameEvents.post(new SpongeAbsorbEvent(level, pos.immutable()), level))) {
            callback.cancel();
        }
    }
}
