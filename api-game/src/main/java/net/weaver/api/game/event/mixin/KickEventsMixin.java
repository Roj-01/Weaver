package net.weaver.api.game.event.mixin;

import net.minecraft.network.DisconnectionDetails;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerCommonPacketListenerImpl;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import net.weaver.api.game.event.player.PlayerKickEvent;
import net.weaver.api.game.event.support.GameEvents;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Kicks: {@link PlayerKickEvent} for players in the world, not while the server stops. */
@Mixin(ServerCommonPacketListenerImpl.class)
public abstract class KickEventsMixin {
    @Unique
    private static final ThreadLocal<Boolean> weaver$reinvoking = ThreadLocal.withInitial(() -> false);

    @Shadow
    @Final
    protected MinecraftServer server;

    @Shadow
    public abstract void disconnect(DisconnectionDetails details);

    @Inject(method = "disconnect(Lnet/minecraft/network/DisconnectionDetails;)V", at = @At("HEAD"), cancellable = true)
    private void weaver$kick(DisconnectionDetails details, CallbackInfo callback) {
        if (weaver$reinvoking.get() || !((Object) this instanceof ServerGamePacketListenerImpl game)
                || game.player == null || !server.isRunning()
                || !GameEvents.hasListeners(PlayerKickEvent.class)) {
            return;
        }
        PlayerKickEvent event = GameEvents.post(new PlayerKickEvent(game.player, details.reason()),
                game.player.level());
        if (GameEvents.canceled(event)) {
            callback.cancel();
            return;
        }
        if (event.reason() != details.reason()) {
            callback.cancel();
            weaver$reinvoking.set(true);
            try {
                disconnect(new DisconnectionDetails(event.reason(), details.report(), details.bugReportLink()));
            } finally {
                weaver$reinvoking.set(false);
            }
        }
    }
}
