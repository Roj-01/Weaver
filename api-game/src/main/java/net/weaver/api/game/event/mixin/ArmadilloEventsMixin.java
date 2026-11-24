package net.weaver.api.game.event.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import java.util.function.BiConsumer;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.animal.armadillo.Armadillo;
import net.minecraft.world.item.ItemInstance;
import net.minecraft.world.level.storage.loot.LootTable;
import net.weaver.api.game.event.living.ArmadilloRollEvent;
import net.weaver.api.game.event.living.ArmadilloScuteEvent;
import net.weaver.api.game.event.support.GameEvents;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Armadillos: {@link ArmadilloScuteEvent} before a scute drops, {@link ArmadilloRollEvent} before rolling up or out. */
@Mixin(Armadillo.class)
public abstract class ArmadilloEventsMixin {
    @WrapOperation(method = "customServerAiStep(Lnet/minecraft/server/level/ServerLevel;)V",
            at = @At(value = "INVOKE",
                    target = "Lnet/minecraft/world/entity/animal/armadillo/Armadillo;dropFromGiftLootTable(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/resources/ResourceKey;Ljava/util/function/BiConsumer;)Z"))
    private boolean weaver$shed(Armadillo self, ServerLevel level, ResourceKey<LootTable> table,
                                BiConsumer<?, ?> drop, Operation<Boolean> original) {
        if (GameEvents.hasListeners(ArmadilloScuteEvent.class)
                && GameEvents.canceled(GameEvents.post(new ArmadilloScuteEvent(self, null, ArmadilloScuteEvent.Cause.TIME),
                level))) {
            return false;
        }
        return original.call(self, level, table, drop);
    }

    @WrapOperation(method = "brushOffScute(Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/item/ItemStack;)Z",
            at = @At(value = "INVOKE",
                    target = "Lnet/minecraft/world/entity/animal/armadillo/Armadillo;dropFromEntityInteractLootTable(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/resources/ResourceKey;Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/item/ItemInstance;Ljava/util/function/BiConsumer;)Z"))
    private boolean weaver$brush(Armadillo self, ServerLevel level, ResourceKey<LootTable> table, Entity interactor,
                                 ItemInstance tool, BiConsumer<?, ?> drop, Operation<Boolean> original,
                                 @Local(argsOnly = true) Entity brusher) {
        if (GameEvents.hasListeners(ArmadilloScuteEvent.class)
                && GameEvents.canceled(GameEvents.post(new ArmadilloScuteEvent(self, brusher,
                ArmadilloScuteEvent.Cause.BRUSH), level))) {
            return false;
        }
        return original.call(self, level, table, interactor, tool, drop);
    }

    @Inject(method = "rollUp()V", at = @At("HEAD"), cancellable = true)
    private void weaver$rollUp(CallbackInfo callback) {
        weaver$roll(true, callback);
    }

    @Inject(method = "rollOut()V", at = @At("HEAD"), cancellable = true)
    private void weaver$rollOut(CallbackInfo callback) {
        weaver$roll(false, callback);
    }

    @org.spongepowered.asm.mixin.Unique
    private void weaver$roll(boolean up, CallbackInfo callback) {
        Armadillo self = (Armadillo) (Object) this;
        // rollUp acts only when not scared yet, rollOut only when scared: skip the calls that change nothing
        if (self.level().isClientSide() || self.isScared() == up || !GameEvents.hasListeners(ArmadilloRollEvent.class)) {
            return;
        }
        if (GameEvents.canceled(GameEvents.post(new ArmadilloRollEvent(self, up), self.level()))) {
            callback.cancel();
        }
    }
}
