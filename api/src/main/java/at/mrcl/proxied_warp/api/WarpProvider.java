package at.mrcl.proxied_warp.api;

import org.jspecify.annotations.NullMarked;

@NullMarked
public interface WarpProvider {
    boolean warpExists(String warpName);
    default boolean hasPermission(String warpName, String playerName) {
        return true;
    }
}
