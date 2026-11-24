package net.weaver.api.game.event.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.npc.villager.AbstractVillager;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.world.item.trading.VillagerTrade;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.weaver.api.event.LogicalSide;
import net.weaver.api.game.event.living.VillagerAcquireTradeEvent;
import net.weaver.api.game.event.support.GameEvents;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * New merchant trades: {@link VillagerAcquireTradeEvent} for each offer a trade makes, in both of
 * vanilla's offer-filling loops (a {@code null} offer is skipped by vanilla itself).
 */
@Mixin(AbstractVillager.class)
public abstract class VillagerTradeEventsMixin {
    private static final String GET_OFFER = "Lnet/minecraft/world/item/trading/VillagerTrade;getOffer(Lnet/minecraft/world/level/storage/loot/LootContext;)Lnet/minecraft/world/item/trading/MerchantOffer;";

    @WrapOperation(method = {
            "addOffersFromItemListings(Lnet/minecraft/world/level/storage/loot/LootContext;Lnet/minecraft/world/item/trading/MerchantOffers;Lnet/minecraft/core/HolderSet;I)V",
            "addOffersFromItemListingsWithoutDuplicates(Lnet/minecraft/world/level/storage/loot/LootContext;Lnet/minecraft/world/item/trading/MerchantOffers;Lnet/minecraft/core/HolderSet;I)V"},
            at = @At(value = "INVOKE", target = GET_OFFER))
    private static MerchantOffer weaver$offer(VillagerTrade trade, LootContext context,
                                              Operation<MerchantOffer> original) {
        MerchantOffer offer = original.call(trade, context);
        if (offer == null || !GameEvents.hasListeners(VillagerAcquireTradeEvent.class)) {
            return offer;
        }
        Entity merchant = context.getOptional(LootContextParams.THIS_ENTITY);
        VillagerAcquireTradeEvent event = new VillagerAcquireTradeEvent(merchant, trade, offer);
        if (merchant != null) {
            GameEvents.post(event, merchant.level());
        } else {
            GameEvents.post(event, LogicalSide.SERVER);
        }
        return GameEvents.canceled(event) ? null : event.offer();
    }
}
