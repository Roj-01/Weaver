package net.weaver.api.game.event.mixin;

import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.clock.ClockTimeMarker;
import net.minecraft.world.clock.ServerClockManager;
import net.minecraft.world.clock.WorldClock;
import net.weaver.api.event.LogicalSide;
import net.weaver.api.game.event.support.GameEvents;
import net.weaver.api.game.event.world.WorldClockChangeEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** World clock changes (time command, sleeping, mods): {@link WorldClockChangeEvent}. */
@Mixin(ServerClockManager.class)
public abstract class WorldClockEventsMixin {
    @Inject(method = "setTotalTicks(Lnet/minecraft/core/Holder;J)V", at = @At("HEAD"), cancellable = true)
    private void weaver$set(Holder<WorldClock> clock, long ticks, CallbackInfo callback) {
        if (weaver$canceled(clock, WorldClockChangeEvent.Kind.SET, ticks, null, false, 0.0F)) {
            callback.cancel();
        }
    }

    @Inject(method = "addTicks(Lnet/minecraft/core/Holder;I)V", at = @At("HEAD"), cancellable = true)
    private void weaver$add(Holder<WorldClock> clock, int ticks, CallbackInfo callback) {
        if (weaver$canceled(clock, WorldClockChangeEvent.Kind.ADD, ticks, null, false, 0.0F)) {
            callback.cancel();
        }
    }

    @Inject(method = "moveToTimeMarker(Lnet/minecraft/core/Holder;Lnet/minecraft/resources/ResourceKey;)Lnet/minecraft/world/clock/ServerClockManager$MoveResult;",
            at = @At("HEAD"), cancellable = true)
    private void weaver$marker(Holder<WorldClock> clock, ResourceKey<ClockTimeMarker> marker,
                               CallbackInfoReturnable<ServerClockManager.MoveResult> callback) {
        if (weaver$canceled(clock, WorldClockChangeEvent.Kind.MARKER, 0L, marker, false, 0.0F)) {
            callback.setReturnValue(ServerClockManager.MoveResult.NOT_MOVED);
        }
    }

    @Inject(method = "setPaused(Lnet/minecraft/core/Holder;Z)V", at = @At("HEAD"), cancellable = true)
    private void weaver$pause(Holder<WorldClock> clock, boolean paused, CallbackInfo callback) {
        if (weaver$canceled(clock, WorldClockChangeEvent.Kind.PAUSE, 0L, null, paused, 0.0F)) {
            callback.cancel();
        }
    }

    @Inject(method = "setRate(Lnet/minecraft/core/Holder;F)V", at = @At("HEAD"), cancellable = true)
    private void weaver$rate(Holder<WorldClock> clock, float rate, CallbackInfo callback) {
        if (weaver$canceled(clock, WorldClockChangeEvent.Kind.RATE, 0L, null, false, rate)) {
            callback.cancel();
        }
    }

    @Unique
    private static boolean weaver$canceled(Holder<WorldClock> clock, WorldClockChangeEvent.Kind kind, long ticks,
                                           ResourceKey<ClockTimeMarker> marker, boolean paused, float rate) {
        return GameEvents.hasListeners(WorldClockChangeEvent.class)
                && GameEvents.canceled(GameEvents.post(new WorldClockChangeEvent(clock, kind, ticks, marker, paused, rate),
                LogicalSide.SERVER));
    }
}
