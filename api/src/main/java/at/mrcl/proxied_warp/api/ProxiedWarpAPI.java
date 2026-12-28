package at.mrcl.proxied_warp.api;

import org.jspecify.annotations.Nullable;

import java.util.Optional;

public class ProxiedWarpAPI {

    @Nullable
    private static WarpProvider provider;

    public static void setProvider(@Nullable WarpProvider provider) {
        if (ProxiedWarpAPI.provider != null && provider != null) throw new IllegalStateException("Provider already set");
        ProxiedWarpAPI.provider = provider;
    }

    public static Optional<WarpProvider> getProvider() {
        return Optional.ofNullable(provider);
    }
}
