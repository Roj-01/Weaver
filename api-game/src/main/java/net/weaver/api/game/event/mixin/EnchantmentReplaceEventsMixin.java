package net.weaver.api.game.event.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.enchantment.EnchantedItemInUse;
import net.minecraft.world.item.enchantment.effects.ReplaceBlock;
import net.minecraft.world.item.enchantment.effects.ReplaceDisk;
import net.minecraft.world.level.block.state.BlockState;
import net.weaver.api.game.event.block.EnchantmentReplaceBlockEvent;
import net.weaver.api.game.event.support.GameEvents;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** Enchantment effects replacing blocks (Frost Walker and data-driven ones): {@link EnchantmentReplaceBlockEvent}. */
@Mixin({ReplaceDisk.class, ReplaceBlock.class})
public abstract class EnchantmentReplaceEventsMixin {
    @WrapOperation(method = "apply(Lnet/minecraft/server/level/ServerLevel;ILnet/minecraft/world/item/enchantment/EnchantedItemInUse;Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/phys/Vec3;)V",
            at = @At(value = "INVOKE",
                    target = "Lnet/minecraft/server/level/ServerLevel;setBlockAndUpdate(Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;)Z"))
    private boolean weaver$replace(ServerLevel level, BlockPos pos, BlockState state, Operation<Boolean> original,
                                   @Local(argsOnly = true) EnchantedItemInUse item, @Local(argsOnly = true) Entity entity) {
        if (!GameEvents.hasListeners(EnchantmentReplaceBlockEvent.class)) {
            return original.call(level, pos, state);
        }
        EnchantmentReplaceBlockEvent event = GameEvents.post(new EnchantmentReplaceBlockEvent(level, pos.immutable(),
                level.getBlockState(pos), state, entity, item.itemStack()), level);
        return !GameEvents.canceled(event) && original.call(level, pos, event.newState());
    }
}
