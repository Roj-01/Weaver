package net.weaver.api.game.event.mixin;

import java.util.function.Consumer;
import java.util.function.Supplier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.weaver.api.game.event.living.AgeLockEvent;
import net.weaver.api.game.event.living.BabyGrowUpEvent;
import net.weaver.api.game.event.support.GameEvents;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Babies growing up ({@link BabyGrowUpEvent}) and golden dandelions locking their age ({@link AgeLockEvent}). */
@Mixin(AgeableMob.class)
public abstract class AgeableMobEventsMixin {
    @Inject(method = "setAge(I)V", at = @At("HEAD"), cancellable = true)
    private void weaver$growUp(int age, CallbackInfo callback) {
        AgeableMob mob = (AgeableMob) (Object) this;
        if (age < 0 || !(mob.level() instanceof ServerLevel level) || !GameEvents.hasListeners(BabyGrowUpEvent.class)) {
            return;
        }
        int before = mob.getAge();
        if (before >= 0) {
            return;
        }
        if (GameEvents.canceled(GameEvents.post(new BabyGrowUpEvent(mob, level, before, age), level))) {
            callback.cancel();
        }
    }

    @Inject(method = "setAgeLocked(Lnet/minecraft/world/entity/Mob;Ljava/util/function/Supplier;Lnet/minecraft/world/entity/player/Player;Lnet/minecraft/world/item/ItemStack;Ljava/util/function/Consumer;)V",
            at = @At("HEAD"), cancellable = true)
    private static void weaver$ageLock(Mob mob, Supplier<Boolean> locked, Player player, ItemStack stack,
            Consumer<Mob> toggle, CallbackInfo callback) {
        if (mob.level().isClientSide() || !GameEvents.hasListeners(AgeLockEvent.class)) {
            return;
        }
        boolean lock = !Boolean.TRUE.equals(locked.get());
        if (GameEvents.canceled(GameEvents.post(new AgeLockEvent(mob, player, stack.copy(), lock), mob.level()))) {
            callback.cancel();
        }
    }
}
