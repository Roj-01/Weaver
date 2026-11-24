package net.weaver.api.game.event.mixin;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.raid.Raid;
import net.minecraft.world.entity.raid.Raids;
import net.weaver.api.game.event.support.GameEvents;
import net.weaver.api.game.event.world.RaidTriggerEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Raid Omen triggering: {@link RaidTriggerEvent} once vanilla found a village to raid. */
@Mixin(Raids.class)
public abstract class RaidsEventsMixin {
    @Inject(method = "createOrExtendRaid(Lnet/minecraft/server/level/ServerPlayer;Lnet/minecraft/core/BlockPos;)Lnet/minecraft/world/entity/raid/Raid;",
            at = @At(value = "INVOKE",
                    target = "Lnet/minecraft/world/entity/raid/Raids;getOrCreateRaid(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/core/BlockPos;)Lnet/minecraft/world/entity/raid/Raid;"),
            cancellable = true)
    private void weaver$trigger(ServerPlayer player, BlockPos pos, CallbackInfoReturnable<Raid> callback) {
        if (GameEvents.hasListeners(RaidTriggerEvent.class)
                && GameEvents.canceled(GameEvents.post(new RaidTriggerEvent(player.level(), player, pos.immutable()),
                player.level()))) {
            callback.setReturnValue(null);
        }
    }
}
