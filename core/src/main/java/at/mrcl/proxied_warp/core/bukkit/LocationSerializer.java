package at.mrcl.proxied_warp.core.bukkit;

import at.mrcl.proxied_warp.core.codec.LocationCodec;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

public class LocationSerializer {
    private static final Gson GSON = new GsonBuilder().disableHtmlEscaping().create();

    public static @NonNull String serialize(Location location) {
        return GSON.toJson(new LocationCodec(
                location.getWorld().getName(),
                location.getX(),
                location.getY(),
                location.getZ(),
                location.getYaw(),
                location.getPitch()
        ));
    }

    public static @Nullable Location deserialize(String location) {
        if (location.equalsIgnoreCase("{}")) return null;
        final var codec = GSON.fromJson(location, LocationCodec.class);
        return new Location(
                Bukkit.getWorld(codec.world()),
                codec.x(),
                codec.y(),
                codec.z(),
                codec.yaw(),
                codec.pitch()
        );
    }
}
