package net.weaver.api.game.event.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import java.util.Optional;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.animal.chicken.Chicken;
import net.minecraft.world.entity.animal.cow.Cow;
import net.minecraft.world.entity.animal.feline.Cat;
import net.minecraft.world.entity.animal.frog.Frog;
import net.minecraft.world.entity.animal.nautilus.ZombieNautilus;
import net.minecraft.world.entity.animal.pig.Pig;
import net.minecraft.world.entity.animal.wolf.Wolf;
import net.minecraft.world.entity.variant.SpawnContext;
import net.minecraft.world.level.ServerLevelAccessor;
import net.weaver.api.game.event.living.MobVariantEvent;
import net.weaver.api.game.event.support.GameEvents;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** Spawning mobs picking their variant from the spawn conditions: {@link MobVariantEvent}. */
@Mixin({Chicken.class, Cow.class, Pig.class, Wolf.class, Cat.class, Frog.class, ZombieNautilus.class})
public abstract class MobVariantEventsMixin {
    @SuppressWarnings({"unchecked", "rawtypes"})
    @WrapOperation(method = "finalizeSpawn(Lnet/minecraft/world/level/ServerLevelAccessor;Lnet/minecraft/world/DifficultyInstance;Lnet/minecraft/world/entity/EntitySpawnReason;Lnet/minecraft/world/entity/SpawnGroupData;)Lnet/minecraft/world/entity/SpawnGroupData;",
            at = @At(value = "INVOKE",
                    target = "Lnet/minecraft/world/entity/variant/VariantUtils;selectVariantToSpawn(Lnet/minecraft/world/entity/variant/SpawnContext;Lnet/minecraft/resources/ResourceKey;)Ljava/util/Optional;"))
    private Optional weaver$variant(SpawnContext context, ResourceKey registry, Operation<Optional> original,
            ServerLevelAccessor level, DifficultyInstance difficulty, EntitySpawnReason reason, SpawnGroupData data) {
        Optional picked = original.call(context, registry);
        if (!GameEvents.hasListeners(MobVariantEvent.class)) {
            return picked;
        }
        Holder.Reference<?> chosen = (Holder.Reference<?>) picked.orElse(null);
        MobVariantEvent event = GameEvents.post(new MobVariantEvent((Mob) (Object) this, level, context.pos(),
                (ResourceKey<?>) registry, chosen), level.getLevel());
        if (GameEvents.canceled(event)) {
            return Optional.empty();
        }
        return Optional.ofNullable(event.variant());
    }
}
