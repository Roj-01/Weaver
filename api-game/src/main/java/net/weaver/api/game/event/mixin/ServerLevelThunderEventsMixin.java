package net.weaver.api.game.event.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LightningBolt;
import net.weaver.api.game.event.support.GameEvents;
import net.weaver.api.game.event.world.LightningStrikeEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** Natural lightning: {@link LightningStrikeEvent} before a storm's bolt is added. */
@Mixin(ServerLevel.class)
public abstract class ServerLevelThunderEventsMixin {
    @WrapOperation(method = "tickThunder(Lnet/minecraft/world/level/chunk/LevelChunk;)V",
            at = @At(value = "INVOKE",
                    target = "Lnet/minecraft/server/level/ServerLevel;addFreshEntity(Lnet/minecraft/world/entity/Entity;)Z"))
    private boolean weaver$strike(ServerLevel level, Entity entity, Operation<Boolean> original) {
        if (entity instanceof LightningBolt bolt && GameEvents.hasListeners(LightningStrikeEvent.class)
                && GameEvents.canceled(GameEvents.post(new LightningStrikeEvent(level, bolt), level))) {
            return false;
        }
        return original.call(level, entity);
    }
}
