package net.weaver.api.game.event.mixin;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.SculkSensorBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.weaver.api.game.event.block.SculkSensorActivateEvent;
import net.weaver.api.game.event.support.GameEvents;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Sculk sensors (and calibrated ones) activating: {@link SculkSensorActivateEvent}; a changed power re-runs the activation. */
@Mixin(SculkSensorBlock.class)
public abstract class SculkSensorEventsMixin {
    @Unique
    private static final ThreadLocal<Boolean> weaver$reinvoking = ThreadLocal.withInitial(() -> false);

    @Inject(method = "activate(Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;II)V",
            at = @At("HEAD"), cancellable = true)
    private void weaver$activate(Entity source, Level level, BlockPos pos, BlockState state, int power, int frequency,
                                 CallbackInfo callback) {
        if (weaver$reinvoking.get() || !GameEvents.hasListeners(SculkSensorActivateEvent.class)) {
            return;
        }
        SculkSensorActivateEvent event = GameEvents.post(new SculkSensorActivateEvent(level, pos.immutable(), state, source,
                power, frequency), level);
        if (GameEvents.canceled(event)) {
            callback.cancel();
        } else if (event.power() != power) {
            callback.cancel();
            weaver$reinvoking.set(true);
            try {
                ((SculkSensorBlock) (Object) this).activate(source, level, pos, state, event.power(), frequency);
            } finally {
                weaver$reinvoking.set(false);
            }
        }
    }
}
