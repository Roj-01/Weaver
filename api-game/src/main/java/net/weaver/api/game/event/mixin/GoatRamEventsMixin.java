package net.weaver.api.game.event.mixin;

import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.behavior.RamTarget;
import net.minecraft.world.entity.animal.goat.Goat;
import net.weaver.api.game.event.living.GoatRamEvent;
import net.weaver.api.game.event.support.GameEvents;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Goat rams: {@link GoatRamEvent} before the hit; a canceled hit ends the ram without damage or knockback. */
@Mixin(RamTarget.class)
public abstract class GoatRamEventsMixin {
    @Shadow
    protected abstract void finishRam(ServerLevel level, Goat goat);

    @Inject(method = "tick(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/entity/animal/goat/Goat;J)V",
            at = @At(value = "INVOKE",
                    target = "Lnet/minecraft/world/entity/LivingEntity;hurtServer(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/damagesource/DamageSource;F)Z"),
            cancellable = true)
    private void weaver$ram(ServerLevel level, Goat goat, long time, CallbackInfo callback,
                            @Local(ordinal = 0) LivingEntity target) {
        if (GameEvents.hasListeners(GoatRamEvent.class)
                && GameEvents.canceled(GameEvents.post(new GoatRamEvent(goat, target), level))) {
            finishRam(level, goat);
            callback.cancel();
        }
    }
}
