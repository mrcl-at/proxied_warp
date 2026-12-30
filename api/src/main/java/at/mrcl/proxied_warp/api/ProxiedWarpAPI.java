package at.mrcl.proxied_warp.api;

import org.jspecify.annotations.Nullable;

import java.util.Optional;

/**
 * Registry for the optional warp provider on a backend server.
 * Only one provider may be registered at a time.
 */
public class ProxiedWarpAPI {

    @Nullable
    private static WarpProvider provider;

    public ProxiedWarpAPI() {
    }

    /**
     * Registers a provider or unregisters the current provider when passed {@code null}.
     * A registered provider must be unregistered before another can be registered.
     *
     * @param provider the provider to register, or {@code null} to unregister it
     * @throws IllegalStateException if a provider is already registered and {@code provider} is not null
     */
    public static void setProvider(@Nullable WarpProvider provider) {
        if (ProxiedWarpAPI.provider != null && provider != null) throw new IllegalStateException("Provider already set");
        ProxiedWarpAPI.provider = provider;
    }

    /**
     * Returns the currently registered provider, if any.
     *
     * @return an optional containing the provider, or an empty optional if none is registered
     */
    public static Optional<WarpProvider> getProvider() {
        return Optional.ofNullable(provider);
    }
}
