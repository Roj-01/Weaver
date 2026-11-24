package net.weaver.api.game.event.living;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.ServerLevelAccessor;
import net.weaver.api.event.Event;

/**
 * Fired when a spawning cow, pig, chicken, wolf, cat, frog or zombie nautilus picks its variant
 * from where it spawns, by biome and the other spawn conditions
 * ({@code VariantUtils#selectVariantToSpawn} in {@code finalizeSpawn}). The variant is
 * changeable (a holder from the same registry). Cancelable: the mob keeps its default variant.
 *
 * <p>Not a NeoForge event.</p>
 */
public final class MobVariantEvent extends Event {
    private final Mob mob;
    private final ServerLevelAccessor level;
    private final BlockPos pos;
    private final ResourceKey<?> registry;
    private Holder.Reference<?> variant;

    public MobVariantEvent(Mob mob, ServerLevelAccessor level, BlockPos pos, ResourceKey<?> registry,
            Holder.Reference<?> variant) {
        super(true);
        this.mob = mob;
        this.level = level;
        this.pos = pos;
        this.registry = registry;
        this.variant = variant;
    }

    public Mob mob() {
        return mob;
    }

    public ServerLevelAccessor level() {
        return level;
    }

    public BlockPos pos() {
        return pos;
    }

    /** The variant registry (for example {@code Registries.COW_VARIANT}). */
    public ResourceKey<?> registry() {
        return registry;
    }

    /** The variant picked, or {@code null} for none (the default stays). */
    public Holder.Reference<?> variant() {
        return variant;
    }

    /** Changes it; {@code null} is allowed. */
    public void setVariant(Holder.Reference<?> variant) {
        this.variant = variant;
    }
}
