package net.weaver.api.game.event.living;

import net.minecraft.world.entity.npc.villager.Villager;
import net.weaver.api.event.Event;

/**
 * Fired when a villager is about to restock all its trades ({@code Villager#restock},
 * at its job site). Cancelable: used-up trades stay used up until the next restock.
 *
 * <p>Not a NeoForge event.</p>
 */
public final class VillagerRestockEvent extends Event {
    private final Villager villager;

    public VillagerRestockEvent(Villager villager) {
        super(true);
        this.villager = villager;
    }

    public Villager villager() {
        return villager;
    }
}
