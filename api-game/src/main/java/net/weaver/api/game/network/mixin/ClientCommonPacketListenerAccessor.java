package net.weaver.api.game.network.mixin;

import net.minecraft.client.multiplayer.ClientCommonPacketListenerImpl;
import net.minecraft.network.Connection;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/**
 * Reads the connection of a client packet listener, which 26.3 keeps protected.
 */
@Mixin(ClientCommonPacketListenerImpl.class)
public interface ClientCommonPacketListenerAccessor
{
    /**
     * The connection the listener is bound to.
     *
     * @return the connection, never {@code null}
     */
    @Accessor("connection")
    Connection weaver$connection();
}
