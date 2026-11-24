package net.weaver.api.game.event.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.server.Main;
import org.slf4j.Logger;
import org.slf4j.Marker;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * A dedicated server that fails to start ("Failed to start the minecraft server") writes no crash
 * report, only a log line. Weaver looks for the mod behind the failure there too, so safe mode can
 * leave it out of the next start.
 */
@Mixin(Main.class)
public abstract class ServerStartFailureMixin {
    @WrapOperation(method = "main([Ljava/lang/String;)V", require = 0, at = @At(value = "INVOKE",
            target = "Lorg/slf4j/Logger;error(Ljava/lang/String;Ljava/lang/Throwable;)V"))
    private static void weaver$blameStartFailure(Logger logger, String message, Throwable failure,
                                                 Operation<Void> original) {
        original.call(logger, message, failure);
        net.weaver.api.ModBlame.crashed(failure, "server-start");
    }

    @WrapOperation(method = "main([Ljava/lang/String;)V", require = 0, at = @At(value = "INVOKE",
            target = "Lorg/slf4j/Logger;error(Lorg/slf4j/Marker;Ljava/lang/String;Ljava/lang/Throwable;)V"))
    private static void weaver$blameStartFailureMarked(Logger logger, Marker marker, String message,
                                                       Throwable failure, Operation<Void> original) {
        original.call(logger, marker, message, failure);
        net.weaver.api.ModBlame.crashed(failure, "server-start");
    }
}
