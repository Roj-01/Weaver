package net.weaver.api.game.event.block;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity;
import net.weaver.api.event.Event;

/**
 * Fired when a furnace, smoker or blast furnace is about to light a new piece
 * of fuel ({@code AbstractFurnaceBlockEntity#serverTick}, the burn duration
 * lookup). The burn time is changeable. Cancelable: the fuel is not lit and
 * stays in its slot. A burn time of 0 does the same.
 *
 * <p>Not a NeoForge event (NeoForge's fuel event only sets an item's burn time
 * for every furnace).</p>
 */
public final class FurnaceBurnEvent extends Event {
    private final ServerLevel level;
    private final BlockPos pos;
    private final AbstractFurnaceBlockEntity furnace;
    private final ItemStack fuel;
    private final int originalBurnTime;
    private int burnTime;

    public FurnaceBurnEvent(ServerLevel level, BlockPos pos, AbstractFurnaceBlockEntity furnace, ItemStack fuel,
                            int burnTime) {
        super(true);
        this.level = level;
        this.pos = pos;
        this.furnace = furnace;
        this.fuel = fuel;
        this.originalBurnTime = burnTime;
        this.burnTime = burnTime;
    }

    public ServerLevel level() {
        return level;
    }

    public BlockPos pos() {
        return pos;
    }

    public AbstractFurnaceBlockEntity furnace() {
        return furnace;
    }

    /** A copy of the fuel stack. */
    public ItemStack fuel() {
        return fuel;
    }

    public int originalBurnTime() {
        return originalBurnTime;
    }

    /** Ticks the fuel burns. */
    public int burnTime() {
        return burnTime;
    }

    /** Changes the burn time; negative values become 0. */
    public void setBurnTime(int burnTime) {
        this.burnTime = Math.max(0, burnTime);
    }
}
