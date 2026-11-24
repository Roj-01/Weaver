package net.weaver.api.game.event.support;

import net.minecraft.core.dispenser.BlockSource;
import net.minecraft.world.item.ItemStack;
import net.weaver.api.game.event.block.DispenseItemEvent;

/** Posts {@link DispenseItemEvent} for the dispenser and dropper hooks. Internal. */
public final class DispenseEvents {
    private DispenseEvents() {
    }

    /** Whether a listener canceled dispensing {@code stack} from {@code slot}. */
    public static boolean canceled(BlockSource source, int slot, ItemStack stack) {
        if (!GameEvents.hasListeners(DispenseItemEvent.class)) {
            return false;
        }
        DispenseItemEvent event = new DispenseItemEvent(source.level(), source.pos().immutable(), source.state(),
                slot, stack.copy());
        return GameEvents.canceled(GameEvents.post(event, source.level()));
    }
}
