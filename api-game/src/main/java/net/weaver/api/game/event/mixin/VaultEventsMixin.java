package net.weaver.api.game.event.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemInstance;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.vault.VaultConfig;
import net.weaver.api.game.event.block.VaultRewardEvent;
import net.weaver.api.game.event.support.GameEvents;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** Vault rewards: {@link VaultRewardEvent} with the resolved items. */
@Mixin(targets = "net.minecraft.world.level.block.entity.vault.VaultBlockEntity$Server")
public abstract class VaultEventsMixin {
    @WrapOperation(method = "tryInsertKey(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/level/block/entity/vault/VaultConfig;Lnet/minecraft/world/level/block/entity/vault/VaultServerData;Lnet/minecraft/world/level/block/entity/vault/VaultSharedData;Lnet/minecraft/world/entity/player/Player;Lnet/minecraft/world/item/ItemStack;)V",
            at = @At(value = "INVOKE",
                    target = "Lnet/minecraft/world/level/block/entity/vault/VaultBlockEntity$Server;resolveItemsToEject(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/level/block/entity/vault/VaultConfig;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/entity/player/Player;Lnet/minecraft/world/item/ItemInstance;)Ljava/util/List;"))
    private static List<ItemStack> weaver$rewards(ServerLevel level, VaultConfig config, BlockPos pos, Player player,
                                                  ItemInstance key, Operation<List<ItemStack>> original) {
        List<ItemStack> rewards = original.call(level, config, pos, player, key);
        if (rewards.isEmpty() || !GameEvents.hasListeners(VaultRewardEvent.class)) {
            return rewards;
        }
        VaultRewardEvent event = GameEvents.post(new VaultRewardEvent(level, pos.immutable(), player,
                new ArrayList<>(rewards)), level);
        if (GameEvents.canceled(event)) {
            return List.of();
        }
        List<ItemStack> out = new ArrayList<>();
        for (ItemStack stack : event.rewards()) {
            if (stack != null && !stack.isEmpty()) {
                out.add(stack);
            }
        }
        return out;
    }
}
