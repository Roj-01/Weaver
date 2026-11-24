package net.weaver.api.game.event.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.trialspawner.TrialSpawner;
import net.minecraft.world.level.storage.loot.LootTable;
import net.weaver.api.game.event.block.TrialSpawnerOminousEvent;
import net.weaver.api.game.event.block.TrialSpawnerRewardEvent;
import net.weaver.api.game.event.block.TrialSpawnerSpawnEvent;
import net.weaver.api.game.event.support.GameEvents;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Trial spawners: {@link TrialSpawnerSpawnEvent}, {@link TrialSpawnerRewardEvent}, {@link TrialSpawnerOminousEvent}. */
@Mixin(TrialSpawner.class)
public abstract class TrialSpawnerEventsMixin {
    @WrapOperation(method = "spawnMob(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/core/BlockPos;)Ljava/util/Optional;",
            at = @At(value = "INVOKE",
                    target = "Lnet/minecraft/server/level/ServerLevel;tryAddFreshEntityWithPassengers(Lnet/minecraft/world/entity/Entity;)Z"))
    private boolean weaver$spawn(ServerLevel level, Entity entity, Operation<Boolean> original,
                                 @Local(argsOnly = true) BlockPos pos) {
        if (GameEvents.hasListeners(TrialSpawnerSpawnEvent.class)
                && GameEvents.canceled(GameEvents.post(new TrialSpawnerSpawnEvent(level, pos.immutable(), entity,
                ((TrialSpawner) (Object) this).isOminous()), level))) {
            return false;
        }
        return original.call(level, entity);
    }

    @ModifyExpressionValue(method = "ejectReward(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/core/BlockPos;Lnet/minecraft/resources/ResourceKey;)V",
            at = @At(value = "INVOKE",
                    target = "Lnet/minecraft/world/level/storage/loot/LootTable;getRandomItems(Lnet/minecraft/world/level/storage/loot/LootParams;)Lit/unimi/dsi/fastutil/objects/ObjectArrayList;"))
    private ObjectArrayList<ItemStack> weaver$reward(ObjectArrayList<ItemStack> items,
                                                     @Local(argsOnly = true) ServerLevel level,
                                                     @Local(argsOnly = true) BlockPos pos,
                                                     @Local(argsOnly = true) ResourceKey<LootTable> lootTable) {
        if (!GameEvents.hasListeners(TrialSpawnerRewardEvent.class)) {
            return items;
        }
        TrialSpawnerRewardEvent event = GameEvents.post(new TrialSpawnerRewardEvent(level, pos.immutable(), lootTable,
                items), level);
        if (GameEvents.canceled(event)) {
            return new ObjectArrayList<>();
        }
        items.removeIf(stack -> stack == null || stack.isEmpty());
        return items;
    }

    @Inject(method = "applyOminous(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/core/BlockPos;)V",
            at = @At("HEAD"), cancellable = true)
    private void weaver$ominous(ServerLevel level, BlockPos pos, CallbackInfo callback) {
        if (GameEvents.hasListeners(TrialSpawnerOminousEvent.class)
                && GameEvents.canceled(GameEvents.post(new TrialSpawnerOminousEvent(level, pos.immutable()), level))) {
            callback.cancel();
        }
    }
}
