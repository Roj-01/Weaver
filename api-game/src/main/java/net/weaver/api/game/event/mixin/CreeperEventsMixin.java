package net.weaver.api.game.event.mixin;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.monster.Creeper;
import net.weaver.api.game.event.living.CreeperChargeEvent;
import net.weaver.api.game.event.support.GameEvents;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** Charged creepers: {@link CreeperChargeEvent} before lightning sets the powered flag. */
@Mixin(Creeper.class)
public abstract class CreeperEventsMixin {
    @WrapWithCondition(method = "thunderHit(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/entity/LightningBolt;)V",
            at = @At(value = "INVOKE",
                    target = "Lnet/minecraft/network/syncher/SynchedEntityData;set(Lnet/minecraft/network/syncher/EntityDataAccessor;Ljava/lang/Object;)V"))
    private boolean weaver$charge(SynchedEntityData data, EntityDataAccessor<?> accessor, Object value,
                                  @Local(argsOnly = true) ServerLevel level,
                                  @Local(argsOnly = true) LightningBolt bolt) {
        return !GameEvents.hasListeners(CreeperChargeEvent.class)
                || !GameEvents.canceled(GameEvents.post(new CreeperChargeEvent((Creeper) (Object) this, bolt), level));
    }
}
