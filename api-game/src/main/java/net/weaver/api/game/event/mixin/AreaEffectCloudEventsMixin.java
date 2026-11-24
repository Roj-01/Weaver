package net.weaver.api.game.event.mixin;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.AreaEffectCloud;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.weaver.api.game.event.support.GameEvents;
import net.weaver.api.game.event.world.AreaEffectCloudApplyEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Area effect clouds: {@link AreaEffectCloudApplyEvent} when an entity is recorded as a victim; a canceled
 * entity stays recorded (so it waits like an affected one) but gets none of the effects.
 */
@Mixin(AreaEffectCloud.class)
public abstract class AreaEffectCloudEventsMixin {
    @Unique
    private boolean weaver$skipVictim;

    @Inject(method = "serverTick(Lnet/minecraft/server/level/ServerLevel;)V",
            at = @At(value = "INVOKE", target = "Ljava/util/Map;put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;"))
    private void weaver$victim(ServerLevel level, CallbackInfo callback, @Local LivingEntity entity) {
        weaver$skipVictim = GameEvents.hasListeners(AreaEffectCloudApplyEvent.class)
                && GameEvents.canceled(GameEvents.post(new AreaEffectCloudApplyEvent((AreaEffectCloud) (Object) this,
                entity), level));
    }

    @WrapOperation(method = "serverTick(Lnet/minecraft/server/level/ServerLevel;)V",
            at = @At(value = "INVOKE",
                    target = "Lnet/minecraft/world/entity/LivingEntity;addEffect(Lnet/minecraft/world/effect/MobEffectInstance;Lnet/minecraft/world/entity/Entity;)Z"))
    private boolean weaver$addEffect(LivingEntity entity, MobEffectInstance effect, Entity source,
                                     Operation<Boolean> original) {
        return !weaver$skipVictim && original.call(entity, effect, source);
    }

    @WrapWithCondition(method = "serverTick(Lnet/minecraft/server/level/ServerLevel;)V",
            at = @At(value = "INVOKE",
                    target = "Lnet/minecraft/world/effect/MobEffect;applyInstantaneousEffect(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/entity/LivingEntity;ID)V"))
    private boolean weaver$instant(MobEffect effect, ServerLevel level, Entity source, Entity indirect, LivingEntity target,
                                   int amplifier, double scale) {
        return !weaver$skipVictim;
    }
}
