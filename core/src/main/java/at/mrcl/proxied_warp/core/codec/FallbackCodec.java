package at.mrcl.proxied_warp.core.codec;

import com.google.common.io.ByteStreams;

public record FallbackCodec(
        String player,
        String server,
        String location
) implements Codec {
    public static FallbackCodec decode(String[] args) {
        if (args.length != 3) throw new IllegalArgumentException("Invalid message format");
        return new FallbackCodec(args[0], args[1], args[2]);
    }

    public static FallbackCodec decode(String message) {
        final var args = message.split(";");
        return decode(args);
    }

    public static FallbackCodec decode(byte[] data) {
        return decode(ByteStreams.newDataInput(data).readUTF());
    }

    public String encode() {
        return player + ";" + server + ";" + location;
    }
}
