package net.weaver.api.game.event.living;

import net.minecraft.world.entity.animal.sheep.Sheep;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.DyeColor;
import net.weaver.api.event.Event;

/**
 * Fired when a player is about to dye a sheep ({@code DyeItem#interactLivingEntity}).
 * The color is changeable. Cancelable: the sheep keeps its color and the dye is kept.
 *
 * <p>Not a NeoForge event.</p>
 */
public final class SheepDyeEvent extends Event {
    private final Sheep sheep;
    private final Player player;
    private DyeColor color;

    public SheepDyeEvent(Sheep sheep, Player player, DyeColor color) {
        super(true);
        this.sheep = sheep;
        this.player = player;
        this.color = color;
    }

    public Sheep sheep() {
        return sheep;
    }

    public Player player() {
        return player;
    }

    /** The new color. */
    public DyeColor color() {
        return color;
    }

    /** Changes the color; {@code null} is ignored. */
    public void setColor(DyeColor color) {
        if (color != null) {
            this.color = color;
        }
    }
}
