package net.weaver.api.game.network.sync;

import java.util.Objects;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.weaver.api.annotation.Internal;

/**
 * The {@code weaver:mod_sync} custom payload: one {@link ModSyncProtocol} message.
 * Registered next to the bridge payload in both directions and both phases;
 * peers without Weaver's mod sync decode it as an unknown payload and ignore it.
 */
@Internal
public record ModSyncPayload(byte[] body) implements CustomPacketPayload
{
    /** The largest body: a 256 KiB chunk plus its header, inside the 1 MiB clientbound limit. */
    public static final int MAX_BODY = 512 * 1024;
    public static final Identifier ID = Identifier.fromNamespaceAndPath("weaver", "mod_sync");
    public static final Type<ModSyncPayload> TYPE = new Type<>(ID);
    public static final StreamCodec<FriendlyByteBuf, ModSyncPayload> STREAM_CODEC =
            CustomPacketPayload.codec(ModSyncPayload::write, ModSyncPayload::new);

    public ModSyncPayload
    {
        Objects.requireNonNull(body, "body");
        if (body.length > MAX_BODY)
        {
            throw new IllegalArgumentException("mod sync body of " + body.length + " bytes exceeds " + MAX_BODY);
        }
    }

    private ModSyncPayload(FriendlyByteBuf buffer)
    {
        this(buffer.readByteArray(MAX_BODY));
    }

    private void write(FriendlyByteBuf buffer)
    {
        buffer.writeByteArray(body);
    }

    @Override
    public Type<ModSyncPayload> type()
    {
        return TYPE;
    }
}
