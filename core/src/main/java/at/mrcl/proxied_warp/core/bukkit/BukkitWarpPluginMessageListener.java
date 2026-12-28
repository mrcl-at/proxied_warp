package at.mrcl.proxied_warp.core.bukkit;

import at.mrcl.proxied_warp.api.ProxiedWarpAPI;
import at.mrcl.proxied_warp.core.ProjectVariable;
import at.mrcl.proxied_warp.core.codec.FallbackCodec;
import at.mrcl.proxied_warp.core.codec.WarpCodec;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.plugin.messaging.PluginMessageListener;
import org.jspecify.annotations.NonNull;

public class BukkitWarpPluginMessageListener implements PluginMessageListener {

    private final BukkitPlugin plugin;

    public BukkitWarpPluginMessageListener(BukkitPlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public void onPluginMessageReceived(@NonNull String channel, @NonNull Player player, byte @NonNull [] data) {
        // Message: <player> <server> <warp> <location>
        final var codec = WarpCodec.decode(data);

        final var target = Bukkit.getPlayer(codec.player());
        if (target == null) {
            plugin.getPlugin().getLogger().severe("Player not found: " + codec.player() + " (Message: " + codec.encode() + ")");
            return;
        }

        if (ProxiedWarpAPI.getProvider().isPresent()) {
            final var messageKey = makeProviderChecks(codec);
            if (messageKey != null) {
                fallback(target, codec, messageKey);
                return;
            }
        }

        Bukkit.dispatchCommand(player, plugin.getConfig().getString("command-prefix") + " " + codec.warp());
    }

    private MessageKey makeProviderChecks(WarpCodec codec) {
        final var provider = ProxiedWarpAPI.getProvider().get();
        if (!provider.warpExists(codec.warp())) return MessageKey.WARP_NOT_FOUND;
        if (!provider.hasPermission(codec.warp(), codec.player())) return MessageKey.PERMISSION;
        return null;
    }

    private void fallback(Player target, WarpCodec warpCodec, MessageKey messageKey) {
        Bukkit.getScheduler().runTaskLater(this.plugin.getPlugin(), () -> {
            this.plugin.sendMessage(target, messageKey);
            final var fallbackCodec = new FallbackCodec(warpCodec.player(), warpCodec.sourceServer(), warpCodec.location());
            target.sendPluginMessage(
                    this.plugin.getPlugin(),
                    ProjectVariable.CHANNEL_FALLBACK,
                    fallbackCodec.write()
            );
        }, 4L);
    }
}
