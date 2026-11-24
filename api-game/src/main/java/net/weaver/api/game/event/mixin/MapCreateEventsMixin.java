package net.weaver.api.game.event.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.MapItem;
import net.minecraft.world.level.saveddata.maps.MapId;
import net.minecraft.world.level.saveddata.maps.MapItemSavedData;
import net.weaver.api.game.event.support.GameEvents;
import net.weaver.api.game.event.world.MapCreateEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

/** New map data (new, zoomed-out or locked maps): {@link MapCreateEvent}, before the data is stored. */
@Mixin(MapItem.class)
public abstract class MapCreateEventsMixin {
    @WrapOperation(method = "createNewSavedData(Lnet/minecraft/server/level/ServerLevel;IIIZZLnet/minecraft/resources/ResourceKey;)Lnet/minecraft/world/level/saveddata/maps/MapId;",
            at = @At(value = "INVOKE",
                    target = "Lnet/minecraft/server/level/ServerLevel;setMapData(Lnet/minecraft/world/level/saveddata/maps/MapId;Lnet/minecraft/world/level/saveddata/maps/MapItemSavedData;)V"))
    private static void weaver$create(ServerLevel level, MapId id, MapItemSavedData data, Operation<Void> original) {
        weaver$post(level, id, data, MapCreateEvent.Cause.NEW);
        original.call(level, id, data);
    }

    @WrapOperation(method = "scaleMap(Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/server/level/ServerLevel;)V",
            at = @At(value = "INVOKE",
                    target = "Lnet/minecraft/server/level/ServerLevel;setMapData(Lnet/minecraft/world/level/saveddata/maps/MapId;Lnet/minecraft/world/level/saveddata/maps/MapItemSavedData;)V"))
    private static void weaver$scale(ServerLevel level, MapId id, MapItemSavedData data, Operation<Void> original) {
        weaver$post(level, id, data, MapCreateEvent.Cause.SCALE);
        original.call(level, id, data);
    }

    @WrapOperation(method = "lockMap(Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/server/level/ServerLevel;)V",
            at = @At(value = "INVOKE",
                    target = "Lnet/minecraft/server/level/ServerLevel;setMapData(Lnet/minecraft/world/level/saveddata/maps/MapId;Lnet/minecraft/world/level/saveddata/maps/MapItemSavedData;)V"))
    private static void weaver$lock(ServerLevel level, MapId id, MapItemSavedData data, Operation<Void> original) {
        weaver$post(level, id, data, MapCreateEvent.Cause.LOCK);
        original.call(level, id, data);
    }

    @Unique
    private static void weaver$post(ServerLevel level, MapId id, MapItemSavedData data, MapCreateEvent.Cause cause) {
        if (GameEvents.hasListeners(MapCreateEvent.class)) {
            GameEvents.post(new MapCreateEvent(level, id, data, cause), level);
        }
    }
}
