package net.weaver.api.game.event.world;

import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import net.weaver.api.event.Event;

/**
 * Fired when a structure is about to start in a chunk during world generation
 * ({@code ChunkGenerator#tryGenerateStructure}): villages, mineshafts, temples, ruined portals
 * and every data-driven structure. It is posted on world generation threads, so listeners must
 * be thread safe and must not touch the level. Cancelable: the structure does not start there.
 *
 * <p>Not a NeoForge event.</p>
 */
public final class StructureGenerateEvent extends Event {
    private final ResourceKey<Level> dimension;
    private final ChunkPos chunkPos;
    private final Holder<Structure> structure;
    private final StructureStart start;

    public StructureGenerateEvent(ResourceKey<Level> dimension, ChunkPos chunkPos, Holder<Structure> structure,
            StructureStart start) {
        super(true);
        this.dimension = dimension;
        this.chunkPos = chunkPos;
        this.structure = structure;
        this.start = start;
    }

    public ResourceKey<Level> dimension() {
        return dimension;
    }

    public ChunkPos chunkPos() {
        return chunkPos;
    }

    public Holder<Structure> structure() {
        return structure;
    }

    /** Its pieces and bounds. */
    public StructureStart start() {
        return start;
    }
}
