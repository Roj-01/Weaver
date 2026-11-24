package net.weaver.api.game.event.support;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import java.util.List;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.component.BundleContents;
import net.weaver.api.game.event.player.BundleChangeEvent;

/** Shared by the bundle mixin: {@link BundleChangeEvent} before an item goes in or comes out. */
public final class BundleEvents {
    private BundleEvents() {
    }

    /** Whether the insert of {@code item} may go ahead. */
    public static boolean allowInsert(Player player, ItemStack bundle, ItemStack item) {
        return item.isEmpty() || !GameEvents.hasListeners(BundleChangeEvent.class)
                || !GameEvents.canceled(GameEvents.post(new BundleChangeEvent(player, bundle, item.copy(),
                BundleChangeEvent.Kind.INSERT), player.level()));
    }

    /** Runs {@code removeOne} unless a listener cancels; {@code null} (nothing removed) when canceled. */
    public static ItemStack remove(BundleContents.Mutable contents, Operation<ItemStack> original, Player player,
                                   ItemStack bundle) {
        if (player == null || !GameEvents.hasListeners(BundleChangeEvent.class)) {
            return original.call(contents);
        }
        ItemStack next = peek(bundle);
        if (next.isEmpty()) {
            return original.call(contents);
        }
        if (GameEvents.canceled(GameEvents.post(new BundleChangeEvent(player, bundle, next,
                BundleChangeEvent.Kind.REMOVE), player.level()))) {
            return null;
        }
        return original.call(contents);
    }

    /** The stack {@code removeOne} takes: the selected one, or the first. */
    private static ItemStack peek(ItemStack bundle) {
        BundleContents contents = bundle.get(DataComponents.BUNDLE_CONTENTS);
        if (contents == null || contents.isEmpty()) {
            return ItemStack.EMPTY;
        }
        List<ItemStackTemplate> items = contents.items();
        int selected = contents.getSelectedItemIndex();
        int index = selected < 0 || selected >= items.size() ? 0 : selected;
        return items.get(index).create();
    }
}
