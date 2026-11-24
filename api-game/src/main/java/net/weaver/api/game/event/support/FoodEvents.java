package net.weaver.api.game.event.support;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.ItemStack;
import net.weaver.api.game.event.player.PlayerFoodGainEvent;

/** Posts {@link PlayerFoodGainEvent} for the food hooks. Internal. */
public final class FoodEvents {
    /** Returned when nothing changed: the hook runs vanilla's own call. */
    public static final FoodProperties UNCHANGED = new FoodProperties(0, 0.0F, false);

    private FoodEvents() {
    }

    /**
     * Posts the event. Returns {@link #UNCHANGED} when no listener changed anything,
     * {@code null} when a listener canceled it, and otherwise the food to add.
     */
    public static FoodProperties gain(Player player, PlayerFoodGainEvent.Source source, ItemStack item,
                                      int nutrition, float saturation, boolean canAlwaysEat) {
        if (!GameEvents.hasListeners(PlayerFoodGainEvent.class)) {
            return UNCHANGED;
        }
        PlayerFoodGainEvent event = GameEvents.post(
                new PlayerFoodGainEvent(player, source, item, nutrition, saturation), player.level());
        if (GameEvents.canceled(event)) {
            return null;
        }
        if (event.nutrition() == nutrition && event.saturation() == saturation) {
            return UNCHANGED;
        }
        return new FoodProperties(event.nutrition(), event.saturation(), canAlwaysEat);
    }
}
