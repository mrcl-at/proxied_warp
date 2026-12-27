package at.mrcl.proxied_warp.bungeecord;

import at.mrcl.proxied_warp.core.ProjectVariable;
import at.mrcl.proxied_warp.core.bukkit.MessageKey;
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
        ProxyServer.getInstance().getPluginManager().registerListener(this, this);
    }

    @EventHandler
    public void onPluginMessageEvent(PluginMessageEvent event) {
        try {
            if (!event.getTag().equals(ProjectVariable.CHANNEL_WARP)) return;
            final var codec = WarpCodec.decode(event.getData());

            final var player = getPlayerOrThrow(codec);
            final var server = getServerOrThrow(player, codec);

            if (!player.getServer().getInfo().getName().equals(server.getName())) {
                player.connect(server, (result, _) -> {
                    if (result) {
                        sendPluginMessage(player, ProjectVariable.CHANNEL_WARP, codec.encode());
                    } else {
                        getLogger().warning("Player " + player.getName() + " failed to connect to server " + server.getName());
                        sendPluginMessage(player, ProjectVariable.CHANNEL_MESSAGE, player.getName() + " " + MessageKey.CONNECTION_FAILED.name());
                    }
                });
            } else {
                sendPluginMessage(player, ProjectVariable.CHANNEL_WARP, codec.encode());
            }
        } catch (Exception e) {
            getLogger().severe(e.getMessage());
        }
    }

    private ProxiedPlayer getPlayerOrThrow(WarpCodec warpCodec) {
        final var player = ProxyServer.getInstance().getPlayer(warpCodec.player());
        if (player != null) return player;
        throw new IllegalArgumentException("Player " + warpCodec.player() + " not found!");
    }

    private ServerInfo getServerOrThrow(ProxiedPlayer player, WarpCodec warpCodec) {
        final var server = ProxyServer.getInstance().getServerInfo(warpCodec.server());
        if (server != null) return server;
        sendPluginMessage(player, ProjectVariable.CHANNEL_MESSAGE, player.getName() + " " + MessageKey.SERVER_NOT_FOUND.name());
        throw new IllegalArgumentException("Server " + warpCodec.server() + " not found!");
    }

    private void sendPluginMessage(ProxiedPlayer player, String channel, String message) {
        final var output = ByteStreams.newDataOutput();
        output.writeUTF(message);
        if (player.getServer() != null) {
            player.getServer().sendData(channel, output.toByteArray());
        }
    }
}
