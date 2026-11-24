package net.weaver.api.game.event.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.BreakDoorGoal;
import net.minecraft.world.entity.ai.goal.DoorInteractGoal;
import net.minecraft.world.level.Level;
import net.weaver.api.game.event.living.EntityBreakDoorEvent;
import net.weaver.api.game.event.support.GameEvents;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** Mobs breaking doors: {@link EntityBreakDoorEvent} before the door is removed. */
@Mixin(BreakDoorGoal.class)
public abstract class BreakDoorEventsMixin extends DoorInteractGoal {
    protected BreakDoorEventsMixin(Mob mob) {
        super(mob);
    }

    @WrapOperation(method = "tick()V", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/level/Level;removeBlock(Lnet/minecraft/core/BlockPos;Z)Z"))
    private boolean weaver$breakDoor(Level level, BlockPos pos, boolean moved, Operation<Boolean> original) {
        if (GameEvents.hasListeners(EntityBreakDoorEvent.class)
                && GameEvents.canceled(GameEvents.post(new EntityBreakDoorEvent(this.mob, pos.immutable(),
                level.getBlockState(pos)), level))) {
            return false;
        }
        return original.call(level, pos, moved);
    }
}
