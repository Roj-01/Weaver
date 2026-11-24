package net.weaver.api.game.event.player;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.weaver.api.event.Event;

/**
 * Fired for each recipe a player is about to unlock in the recipe book
 * ({@code ServerRecipeBook#addRecipes}: picking up an ingredient, advancements,
 * {@code /recipe}, crafting). Only recipes the player does not know yet and
 * that are not special. Cancelable: that recipe stays locked.
 *
 * <p>Not a NeoForge event.</p>
 */
public final class RecipeDiscoverEvent extends Event {
    private final ServerPlayer player;
    private final RecipeHolder<?> recipe;

    public RecipeDiscoverEvent(ServerPlayer player, RecipeHolder<?> recipe) {
        super(true);
        this.player = player;
        this.recipe = recipe;
    }

    public ServerPlayer player() {
        return player;
    }

    public RecipeHolder<?> recipe() {
        return recipe;
    }
}
