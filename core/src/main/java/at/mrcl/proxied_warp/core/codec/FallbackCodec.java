package at.mrcl.proxied_warp.core.codec;

import com.google.common.io.ByteStreams;

public class FallbackCodec implements Codec {

    private final String player, location;
    private String server;

    public FallbackCodec(String player, String server, String location) {
        this.player = player;
        this.server = server;
        this.location = location;
    }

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

    @Override
    public String player() {
        return player;
    }

    @Override
    public String server() {
        return server;
    }

    public void server(String server) {
        this.server = server;
    }

    public String location() {
        return location;
    }

    public String encode() {
        return player + ";" + server + ";" + location;
    }
}
