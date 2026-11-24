package net.weaver.api.game.event.living;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.animal.panda.Panda;
import net.weaver.api.event.Event;

/**
 * Fired on the server when a panda sneezes ({@code Panda#afterSneeze}): the sound, nearby
 * pandas jumping, and sometimes a slime ball. Cancelable: none of that (the sneeze animation
 * still plays).
 *
 * <p>Not a NeoForge event.</p>
 */
public final class PandaSneezeEvent extends Event {
    private final Panda panda;
    private final ServerLevel level;

    public PandaSneezeEvent(Panda panda, ServerLevel level) {
        super(true);
        this.panda = panda;
        this.level = level;
    }

    public Panda panda() {
        return panda;
    }

    public ServerLevel level() {
        return level;
    }
}
