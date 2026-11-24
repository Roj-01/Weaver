package net.weaver.api.game.event.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.SavedData;
import net.weaver.api.game.event.support.WorldBorderOwner;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** Tags a level's world border with the level, for {@code WorldBorderChangeEvent}. */
@Mixin(ServerLevel.class)
public abstract class ServerLevelBorderEventsMixin {
    @ModifyExpressionValue(method = "getWorldBorder()Lnet/minecraft/world/level/border/WorldBorder;",
            at = @At(value = "INVOKE",
                    target = "Lnet/minecraft/world/level/storage/SavedDataStorage;computeIfAbsent(Lnet/minecraft/world/level/saveddata/SavedDataType;)Lnet/minecraft/world/level/saveddata/SavedData;"))
    private SavedData weaver$tagBorder(SavedData border) {
        if (border instanceof WorldBorderOwner owner && owner.weaver$level() == null) {
            owner.weaver$setLevel((ServerLevel) (Object) this);
        }
        return border;
    }
}
