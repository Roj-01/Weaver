package net.weaver.api.game.event.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.npc.wanderingtrader.WanderingTraderSpawner;
import net.weaver.api.game.event.support.GameEvents;
import net.weaver.api.game.event.world.WanderingTraderSpawnEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** The wandering trader arriving: {@link WanderingTraderSpawnEvent}; a canceled one spawns nothing this time. */
@Mixin(WanderingTraderSpawner.class)
public abstract class WanderingTraderSpawnEventsMixin {
    @WrapOperation(method = "spawn(Lnet/minecraft/server/level/ServerLevel;)Z",
            at = @At(value = "INVOKE",
                    target = "Lnet/minecraft/world/entity/EntityType;spawn(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/entity/EntitySpawnReason;)Lnet/minecraft/world/entity/Entity;"))
    private Entity weaver$spawn(EntityType<?> type, ServerLevel level, BlockPos pos, EntitySpawnReason reason,
                                Operation<Entity> original, @Local Player player) {
        if (GameEvents.hasListeners(WanderingTraderSpawnEvent.class)
                && GameEvents.canceled(GameEvents.post(new WanderingTraderSpawnEvent(level, pos.immutable(), player), level))) {
            return null;
        }
        return original.call(type, level, pos, reason);
    }
}
