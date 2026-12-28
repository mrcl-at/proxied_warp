package at.mrcl.proxied_warp.core.bukkit;

import at.mrcl.proxied_warp.core.codec.FallbackCodec;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.plugin.messaging.PluginMessageListener;

public class BukkitFallbackPluginMessageListener implements PluginMessageListener {

    private final BukkitPlugin plugin;

    public BukkitFallbackPluginMessageListener(BukkitPlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public void onPluginMessageReceived(String channel, Player player, byte[] message) {
        final var codec = FallbackCodec.decode(message);

        final var location = LocationSerializer.deserialize(codec.location());
        if (location == null) return;

        final var target = Bukkit.getPlayer(codec.player());
        if (target == null) {
            plugin.getPlugin().getLogger().severe("Player not found: " + codec.player() + " (Message: " + codec.encode() + ")");
            return;
        }

        target.teleport(location);
    }
}
