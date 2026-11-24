package net.weaver.api.game.event.mixin;

import net.minecraft.network.protocol.common.ServerboundResourcePackPacket;
import net.minecraft.server.network.ServerCommonPacketListenerImpl;
import net.weaver.api.event.LogicalSide;
import net.weaver.api.game.event.player.ResourcePackStatusEvent;
import net.weaver.api.game.event.support.GameEvents;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Resource pack answers from clients: {@link ResourcePackStatusEvent}, once on the server thread. */
@Mixin(ServerCommonPacketListenerImpl.class)
public abstract class ResourcePackStatusEventsMixin {
    @Inject(method = "handleResourcePackResponse(Lnet/minecraft/network/protocol/common/ServerboundResourcePackPacket;)V",
            at = @At(value = "INVOKE",
                    target = "Lnet/minecraft/network/protocol/PacketUtils;ensureRunningOnSameThread(Lnet/minecraft/network/protocol/Packet;Lnet/minecraft/network/PacketListener;Lnet/minecraft/network/PacketProcessor;)V",
                    shift = At.Shift.AFTER))
    private void weaver$status(ServerboundResourcePackPacket packet, CallbackInfo callback) {
        if (GameEvents.hasListeners(ResourcePackStatusEvent.class)) {
            GameEvents.post(new ResourcePackStatusEvent(((ServerCommonPacketListenerImpl) (Object) this).getOwner(),
                    packet.id(), packet.action()), LogicalSide.SERVER);
        }
    }
}
