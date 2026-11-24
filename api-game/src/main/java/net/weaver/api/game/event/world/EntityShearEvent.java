package net.weaver.api.game.event.world;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.weaver.api.event.Event;

/**
 * Fired when a shearable mob is about to be sheared ({@code shear} of sheep,
 * mooshrooms, snow golems, bogged, copper golems and sulfur cubes), by a player
 * or by a dispenser ({@link #source()} is {@code PLAYERS} or {@code BLOCKS}).
 * Cancelable: the mob keeps its wool, mushrooms or pumpkin and drops nothing
 * (the tool still loses durability, as the caller handles that).
 *
 * <p>Not a NeoForge event.</p>
 */
public final class EntityShearEvent extends Event {
    private final Entity entity;
    private final ServerLevel level;
    private final SoundSource source;
    private final ItemStack tool;

    public EntityShearEvent(Entity entity, ServerLevel level, SoundSource source, ItemStack tool) {
        super(true);
        this.entity = entity;
        this.level = level;
        this.source = source;
        this.tool = tool;
    }

    public Entity entity() {
        return entity;
    }

    public ServerLevel level() {
        return level;
    }

    /** {@code PLAYERS} for a player, {@code BLOCKS} for a dispenser. */
    public SoundSource source() {
        return source;
    }

    /** The shears (do not change them here). */
    public ItemStack tool() {
        return tool;
    }
}
