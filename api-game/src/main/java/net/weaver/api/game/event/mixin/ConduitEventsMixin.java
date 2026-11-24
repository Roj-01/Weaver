package net.weaver.api.game.event.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.ConduitBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.weaver.api.game.event.block.ConduitActivateEvent;
import net.weaver.api.game.event.block.ConduitAttackEvent;
import net.weaver.api.game.event.block.ConduitEffectEvent;
import net.weaver.api.game.event.support.GameEvents;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Conduits turning on or off ({@link ConduitActivateEvent}), giving Conduit Power ({@link ConduitEffectEvent}) and
 * hurting mobs ({@link ConduitAttackEvent}).
 */
@Mixin(ConduitBlockEntity.class)
public abstract class ConduitEventsMixin {
    @WrapOperation(method = "serverTick(Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/level/block/entity/ConduitBlockEntity;)V",
            at = @At(value = "INVOKE",
                    target = "Lnet/minecraft/world/level/block/entity/ConduitBlockEntity;updateShape(Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;Ljava/util/List;)Z"))
    private static boolean weaver$activate(Level level, BlockPos pos, List<BlockPos> frame, Operation<Boolean> original,
            Level tickLevel, BlockPos tickPos, BlockState state, ConduitBlockEntity conduit) {
        boolean active = original.call(level, pos, frame);
        if (active == conduit.isActive() || !GameEvents.hasListeners(ConduitActivateEvent.class)) {
            return active;
        }
        ConduitActivateEvent event = GameEvents.post(new ConduitActivateEvent(level, pos, active, frame.size()), level);
        return GameEvents.canceled(event) ? conduit.isActive() : active;
    }

    @WrapOperation(method = "applyEffects(Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;Ljava/util/List;)V",
            at = @At(value = "INVOKE",
                    target = "Lnet/minecraft/world/entity/player/Player;addEffect(Lnet/minecraft/world/effect/MobEffectInstance;)Z"))
    private static boolean weaver$effect(Player player, MobEffectInstance effect, Operation<Boolean> original, Level level,
            BlockPos pos, List<BlockPos> frame) {
        if (level.isClientSide() || !GameEvents.hasListeners(ConduitEffectEvent.class)) {
            return original.call(player, effect);
        }
        ConduitEffectEvent event = GameEvents.post(new ConduitEffectEvent(level, pos, player, effect), level);
        if (GameEvents.canceled(event)) {
            return false;
        }
        return original.call(player, event.effect() == null ? effect : event.effect());
    }

    @WrapOperation(method = "updateAndAttackTarget(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/level/block/entity/ConduitBlockEntity;Z)V",
            at = @At(value = "INVOKE",
                    target = "Lnet/minecraft/world/entity/LivingEntity;hurtServer(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/damagesource/DamageSource;F)Z"))
    private static boolean weaver$attack(LivingEntity target, ServerLevel level, DamageSource source, float damage,
            Operation<Boolean> original, ServerLevel tickLevel, BlockPos pos, BlockState state, ConduitBlockEntity conduit,
            boolean hunting) {
        if (!GameEvents.hasListeners(ConduitAttackEvent.class)) {
            return original.call(target, level, source, damage);
        }
        ConduitAttackEvent event = GameEvents.post(new ConduitAttackEvent(level, pos, target, damage), level);
        if (GameEvents.canceled(event)) {
            return false;
        }
        return original.call(target, level, source, event.damage());
    }
}
