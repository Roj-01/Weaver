package net.weaver.api.game.event.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Leashable;
import net.weaver.api.game.event.living.EntityLeashEvent;
import net.weaver.api.game.event.support.LeashEvents;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Leashes tied, untied and snapping: {@link EntityLeashEvent}. */
@Mixin(Leashable.class)
public interface LeashEventsMixin {
    @Inject(method = "setLeashedTo(Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/entity/Entity;Z)V",
            at = @At("HEAD"), cancellable = true)
    private static void weaver$attach(Entity entity, Entity holder, boolean broadcast, CallbackInfo callback) {
        if (LeashEvents.attach(entity, holder)) {
            callback.cancel();
        }
    }

    @Inject(method = "dropLeash(Lnet/minecraft/world/entity/Entity;ZZ)V", at = @At("HEAD"), cancellable = true)
    private static void weaver$drop(Entity entity, boolean broadcast, boolean dropItem, CallbackInfo callback) {
        if (LeashEvents.detach(entity, dropItem)) {
            callback.cancel();
        }
    }

    @WrapOperation(method = "restoreLeashFromSave(Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/entity/Leashable$LeashData;)V",
            at = @At(value = "INVOKE",
                    target = "Lnet/minecraft/world/entity/Leashable;setLeashedTo(Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/entity/Entity;Z)V"))
    private static void weaver$restore(Entity entity, Entity holder, boolean broadcast, Operation<Void> original) {
        LeashEvents.restore(original, entity, holder, broadcast);
    }

    @WrapOperation(method = "tickLeash(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/entity/Entity;)V",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Leashable;leashTooFarBehaviour()V"))
    private static void weaver$snap(Leashable leashable, Operation<Void> original) {
        LeashEvents.snap(original, leashable);
    }
}
