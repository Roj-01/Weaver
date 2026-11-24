package net.weaver.api.game.event.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.projectile.throwableitemprojectile.ThrownEgg;
import net.minecraft.world.phys.HitResult;
import net.weaver.api.game.event.support.GameEvents;
import net.weaver.api.game.event.world.EggHatchEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Eggs hatching: {@link EggHatchEvent}. When someone listens, the hook makes vanilla's two rolls
 * itself, in vanilla's order and with the egg's own random, posts the result, then answers
 * vanilla's two {@code nextInt} calls and its chick count from the event.
 */
@Mixin(ThrownEgg.class)
public abstract class ThrownEggEventsMixin {
    /** -1: vanilla decides; 0: no hatching; 1: hatching. */
    @Unique
    private int weaver$hatch = -1;
    @Unique
    private int weaver$chicks;

    @Inject(method = "onHit(Lnet/minecraft/world/phys/HitResult;)V", at = @At("HEAD"))
    private void weaver$decide(HitResult hit, CallbackInfo callback) {
        weaver$hatch = -1;
        ThrownEgg self = (ThrownEgg) (Object) this;
        if (self.level().isClientSide() || !GameEvents.hasListeners(EggHatchEvent.class)) {
            return;
        }
        RandomSource random = self.getRandom();
        boolean hatching = random.nextInt(8) == 0;
        int chicks = hatching ? (random.nextInt(32) == 0 ? 4 : 1) : 1;
        EggHatchEvent event = GameEvents.post(new EggHatchEvent(self, hatching, chicks), self.level());
        weaver$hatch = event.hatching() ? 1 : 0;
        weaver$chicks = event.chicks();
    }

    @WrapOperation(method = "onHit(Lnet/minecraft/world/phys/HitResult;)V",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/util/RandomSource;nextInt(I)I", ordinal = 0))
    private int weaver$hatchRoll(RandomSource random, int bound, Operation<Integer> original) {
        return weaver$hatch < 0 ? original.call(random, bound) : (weaver$hatch == 1 ? 0 : 1);
    }

    @WrapOperation(method = "onHit(Lnet/minecraft/world/phys/HitResult;)V",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/util/RandomSource;nextInt(I)I", ordinal = 1))
    private int weaver$countRoll(RandomSource random, int bound, Operation<Integer> original) {
        return weaver$hatch < 0 ? original.call(random, bound) : 1;
    }

    @ModifyVariable(method = "onHit(Lnet/minecraft/world/phys/HitResult;)V", at = @At("STORE"), ordinal = 0)
    private int weaver$chickCount(int count) {
        return weaver$hatch < 0 ? count : weaver$chicks;
    }
}
