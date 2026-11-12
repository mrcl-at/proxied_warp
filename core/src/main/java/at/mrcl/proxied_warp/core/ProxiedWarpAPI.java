package at.mrcl.proxied_warp.core;

import at.mrcl.proxied_warp.core.bukkit.provider.WarpProvider;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

import java.util.Objects;
import java.util.Optional;

public class ProxiedWarpAPI {

    @Nullable
    private static WarpProvider provider;

    public static void setProvider(@NonNull WarpProvider provider) {
        Objects.requireNonNull(provider, "Provider cannot be null");
        if (ProxiedWarpAPI.provider != null) throw new IllegalStateException("Provider already set");
        ProxiedWarpAPI.provider = provider;
    }

    public static Optional<WarpProvider> getProvider() {
        return Optional.ofNullable(provider);
    }
}
