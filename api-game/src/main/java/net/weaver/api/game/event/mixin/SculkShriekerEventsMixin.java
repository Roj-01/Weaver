package net.weaver.api.game.event.mixin;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.entity.SculkShriekerBlockEntity;
import net.weaver.api.game.event.block.SculkShriekEvent;
import net.weaver.api.game.event.block.WardenSummonEvent;
import net.weaver.api.game.event.support.GameEvents;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Sculk shriekers: {@link SculkShriekEvent} before a shriek, {@link WardenSummonEvent} before a warden summon. */
@Mixin(SculkShriekerBlockEntity.class)
public abstract class SculkShriekerEventsMixin {
    @Shadow
    private int warningLevel;

    @Inject(method = "shriek(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/entity/Entity;)V",
            at = @At("HEAD"), cancellable = true)
    private void weaver$shriek(ServerLevel level, Entity source, CallbackInfo callback) {
        if (GameEvents.hasListeners(SculkShriekEvent.class)
                && GameEvents.canceled(GameEvents.post(new SculkShriekEvent(level,
                ((SculkShriekerBlockEntity) (Object) this).getBlockPos(), source, warningLevel), level))) {
            callback.cancel();
        }
    }

    @Inject(method = "trySummonWarden(Lnet/minecraft/server/level/ServerLevel;)Z", at = @At("HEAD"), cancellable = true)
    private void weaver$summon(ServerLevel level, CallbackInfoReturnable<Boolean> callback) {
        if (warningLevel >= 4 && GameEvents.hasListeners(WardenSummonEvent.class)
                && GameEvents.canceled(GameEvents.post(new WardenSummonEvent(level,
                ((SculkShriekerBlockEntity) (Object) this).getBlockPos(), warningLevel), level))) {
            callback.setReturnValue(false);
        }
    }
}
