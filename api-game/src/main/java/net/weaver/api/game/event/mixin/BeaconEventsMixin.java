package net.weaver.api.game.event.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.core.BlockPos;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BeaconBlockEntity;
import net.weaver.api.game.event.player.BeaconEffectEvent;
import net.weaver.api.game.event.support.GameEvents;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

/** Beacon powers: {@link BeaconEffectEvent} per player for the primary and the secondary effect. */
@Mixin(BeaconBlockEntity.class)
public abstract class BeaconEventsMixin {
    private static final String APPLY = "applyEffects(Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;ILnet/minecraft/core/Holder;Lnet/minecraft/core/Holder;)V";
    private static final String ADD_EFFECT = "Lnet/minecraft/world/entity/player/Player;addEffect(Lnet/minecraft/world/effect/MobEffectInstance;)Z";

    @WrapOperation(method = APPLY, at = @At(value = "INVOKE", target = ADD_EFFECT, ordinal = 0))
    private static boolean weaver$primary(Player player, MobEffectInstance effect, Operation<Boolean> original,
                                          @Local(argsOnly = true) Level level, @Local(argsOnly = true) BlockPos pos) {
        MobEffectInstance applied = weaver$effect(level, pos, player, effect, true);
        return applied != null && original.call(player, applied);
    }

    @WrapOperation(method = APPLY, at = @At(value = "INVOKE", target = ADD_EFFECT, ordinal = 1))
    private static boolean weaver$secondary(Player player, MobEffectInstance effect, Operation<Boolean> original,
                                            @Local(argsOnly = true) Level level, @Local(argsOnly = true) BlockPos pos) {
        MobEffectInstance applied = weaver$effect(level, pos, player, effect, false);
        return applied != null && original.call(player, applied);
    }

    @Unique
    private static MobEffectInstance weaver$effect(Level level, BlockPos pos, Player player, MobEffectInstance effect,
                                                   boolean primary) {
        if (!GameEvents.hasListeners(BeaconEffectEvent.class)) {
            return effect;
        }
        BeaconEffectEvent event = GameEvents.post(new BeaconEffectEvent(level, pos.immutable(), player, effect, primary),
                level);
        return GameEvents.canceled(event) ? null : event.effect();
    }
}
