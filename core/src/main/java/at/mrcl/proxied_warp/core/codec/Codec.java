package at.mrcl.proxied_warp.core.codec;

import com.google.common.io.ByteStreams;

public interface Codec {
    String player();
    String server();
    default byte[] write() {
        final var stream = ByteStreams.newDataOutput();
        stream.writeUTF(encode());
        return stream.toByteArray();
    }
    String encode();
}
