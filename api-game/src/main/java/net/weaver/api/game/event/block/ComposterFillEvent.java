package net.weaver.api.game.event.block;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.weaver.api.event.Event;

/**
 * Fired when a compostable item goes into a composter and vanilla has rolled
 * how many layers it adds ({@code ComposterBlock#addLayer}): from a player, a
 * hopper, a farmer villager or a dispenser. The layer count is changeable
 * ({@code 0} adds nothing). Cancelable, same as {@code 0} layers. The item is
 * used up either way, as vanilla does when a roll adds nothing.
 *
 * <p>Not a NeoForge event.</p>
 */
public final class ComposterFillEvent extends Event {
    private final ServerLevel level;
    private final BlockPos pos;
    private final Entity entity;
    private final int originalLayers;
    private int layers;

    public ComposterFillEvent(ServerLevel level, BlockPos pos, Entity entity, int layers) {
        super(true);
        this.level = level;
        this.pos = pos;
        this.entity = entity;
        this.originalLayers = layers;
        this.layers = layers;
    }

    public ServerLevel level() {
        return level;
    }

    public BlockPos pos() {
        return pos;
    }

    /** Who filled it, or {@code null} (hoppers, dispensers). */
    public Entity entity() {
        return entity;
    }

    public int originalLayers() {
        return originalLayers;
    }

    /** Layers to add; the composter level stays within 0..7. */
    public int layers() {
        return layers;
    }

    /** Changes the layers; negative values become 0. */
    public void setLayers(int layers) {
        this.layers = Math.max(0, layers);
    }
}
