package at.mrcl.proxied_warp.core.codec;

public record LocationCodec(
        String world,
        double x, double y, double z,
        float yaw, float pitch
) {
}
