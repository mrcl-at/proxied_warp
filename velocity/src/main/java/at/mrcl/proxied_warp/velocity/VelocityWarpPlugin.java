package at.mrcl.proxied_warp.velocity;

import at.mrcl.proxied_warp.core.ProjectVariable;
import at.mrcl.proxied_warp.core.bukkit.MessageKey;
import at.mrcl.proxied_warp.core.codec.FallbackCodec;
import at.mrcl.proxied_warp.core.codec.Codec;
import at.mrcl.proxied_warp.core.codec.WarpCodec;
import com.google.common.io.ByteStreams;
import com.google.inject.Inject;
import com.velocitypowered.api.event.Subscribe;
import com.velocitypowered.api.event.connection.PluginMessageEvent;
import com.velocitypowered.api.event.proxy.ProxyInitializeEvent;
import com.velocitypowered.api.plugin.Plugin;
import com.velocitypowered.api.proxy.ProxyServer;
import com.velocitypowered.api.proxy.messages.MinecraftChannelIdentifier;
import com.velocitypowered.api.proxy.server.RegisteredServer;
import org.bstats.velocity.Metrics;
import org.slf4j.Logger;

@Plugin( id = "proxied_warp", name = "proxied_warp", version = "1.4.0", authors = { "mrcl" })
public class VelocityWarpPlugin {

    private static final MinecraftChannelIdentifier CHANNEL_IDENTIFIER_WARP = MinecraftChannelIdentifier.from(ProjectVariable.CHANNEL_WARP);
    private static final MinecraftChannelIdentifier CHANNEL_IDENTIFIER_FALLBACK = MinecraftChannelIdentifier.from(ProjectVariable.CHANNEL_FALLBACK);
    private static final MinecraftChannelIdentifier CHANNEL_IDENTIFIER_MESSAGE = MinecraftChannelIdentifier.from(ProjectVariable.CHANNEL_MESSAGE);

    private final ProxyServer server;
    private final Logger logger;
    private final Metrics.Factory metricsFactory;

    @Inject
    public VelocityWarpPlugin(ProxyServer server, Logger logger, Metrics.Factory metricsFactory) {
        this.server = server;
        this.logger = logger;
        this.metricsFactory = metricsFactory;
    }

    @Subscribe
    public void onProxyInitializeEvent(ProxyInitializeEvent event) {
        server.getChannelRegistrar().register(CHANNEL_IDENTIFIER_WARP);
        server.getChannelRegistrar().register(CHANNEL_IDENTIFIER_MESSAGE);
        server.getChannelRegistrar().register(CHANNEL_IDENTIFIER_FALLBACK);
        metricsFactory.make(this, ProjectVariable.B_STATS_ID_VELOCITY);
    }

    @Subscribe
    public void onPluginMessageEvent(PluginMessageEvent event) {
        try {
            final var codec = getCodec(event);
            if (codec == null) return;

            server.getPlayer(codec.player()).ifPresentOrElse(player -> {
                server.getServer(codec.server()).ifPresentOrElse(registeredServer -> {
                    final var sourceServer = player.getCurrentServer();
                    sourceServer.ifPresent(serverInfo -> addSourceServer(codec, serverInfo.getServerInfo().getName()));

                    if (sourceServer.isPresent() && sourceServer.get().getServerInfo().equals(registeredServer.getServerInfo())) {
                        sendPluginMessage(registeredServer, MinecraftChannelIdentifier.from(event.getIdentifier().getId()), codec.encode());
                    } else {
                        player.createConnectionRequest(registeredServer)
                                .connect()
                                .whenComplete((result, throwable) -> {
                                    if (throwable != null) {
                                        logger.error("Error while connecting to server: {}", throwable.getMessage());
                                        sendPluginMessage(registeredServer, CHANNEL_IDENTIFIER_MESSAGE, codec.player() + " " + MessageKey.CONNECTION_FAILED.name());
                                        return;
                                    }
                                    sendPluginMessage(registeredServer, MinecraftChannelIdentifier.from(event.getIdentifier().getId()), codec.encode());
                                });
                    }
                }, () ->  {
                    logger.error("Server not found: {}", codec.server());
                    sendPluginMessage(player.getCurrentServer().get().getServer(), CHANNEL_IDENTIFIER_MESSAGE, player.getUsername() + " " + MessageKey.SERVER_NOT_FOUND.name());
                });
            }, () -> logger.error("Player not found: {}", codec.player()));
        } catch (Exception exception) {
            logger.error("Error while processing message: {}", exception.getMessage());
        } finally {
            event.setResult(PluginMessageEvent.ForwardResult.handled());
        }
    }

    private Codec getCodec(PluginMessageEvent event) {
        if (event.getIdentifier().equals(CHANNEL_IDENTIFIER_WARP)) return WarpCodec.decode(event.getData());
        if (event.getIdentifier().equals(CHANNEL_IDENTIFIER_FALLBACK)) return FallbackCodec.decode(event.getData());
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

    private void sendPluginMessage(RegisteredServer server, MinecraftChannelIdentifier channel,  String message) {
        final var output = ByteStreams.newDataOutput();
        output.writeUTF(message);
        server.sendPluginMessage(channel, output.toByteArray());
    }
}
