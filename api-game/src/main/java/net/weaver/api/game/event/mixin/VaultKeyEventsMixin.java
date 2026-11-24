package net.weaver.api.game.event.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.vault.VaultConfig;
import net.minecraft.world.level.block.entity.vault.VaultServerData;
import net.minecraft.world.level.block.entity.vault.VaultSharedData;
import net.minecraft.world.level.block.state.BlockState;
import net.weaver.api.game.event.block.VaultKeyUseEvent;
import net.weaver.api.game.event.support.GameEvents;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** A player using an item on a vault: {@link VaultKeyUseEvent} (cancel, or reward again). */
@Mixin(targets = "net.minecraft.world.level.block.entity.vault.VaultBlockEntity$Server")
public abstract class VaultKeyEventsMixin {
    /** Set at the start of each key use: whether a rewarded player is rewarded again this time. */
    @Unique
    private static final ThreadLocal<Boolean> weaver$rewardAgain = ThreadLocal.withInitial(() -> Boolean.FALSE);

    @Shadow
    private static boolean isValidToInsert(VaultConfig config, ItemStack stack) {
        throw new AssertionError();
    }

    @Inject(method = "tryInsertKey(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/level/block/entity/vault/VaultConfig;Lnet/minecraft/world/level/block/entity/vault/VaultServerData;Lnet/minecraft/world/level/block/entity/vault/VaultSharedData;Lnet/minecraft/world/entity/player/Player;Lnet/minecraft/world/item/ItemStack;)V",
            at = @At("HEAD"), cancellable = true)
    private static void weaver$keyUse(ServerLevel level, BlockPos pos, BlockState state, VaultConfig config,
                                      VaultServerData serverData, VaultSharedData sharedData, Player player,
                                      ItemStack stack, CallbackInfo callback) {
        weaver$rewardAgain.set(Boolean.FALSE);
        if (!GameEvents.hasListeners(VaultKeyUseEvent.class)) {
            return;
        }
        boolean rewarded = ((VaultServerDataInvoker) serverData).weaver$hasRewardedPlayer(player);
        VaultKeyUseEvent event = GameEvents.post(new VaultKeyUseEvent(level, pos.immutable(), player, stack,
                isValidToInsert(config, stack), rewarded, false), level);
        if (GameEvents.canceled(event)) {
            callback.cancel();
            return;
        }
        weaver$rewardAgain.set(rewarded && event.rewardAgain());
    }

    @WrapOperation(method = "tryInsertKey(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/level/block/entity/vault/VaultConfig;Lnet/minecraft/world/level/block/entity/vault/VaultServerData;Lnet/minecraft/world/level/block/entity/vault/VaultSharedData;Lnet/minecraft/world/entity/player/Player;Lnet/minecraft/world/item/ItemStack;)V",
            at = @At(value = "INVOKE",
                    target = "Lnet/minecraft/world/level/block/entity/vault/VaultServerData;hasRewardedPlayer(Lnet/minecraft/world/entity/player/Player;)Z"))
    private static boolean weaver$rewardedBefore(VaultServerData serverData, Player player, Operation<Boolean> original) {
        if (weaver$rewardAgain.get()) {
            weaver$rewardAgain.set(Boolean.FALSE);
            return false;
        }
        return original.call(serverData, player);
    }
}
