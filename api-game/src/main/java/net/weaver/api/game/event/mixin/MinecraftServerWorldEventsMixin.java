package net.weaver.api.game.event.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.network.protocol.status.ServerStatus;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.saveddata.WeatherData;
import net.weaver.api.game.event.support.GameEvents;
import net.weaver.api.game.event.support.WeatherEvents;
import net.weaver.api.game.event.world.ServerStatusEvent;
import net.weaver.api.game.event.world.WeatherChangeEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Server-wide: {@link WeatherChangeEvent} from {@code /weather}, and {@link ServerStatusEvent}. */
@Mixin(MinecraftServer.class)
public abstract class MinecraftServerWorldEventsMixin {
    private static final String SET_WEATHER = "setWeatherParameters(IIZZ)V";

    @WrapOperation(method = SET_WEATHER,
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/saveddata/WeatherData;setRaining(Z)V"))
    private void weaver$commandRain(WeatherData data, boolean raining, Operation<Void> original) {
        if (WeatherEvents.allowed((MinecraftServer) (Object) this, WeatherChangeEvent.Kind.RAIN,
                data.isRaining(), raining, WeatherChangeEvent.Cause.COMMAND)) {
            original.call(data, raining);
        }
    }

    @WrapOperation(method = SET_WEATHER,
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/saveddata/WeatherData;setThundering(Z)V"))
    private void weaver$commandThunder(WeatherData data, boolean thundering, Operation<Void> original) {
        if (WeatherEvents.allowed((MinecraftServer) (Object) this, WeatherChangeEvent.Kind.THUNDER,
                data.isThundering(), thundering, WeatherChangeEvent.Cause.COMMAND)) {
            original.call(data, thundering);
        }
    }

    @Inject(method = "buildServerStatus()Lnet/minecraft/network/protocol/status/ServerStatus;",
            at = @At("RETURN"), cancellable = true)
    private void weaver$status(CallbackInfoReturnable<ServerStatus> callback) {
        ServerStatus status = callback.getReturnValue();
        if (status == null || !GameEvents.hasListeners(ServerStatusEvent.class)) {
            return;
        }
        ServerStatusEvent event = GameEvents.post(new ServerStatusEvent((MinecraftServer) (Object) this, status),
                net.weaver.api.event.LogicalSide.SERVER);
        if (event.status() != status) {
            callback.setReturnValue(event.status());
        }
    }
}
