package net.weaver.api.game.event.support;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Leashable;
import net.weaver.api.game.event.living.EntityLeashEvent;

/** Shared by the leash mixin: {@link EntityLeashEvent}, minus restores on load, with snaps told apart. */
public final class LeashEvents {
    private static final ThreadLocal<int[]> RESTORING = ThreadLocal.withInitial(() -> new int[1]);
    private static final ThreadLocal<int[]> SNAPPING = ThreadLocal.withInitial(() -> new int[1]);

    private LeashEvents() {
    }

    /** Posts {@code ATTACH}; true when canceled. */
    public static boolean attach(Entity entity, Entity holder) {
        if (entity.level().isClientSide() || RESTORING.get()[0] > 0 || !GameEvents.hasListeners(EntityLeashEvent.class)) {
            return false;
        }
        return GameEvents.canceled(GameEvents.post(new EntityLeashEvent(entity, holder, EntityLeashEvent.Kind.ATTACH,
                false), entity.level()));
    }

    /** Posts {@code DETACH} or {@code BREAK} for a leashed entity; true when canceled. */
    public static boolean detach(Entity entity, boolean dropsLead) {
        if (entity.level().isClientSide() || !(entity instanceof Leashable leashable) || leashable.getLeashData() == null
                || !GameEvents.hasListeners(EntityLeashEvent.class)) {
            return false;
        }
        EntityLeashEvent.Kind kind = SNAPPING.get()[0] > 0 ? EntityLeashEvent.Kind.BREAK : EntityLeashEvent.Kind.DETACH;
        return GameEvents.canceled(GameEvents.post(new EntityLeashEvent(entity, leashable.getLeashHolder(), kind,
                dropsLead), entity.level()));
    }

    /** Runs a leash restore from the save without posting. */
    public static void restore(Operation<Void> original, Entity entity, Entity holder, boolean broadcast) {
        int[] depth = RESTORING.get();
        depth[0]++;
        try {
            original.call(entity, holder, broadcast);
        } finally {
            depth[0]--;
        }
    }

    /** Runs the too-far behavior, so a leash dropped inside it counts as a snap. */
    public static void snap(Operation<Void> original, Leashable leashable) {
        int[] depth = SNAPPING.get();
        depth[0]++;
        try {
            original.call(leashable);
        } finally {
            depth[0]--;
        }
    }
}
