package net.weaver.api.game.event.living;

import net.minecraft.core.Holder;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.entity.npc.villager.VillagerProfession;
import net.weaver.api.event.Event;

/**
 * Fired when a villager already in the world is about to change profession
 * ({@code Villager#setVillagerData} with another profession): taking a job site,
 * losing it, or a command. Not fired while a villager is loaded, spawned, bred
 * or cured (it is not in the world yet then). Cancelable: the villager keeps
 * its profession and its trades.
 *
 * <p>Not a NeoForge event.</p>
 */
public final class VillagerCareerChangeEvent extends Event {
    private final Villager villager;
    private final Holder<VillagerProfession> from;
    private final Holder<VillagerProfession> to;

    public VillagerCareerChangeEvent(Villager villager, Holder<VillagerProfession> from,
                                     Holder<VillagerProfession> to) {
        super(true);
        this.villager = villager;
        this.from = from;
        this.to = to;
    }

    public Villager villager() {
        return villager;
    }

    public Holder<VillagerProfession> from() {
        return from;
    }

    public Holder<VillagerProfession> to() {
        return to;
    }
}
