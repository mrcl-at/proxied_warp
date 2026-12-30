package at.mrcl.proxied_warp.api;

import org.jspecify.annotations.NullMarked;

/**
 * Checks warp availability and player permissions on the target backend server.
 * Register an implementation with {@link ProxiedWarpAPI#setProvider(WarpProvider)}.
 * If no provider is registered, these checks are skipped.
 */
@NullMarked
public interface WarpProvider {
    /**
     * Checks whether a warp exists on the target server.
     *
     * @param warpName the name of the requested warp
     * @return {@code true} if the warp exists
     */
    boolean warpExists(String warpName);

    /**
     * Checks whether the player may use the requested warp. This is called only
     * after {@link #warpExists(String)} returns {@code true}. The default allows access.
     *
     * @param warpName the name of the requested warp
     * @param playerName the name of the player to be warped
     * @return {@code true} if the player may use the warp
     */
    default boolean hasPermission(String warpName, String playerName) {
        return true;
    }
}
