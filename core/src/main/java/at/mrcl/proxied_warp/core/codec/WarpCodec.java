package at.mrcl.proxied_warp.core.codec;

import com.google.common.io.ByteStreams;

public class WarpCodec implements Codec {

    private final String player, server, warp, location;
    private String sourceServer;

    public WarpCodec(String player, String server, String warp, String sourceServer, String location) {
        this.player = player;
        this.server = server;
        this.warp = warp;
        this.sourceServer = sourceServer;
        this.location = location;
    }

    public static WarpCodec decode(String[] args) {
        if (args.length != 5) throw new IllegalArgumentException("Invalid message format");
        return new WarpCodec(args[0], args[1], args[2], args[3], args[4]);
    }

    public static WarpCodec decode(String message) {
        final var args = message.split(";");
        return decode(args);
    }

    public static WarpCodec decode(byte[] data) {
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

    public String warp() {
        return warp;
    }

    public String sourceServer() {
        return sourceServer;
    }

    public void sourceServer(String sourceServer) {
        this.sourceServer = sourceServer;
    }

    public String location() {
        return location;
    }

    public String encode() {
        return player + ";" + server + ";" + warp + ";" + sourceServer + ";" + location;
    }
}
