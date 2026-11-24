package net.weaver.api.game.event.mixin;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.raid.Raid;
import net.weaver.api.event.LogicalSide;
import net.weaver.api.game.event.support.GameEvents;
import net.weaver.api.game.event.world.RaidFinishEvent;
import net.weaver.api.game.event.world.RaidWaveEvent;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Raids: {@link RaidFinishEvent} when a raid ends, {@link RaidWaveEvent} after each wave. */
@Mixin(Raid.class)
public abstract class RaidEventsMixin {
    @Unique
    private boolean weaver$wasRunning;

    @Inject(method = "tick(Lnet/minecraft/server/level/ServerLevel;)V",
            at = @At(value = "FIELD", target = "Lnet/minecraft/world/entity/raid/Raid;status:Lnet/minecraft/world/entity/raid/Raid$RaidStatus;",
                    opcode = Opcodes.PUTFIELD, shift = At.Shift.AFTER))
    private void weaver$ended(ServerLevel level, CallbackInfo callback) {
        Raid self = (Raid) (Object) this;
        if (!GameEvents.hasListeners(RaidFinishEvent.class)) {
            return;
        }
        if (self.isVictory()) {
            GameEvents.post(new RaidFinishEvent(self, RaidFinishEvent.Outcome.VICTORY), level);
        } else if (self.isLoss()) {
            GameEvents.post(new RaidFinishEvent(self, RaidFinishEvent.Outcome.LOSS), level);
        }
    }

    @Inject(method = "stop()V", at = @At("HEAD"))
    private void weaver$stopping(CallbackInfo callback) {
        Raid self = (Raid) (Object) this;
        weaver$wasRunning = !self.isOver() && !self.isStopped();
    }

    @Inject(method = "stop()V", at = @At("TAIL"))
    private void weaver$stopped(CallbackInfo callback) {
        if (weaver$wasRunning && GameEvents.hasListeners(RaidFinishEvent.class)) {
            GameEvents.post(new RaidFinishEvent((Raid) (Object) this, RaidFinishEvent.Outcome.STOPPED),
                    LogicalSide.SERVER);
        }
        weaver$wasRunning = false;
    }

    @Inject(method = "spawnGroup(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/core/BlockPos;)V",
            at = @At("RETURN"))
    private void weaver$wave(ServerLevel level, BlockPos pos, CallbackInfo callback) {
        if (GameEvents.hasListeners(RaidWaveEvent.class)) {
            GameEvents.post(new RaidWaveEvent(level, (Raid) (Object) this, pos.immutable()), level);
        }
    }
}
