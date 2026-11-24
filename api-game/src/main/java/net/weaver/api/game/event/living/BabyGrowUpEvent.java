package net.weaver.api.game.event.living;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.AgeableMob;
import net.weaver.api.event.Event;

/**
 * Fired when a baby animal or villager is about to grow up ({@code AgeableMob#setAge}, crossing
 * from a baby age to an adult one). Cancelable: it stays a baby (and the event fires again as
 * it keeps aging).
 *
 * <p>Not a NeoForge event.</p>
 */
public final class BabyGrowUpEvent extends Event {
    private final AgeableMob mob;
    private final ServerLevel level;
    private final int oldAge;
    private final int newAge;

    public BabyGrowUpEvent(AgeableMob mob, ServerLevel level, int oldAge, int newAge) {
        super(true);
        this.mob = mob;
        this.level = level;
        this.oldAge = oldAge;
        this.newAge = newAge;
    }

    public AgeableMob mob() {
        return mob;
    }

    public ServerLevel level() {
        return level;
    }

    /** The baby age (negative). */
    public int oldAge() {
        return oldAge;
    }

    /** The adult age. */
    public int newAge() {
        return newAge;
    }
}
