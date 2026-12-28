package at.mrcl.proxied_warp.bungeecord;

import at.mrcl.proxied_warp.core.ProjectVariable;
import at.mrcl.proxied_warp.core.bukkit.MessageKey;
import at.mrcl.proxied_warp.core.codec.Codec;
import at.mrcl.proxied_warp.core.codec.FallbackCodec;
import at.mrcl.proxied_warp.core.codec.WarpCodec;
import com.google.common.io.ByteStreams;
import net.md_5.bungee.api.ProxyServer;
import net.md_5.bungee.api.config.ServerInfo;
import net.md_5.bungee.api.connection.ProxiedPlayer;
import net.md_5.bungee.api.event.PluginMessageEvent;
import net.md_5.bungee.api.plugin.Listener;
import net.md_5.bungee.api.plugin.Plugin;
import net.md_5.bungee.event.EventHandler;
import org.bstats.bungeecord.Metrics;

public class BungeeWarpPlugin extends Plugin implements Listener {

    @Override
    public void onEnable() {
        new Metrics(this, ProjectVariable.B_STATS_ID_BUNGEECORD);
        ProxyServer.getInstance().registerChannel(ProjectVariable.CHANNEL_WARP);
        ProxyServer.getInstance().registerChannel(ProjectVariable.CHANNEL_MESSAGE);
        ProxyServer.getInstance().registerChannel(ProjectVariable.CHANNEL_FALLBACK);
        ProxyServer.getInstance().getPluginManager().registerListener(this, this);
    }

    @EventHandler
    public void onPluginMessageEvent(PluginMessageEvent event) {
        try {
            final var codec = getCodec(event);
            if (codec == null) return;

            final var player = getPlayerOrThrow(codec);
            final var server = getServerOrThrow(player, codec);

            final var sourceServer = player.getServer().getInfo().getName();
            addSourceServer(codec, sourceServer);

            if (!sourceServer.equalsIgnoreCase(server.getName())) {
                player.connect(server, (result, _) -> {
                    if (result) {
                        sendPluginMessage(player, event.getTag(), codec.encode());
                    } else {
                        getLogger().warning("Player " + player.getName() + " failed to connect to server " + server.getName());
                        sendPluginMessage(player, ProjectVariable.CHANNEL_MESSAGE, player.getName() + " " + MessageKey.CONNECTION_FAILED.name());
                    }
                });
            } else {
                sendPluginMessage(player, event.getTag(), codec.encode());
            }
        } catch (Exception e) {
            getLogger().severe(e.getMessage());
        }
    }

    private Codec getCodec(PluginMessageEvent event) {
        if (event.getTag().equals(ProjectVariable.CHANNEL_WARP)) return WarpCodec.decode(event.getData());
        if (event.getTag().equals(ProjectVariable.CHANNEL_FALLBACK)) return FallbackCodec.decode(event.getData());
        return null;
    }

    private void addSourceServer(Codec codec, String sourceServer) {
        if (codec instanceof FallbackCodec fallbackCodec) {
            if (isServerInvalid(fallbackCodec.server()))
                fallbackCodec.server(sourceServer);
        } else if (codec instanceof WarpCodec warpCodec) {
            if (isServerInvalid(warpCodec.sourceServer()))
                warpCodec.sourceServer(sourceServer);
        }
    }

    private boolean isServerInvalid(String server) {
        return server == null || server.isBlank() || server.equals("null");
    }

    private ProxiedPlayer getPlayerOrThrow(Codec codec) {
        final var player = ProxyServer.getInstance().getPlayer(codec.player());
        if (player != null) return player;
        throw new IllegalArgumentException("Player " + codec.player() + " not found!");
    }

    private ServerInfo getServerOrThrow(ProxiedPlayer player, Codec codec) {
        final var server = ProxyServer.getInstance().getServerInfo(codec.server());
        if (server != null) return server;
        sendPluginMessage(player, ProjectVariable.CHANNEL_MESSAGE, player.getName() + " " + MessageKey.SERVER_NOT_FOUND.name());
        throw new IllegalArgumentException("Server " + codec.server() + " not found!");
    }

    private void sendPluginMessage(ProxiedPlayer player, String channel, String message) {
        ProxyServer.getInstance().getScheduler().runAsync(this, () -> {
            try {
                Thread.sleep(200);
            } catch (InterruptedException _) {}
            final var output = ByteStreams.newDataOutput();
            output.writeUTF(message);
            if (player.getServer() != null) {
                player.getServer().sendData(channel, output.toByteArray());
            }
        });
    }
}
