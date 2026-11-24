package net.weaver.api.game.event.mixin;

import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.entity.boss.enderdragon.phases.DragonPhaseInstance;
import net.minecraft.world.entity.boss.enderdragon.phases.EnderDragonPhase;
import net.minecraft.world.entity.boss.enderdragon.phases.EnderDragonPhaseManager;
import net.weaver.api.game.event.living.DragonPhaseChangeEvent;
import net.weaver.api.game.event.support.GameEvents;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Ender dragon phase switches: {@link DragonPhaseChangeEvent} on the server; a changed phase re-runs the switch. */
@Mixin(EnderDragonPhaseManager.class)
public abstract class DragonPhaseEventsMixin {
    @Unique
    private static final ThreadLocal<Boolean> weaver$reinvoking = ThreadLocal.withInitial(() -> false);
    @Shadow
    @Final
    private EnderDragon dragon;
    @Shadow
    private DragonPhaseInstance currentPhase;

    @Inject(method = "setPhase(Lnet/minecraft/world/entity/boss/enderdragon/phases/EnderDragonPhase;)V", at = @At("HEAD"),
            cancellable = true)
    private void weaver$setPhase(EnderDragonPhase<?> phase, CallbackInfo callback) {
        if (weaver$reinvoking.get() || dragon.level().isClientSide()
                || !GameEvents.hasListeners(DragonPhaseChangeEvent.class)) {
            return;
        }
        EnderDragonPhase<?> old = currentPhase == null ? null : currentPhase.getPhase();
        if (old == phase) {
            return;
        }
        DragonPhaseChangeEvent event = GameEvents.post(new DragonPhaseChangeEvent(dragon, old, phase), dragon.level());
        if (GameEvents.canceled(event)) {
            callback.cancel();
        } else if (event.phase() != phase) {
            callback.cancel();
            weaver$reinvoking.set(true);
            try {
                ((EnderDragonPhaseManager) (Object) this).setPhase(event.phase());
            } finally {
                weaver$reinvoking.set(false);
            }
        }
    }
}
