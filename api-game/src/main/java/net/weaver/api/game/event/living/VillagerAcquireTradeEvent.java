package net.weaver.api.game.event.living;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.world.item.trading.VillagerTrade;
import net.weaver.api.event.Event;

/**
 * Fired for each new trade a villager or wandering trader is about to get
 * ({@code AbstractVillager#addOffersFromItemListings} and its no-duplicates
 * twin, after the trade made its offer and before it is added). Listeners can
 * replace the offer, or set it to {@code null} to skip it (vanilla then rolls
 * another trade from the set when one is left). Cancelable, same as setting
 * {@code null}.
 *
 * <p>Not a NeoForge event (NeoForge's trade events edit the trade tables, not
 * what one merchant gets).</p>
 */
public final class VillagerAcquireTradeEvent extends Event {
    private final Entity merchant;
    private final VillagerTrade trade;
    private final MerchantOffer original;
    private MerchantOffer offer;

    public VillagerAcquireTradeEvent(Entity merchant, VillagerTrade trade, MerchantOffer offer) {
        super(true);
        this.merchant = merchant;
        this.trade = trade;
        this.original = offer;
        this.offer = offer;
    }

    /** The villager or trader, or {@code null} when the loot context names none. */
    public Entity merchant() {
        return merchant;
    }

    /** The trade definition that made the offer. */
    public VillagerTrade trade() {
        return trade;
    }

    public MerchantOffer originalOffer() {
        return original;
    }

    public MerchantOffer offer() {
        return offer;
    }

    /** Replaces the offer; {@code null} skips it. */
    public void setOffer(MerchantOffer offer) {
        this.offer = offer;
    }
}
