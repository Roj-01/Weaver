package net.weaver.api.game.event.player;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.weaver.api.event.Event;

/**
 * Fired when a player is about to gain food and saturation: eating a food item
 * ({@code FoodProperties#onConsume}), eating cake ({@code CakeBlock#eat}), or
 * the Saturation effect ({@code SaturationMobEffect#applyEffectTick}). Both
 * amounts are changeable. Cancelable: the player gains nothing (the item is
 * still eaten).
 *
 * <p>Not a NeoForge event.</p>
 */
public final class PlayerFoodGainEvent extends Event {
    /** Where the food comes from. */
    public enum Source {
        ITEM,
        CAKE,
        EFFECT
    }

    private final Player player;
    private final Source source;
    private final ItemStack item;
    private final int originalNutrition;
    private final float originalSaturation;
    private int nutrition;
    private float saturation;

    public PlayerFoodGainEvent(Player player, Source source, ItemStack item, int nutrition, float saturation) {
        super(true);
        this.player = player;
        this.source = source;
        this.item = item;
        this.originalNutrition = nutrition;
        this.originalSaturation = saturation;
        this.nutrition = nutrition;
        this.saturation = saturation;
    }

    public Player player() {
        return player;
    }

    public Source source() {
        return source;
    }

    /** The eaten item for {@link Source#ITEM}, otherwise empty. */
    public ItemStack item() {
        return item;
    }

    public int originalNutrition() {
        return originalNutrition;
    }

    public float originalSaturation() {
        return originalSaturation;
    }

    /** Food points gained (vanilla clamps the food level to 0..20). */
    public int nutrition() {
        return nutrition;
    }

    public void setNutrition(int nutrition) {
        this.nutrition = nutrition;
    }

    /** Saturation points gained (vanilla caps saturation at the food level). */
    public float saturation() {
        return saturation;
    }

    /** Changes the saturation gained; NaN and infinite values are ignored. */
    public void setSaturation(float saturation) {
        if (Float.isFinite(saturation)) {
            this.saturation = saturation;
        }
    }
}
