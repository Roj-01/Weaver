package net.weaver.api.game.event.living;

import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.weaver.api.event.Event;

/**
 * Fired when a player uses a golden dandelion on a baby to stop it growing up, or to let it
 * grow again ({@code AgeableMob#setAgeLocked}, also used by tadpoles and axolotls). Cancelable:
 * nothing changes and the dandelion is kept.
 *
 * <p>Not a NeoForge event.</p>
 */
public final class AgeLockEvent extends Event {
    private final Mob mob;
    private final Player player;
    private final ItemStack item;
    private final boolean lock;

    public AgeLockEvent(Mob mob, Player player, ItemStack item, boolean lock) {
        super(true);
        this.mob = mob;
        this.player = player;
        this.item = item;
        this.lock = lock;
    }

    public Mob mob() {
        return mob;
    }

    public Player player() {
        return player;
    }

    public ItemStack item() {
        return item;
    }

    /** True when the baby is being locked, false when it is being unlocked. */
    public boolean lock() {
        return lock;
    }
}
