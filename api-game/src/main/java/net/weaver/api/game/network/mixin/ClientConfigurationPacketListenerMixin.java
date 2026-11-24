package net.weaver.api.game.network.mixin;

import net.minecraft.client.multiplayer.ClientConfigurationPacketListenerImpl;
import net.minecraft.network.protocol.configuration.ClientboundSelectKnownPacks;
import net.weaver.api.game.network.GameNetworkBridge;
import net.weaver.api.game.network.sync.ModSyncClient;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Keeps the configuration phase from moving on while Weaver's mod sync waits for
 * the player.
 *
 * <p>The server finishes configuration only after the client answers
 * {@code SelectKnownPacks}. While a sync holds the bridge handshake request, that
 * answer is held too and replayed once the request is sent, so the server checks
 * the client's mods before it lets the player in.</p>
 */
@Mixin(ClientConfigurationPacketListenerImpl.class)
public abstract class ClientConfigurationPacketListenerMixin
{
    @Inject(method = "handleSelectKnownPacks(Lnet/minecraft/network/protocol/configuration/"
                    + "ClientboundSelectKnownPacks;)V",
            at = @At(value = "INVOKE",
                    target = "Lnet/minecraft/network/protocol/PacketUtils;ensureRunningOnSameThread("
                            + "Lnet/minecraft/network/protocol/Packet;Lnet/minecraft/network/PacketListener;"
                            + "Lnet/minecraft/network/PacketProcessor;)V",
                    shift = At.Shift.AFTER),
            cancellable = true)
    private void weaverSyncHoldKnownPacks(ClientboundSelectKnownPacks packet, CallbackInfo callback)
    {
        try
        {
            ClientConfigurationPacketListenerImpl listener = (ClientConfigurationPacketListenerImpl) (Object) this;
            if (ModSyncClient.defer(((ClientCommonPacketListenerAccessor) listener).weaver$connection(),
                    () -> listener.handleSelectKnownPacks(packet)))
            {
                callback.cancel();
            }
        }
        catch (Throwable failure)
        {
            GameNetworkBridge.logFailure("ClientConfigurationPacketListenerImpl.handleSelectKnownPacks", failure);
        }
    }
}
