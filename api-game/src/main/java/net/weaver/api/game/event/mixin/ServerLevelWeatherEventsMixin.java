package net.weaver.api.game.event.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.saveddata.WeatherData;
import net.weaver.api.game.event.support.GameEvents;
import net.weaver.api.game.event.support.WeatherEvents;
import net.weaver.api.game.event.world.PrecipitationFormEvent;
import net.weaver.api.game.event.world.WeatherChangeEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Weather in a server level: {@link WeatherChangeEvent} for the natural cycle and for the reset
 * after sleeping, and {@link PrecipitationFormEvent} for ice and snow formed by the weather.
 */
@Mixin(ServerLevel.class)
public abstract class ServerLevelWeatherEventsMixin {
    private static final String SET_RAINING = "Lnet/minecraft/world/level/saveddata/WeatherData;setRaining(Z)V";
    private static final String SET_THUNDERING = "Lnet/minecraft/world/level/saveddata/WeatherData;setThundering(Z)V";

    @WrapOperation(method = "advanceWeatherCycle()V", at = @At(value = "INVOKE", target = SET_RAINING))
    private void weaver$cycleRain(WeatherData data, boolean raining, Operation<Void> original) {
        if (WeatherEvents.allowed(((ServerLevel) (Object) this).getServer(), WeatherChangeEvent.Kind.RAIN,
                data.isRaining(), raining, WeatherChangeEvent.Cause.NATURAL)) {
            original.call(data, raining);
        }
    }

    @WrapOperation(method = "advanceWeatherCycle()V", at = @At(value = "INVOKE", target = SET_THUNDERING))
    private void weaver$cycleThunder(WeatherData data, boolean thundering, Operation<Void> original) {
        if (WeatherEvents.allowed(((ServerLevel) (Object) this).getServer(), WeatherChangeEvent.Kind.THUNDER,
                data.isThundering(), thundering, WeatherChangeEvent.Cause.NATURAL)) {
            original.call(data, thundering);
        }
    }

    @WrapOperation(method = "resetWeatherCycle()V", at = @At(value = "INVOKE", target = SET_RAINING))
    private void weaver$sleepRain(WeatherData data, boolean raining, Operation<Void> original) {
        if (WeatherEvents.allowed(((ServerLevel) (Object) this).getServer(), WeatherChangeEvent.Kind.RAIN,
                data.isRaining(), raining, WeatherChangeEvent.Cause.SLEEP)) {
            original.call(data, raining);
        }
    }

    @WrapOperation(method = "resetWeatherCycle()V", at = @At(value = "INVOKE", target = SET_THUNDERING))
    private void weaver$sleepThunder(WeatherData data, boolean thundering, Operation<Void> original) {
        if (WeatherEvents.allowed(((ServerLevel) (Object) this).getServer(), WeatherChangeEvent.Kind.THUNDER,
                data.isThundering(), thundering, WeatherChangeEvent.Cause.SLEEP)) {
            original.call(data, thundering);
        }
    }

    @WrapOperation(method = "tickPrecipitation(Lnet/minecraft/core/BlockPos;)V",
            at = @At(value = "INVOKE",
                    target = "Lnet/minecraft/server/level/ServerLevel;setBlockAndUpdate(Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;)Z"))
    private boolean weaver$precipitation(ServerLevel level, BlockPos pos, BlockState state,
                                         Operation<Boolean> original) {
        if (GameEvents.hasListeners(PrecipitationFormEvent.class)) {
            PrecipitationFormEvent.Kind kind = state.is(Blocks.ICE)
                    ? PrecipitationFormEvent.Kind.ICE : PrecipitationFormEvent.Kind.SNOW;
            if (GameEvents.canceled(GameEvents.post(new PrecipitationFormEvent(level, pos.immutable(), state, kind),
                    level))) {
                return false;
            }
        }
        return original.call(level, pos, state);
    }
}
