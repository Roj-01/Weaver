package net.weaver.api.game.network.sync;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.ArrayList;
import java.util.List;
import net.weaver.api.annotation.Internal;
import net.weaver.api.network.ModSyncPlan;

/**
 * Messages of Weaver's mod sync, carried in {@link ModSyncPayload} during the
 * configuration phase:
 *
 * <ol>
 *   <li>client {@code LIST}: what can I download?</li>
 *   <li>server {@code OFFER}: the files it shares, each with its SHA-256 and size;</li>
 *   <li>client {@code FETCH sha256 offset}, server {@code CHUNK sha256 offset bytes}, until each file is complete;</li>
 *   <li>server {@code ERROR reason} for a request it will not serve.</li>
 * </ol>
 *
 * <p>Decoding is strict: unknown kinds, unsafe names, hashes that are not
 * lower-case SHA-256, negative sizes and trailing bytes are rejected.</p>
 */
@Internal
public final class ModSyncProtocol
{
    /** The protocol version a {@code LIST} carries. */
    public static final int VERSION = 1;
    /** Bytes per {@code CHUNK}. */
    public static final int CHUNK_BYTES = 256 * 1024;
    /** The most entries an offer may list. */
    public static final int MAX_ENTRIES = 256;

    public static final byte LIST = 1;
    public static final byte OFFER = 2;
    public static final byte FETCH = 3;
    public static final byte CHUNK = 4;
    public static final byte ERROR = 5;

    /** What an offered file is. */
    public enum Kind
    {
        /** A mod the server loaded with side {@code both}; it has an id and a version. */
        MOD,
        /** An extra jar the server recommends (its {@code weaver-sync/mods} folder). */
        EXTRA_MOD,
        /** A config file for Weaver's config folder (its {@code weaver-sync/config} folder). */
        CONFIG
    }

    /** One offered file. {@code name} is a jar file name, or a relative path for a config. */
    public record Entry(Kind kind, String id, String version, String name, long size, String sha256)
    {
        public Entry
        {
            if (kind == null || id == null || version == null || id.length() > 64 || version.length() > 128)
            {
                throw new IllegalArgumentException("bad mod sync entry");
            }
            if (kind == Kind.CONFIG ? !ModSyncPlan.isConfigPath(name) : !ModSyncPlan.isJarName(name))
            {
                throw new IllegalArgumentException("unsafe mod sync name: " + name);
            }
            if (size < 0 || !ModSyncPlan.isSha256(sha256))
            {
                throw new IllegalArgumentException("bad mod sync size or hash for " + name);
            }
        }
    }

    /** A decoded message; only the fields of its type are set. */
    public record Message(byte type, int version, List<Entry> entries, String sha256, long offset, byte[] data,
                          long total, String reason)
    {
    }

    private ModSyncProtocol()
    {
    }

    public static byte[] list()
    {
        return write(out -> {
            out.writeByte(LIST);
            out.writeInt(VERSION);
        });
    }

    public static byte[] offer(List<Entry> entries)
    {
        if (entries.size() > MAX_ENTRIES)
        {
            throw new IllegalArgumentException("offer lists " + entries.size() + " files, more than " + MAX_ENTRIES);
        }
        return write(out -> {
            out.writeByte(OFFER);
            out.writeShort(entries.size());
            for (Entry entry : entries)
            {
                out.writeByte(entry.kind().ordinal());
                out.writeUTF(entry.id());
                out.writeUTF(entry.version());
                out.writeUTF(entry.name());
                out.writeLong(entry.size());
                out.writeUTF(entry.sha256());
            }
        });
    }

    public static byte[] fetch(String sha256, long offset)
    {
        if (!ModSyncPlan.isSha256(sha256) || offset < 0)
        {
            throw new IllegalArgumentException("bad fetch of " + sha256 + " at " + offset);
        }
        return write(out -> {
            out.writeByte(FETCH);
            out.writeUTF(sha256);
            out.writeLong(offset);
        });
    }

    public static byte[] chunk(String sha256, long offset, long total, byte[] data, int length)
    {
        return write(out -> {
            out.writeByte(CHUNK);
            out.writeUTF(sha256);
            out.writeLong(offset);
            out.writeLong(total);
            out.writeInt(length);
            out.write(data, 0, length);
        });
    }

    public static byte[] error(String reason)
    {
        String text = reason == null ? "error" : reason;
        return write(out -> {
            out.writeByte(ERROR);
            out.writeUTF(text.length() > 300 ? text.substring(0, 300) : text);
        });
    }

    /** Decodes one message; throws {@link IllegalArgumentException} on anything malformed. */
    public static Message read(byte[] body)
    {
        try (DataInputStream in = new DataInputStream(new ByteArrayInputStream(body)))
        {
            byte type = in.readByte();
            Message message = switch (type)
            {
                case LIST -> new Message(type, in.readInt(), List.of(), null, 0, null, 0, null);
                case OFFER ->
                {
                    int count = in.readUnsignedShort();
                    if (count > MAX_ENTRIES)
                    {
                        throw new IllegalArgumentException("offer lists too many files: " + count);
                    }
                    List<Entry> entries = new ArrayList<>(count);
                    for (int i = 0; i < count; i++)
                    {
                        int kind = in.readUnsignedByte();
                        if (kind >= Kind.values().length)
                        {
                            throw new IllegalArgumentException("unknown entry kind " + kind);
                        }
                        entries.add(new Entry(Kind.values()[kind], in.readUTF(), in.readUTF(), in.readUTF(),
                                in.readLong(), in.readUTF()));
                    }
                    yield new Message(type, 0, List.copyOf(entries), null, 0, null, 0, null);
                }
                case FETCH ->
                {
                    String sha = in.readUTF();
                    long offset = in.readLong();
                    if (!ModSyncPlan.isSha256(sha) || offset < 0)
                    {
                        throw new IllegalArgumentException("bad fetch");
                    }
                    yield new Message(type, 0, List.of(), sha, offset, null, 0, null);
                }
                case CHUNK ->
                {
                    String sha = in.readUTF();
                    long offset = in.readLong();
                    long total = in.readLong();
                    int length = in.readInt();
                    if (!ModSyncPlan.isSha256(sha) || offset < 0 || total < 0 || length < 0 || length > CHUNK_BYTES
                            || offset + length > total)
                    {
                        throw new IllegalArgumentException("bad chunk");
                    }
                    byte[] data = in.readNBytes(length);
                    if (data.length != length)
                    {
                        throw new IllegalArgumentException("short chunk");
                    }
                    yield new Message(type, 0, List.of(), sha, offset, data, total, null);
                }
                case ERROR -> new Message(type, 0, List.of(), null, 0, null, 0, in.readUTF());
                default -> throw new IllegalArgumentException("unknown mod sync message " + type);
            };
            if (in.available() > 0)
            {
                throw new IllegalArgumentException("trailing bytes in mod sync message " + type);
            }
            return message;
        }
        catch (IOException malformed)
        {
            throw new IllegalArgumentException("malformed mod sync message: " + malformed.getMessage(), malformed);
        }
    }

    private interface Writer
    {
        void write(DataOutputStream out) throws IOException;
    }

    private static byte[] write(Writer writer)
    {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        try (DataOutputStream out = new DataOutputStream(bytes))
        {
            writer.write(out);
        }
        catch (IOException impossible)
        {
            throw new UncheckedIOException(impossible);
        }
        return bytes.toByteArray();
    }
}
