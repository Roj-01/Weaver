package net.weaver.api.game.event.mixin;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Set;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.stats.ServerRecipeBook;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.weaver.api.game.event.player.RecipeDiscoverEvent;
import net.weaver.api.game.event.support.GameEvents;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Recipe unlocks: {@link RecipeDiscoverEvent} per new recipe; refused ones are left out. */
@Mixin(ServerRecipeBook.class)
public abstract class RecipeBookEventsMixin {
    @Unique
    private static final ThreadLocal<Boolean> weaver$reinvoking = ThreadLocal.withInitial(() -> false);

    @Shadow
    @Final
    protected Set<ResourceKey<Recipe<?>>> known;

    @Shadow
    public abstract int addRecipes(Collection<RecipeHolder<?>> recipes, ServerPlayer player);

    @Inject(method = "addRecipes(Ljava/util/Collection;Lnet/minecraft/server/level/ServerPlayer;)I",
            at = @At("HEAD"), cancellable = true)
    private void weaver$discover(Collection<RecipeHolder<?>> recipes, ServerPlayer player,
                                 CallbackInfoReturnable<Integer> callback) {
        if (weaver$reinvoking.get() || !GameEvents.hasListeners(RecipeDiscoverEvent.class)) {
            return;
        }
        List<RecipeHolder<?>> allowed = new ArrayList<>(recipes.size());
        boolean refused = false;
        for (RecipeHolder<?> recipe : recipes) {
            if (!known.contains(recipe.id()) && !recipe.value().isSpecial()
                    && GameEvents.canceled(GameEvents.post(new RecipeDiscoverEvent(player, recipe), player.level()))) {
                refused = true;
            } else {
                allowed.add(recipe);
            }
        }
        if (!refused) {
            return;
        }
        weaver$reinvoking.set(true);
        try {
            callback.setReturnValue(addRecipes(allowed, player));
        } finally {
            weaver$reinvoking.set(false);
        }
    }
}
