package at.mrcl.proxied_warp.core.bukkit;

import at.mrcl.proxied_warp.core.ProjectVariable;
import at.mrcl.proxied_warp.core.bukkit.command.ProxiedWarpCommand;
import at.mrcl.proxied_warp.core.bukkit.command.ProxiedWarpOtherCommand;
import org.bukkit.command.CommandSender;
import org.bukkit.command.PluginCommand;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.plugin.java.JavaPlugin;

public interface BukkitPlugin {

    boolean isPaperPlugin();

    default void enable() {
        final var messenger = getPlugin().getServer().getMessenger();
        messenger.registerOutgoingPluginChannel(getPlugin(), ProjectVariable.CHANNEL);
        messenger.registerIncomingPluginChannel(getPlugin(), ProjectVariable.CHANNEL, new BukkitWarpPluginMessageListener(this));
        messenger.registerIncomingPluginChannel(getPlugin(), ProjectVariable.CHANNEL_MESSAGE, new BukkitMessagePluginMessageListener(this));

        getCommand("proxiedwarp").setExecutor(new ProxiedWarpCommand(this));
        getCommand("proxiedwarpother").setExecutor(new ProxiedWarpOtherCommand(this));

        getConfig().options().header("ProxiedWarp by mrcl - https://github.com/mrcl-at/proxied_warp");
        getConfig().addDefault("command-prefix", "warp");
        getConfig().addDefault("need-permission", false);
        getConfig().addDefault("whitelisted-servers", new String[]{});
        getConfig().addDefault("whitelisted-warps", new String[]{});
        getConfig().addDefault("aliases", null);
        getConfig().addDefault("message.usage", MessageKey.USAGE.getDefault(isPaperPlugin()));
        getConfig().addDefault("message.usage-other", MessageKey.USAGE_OTHER.getDefault(isPaperPlugin()));
        getConfig().addDefault("message.permission", MessageKey.PERMISSION.getDefault(isPaperPlugin()));
        getConfig().addDefault("message.server-not-whitelisted", MessageKey.SERVER_NOT_WHITELISTED.getDefault(isPaperPlugin()));
        getConfig().addDefault("message.warp-not-whitelisted", MessageKey.WARP_NOT_WHITELISTED.getDefault(isPaperPlugin()));
        getConfig().addDefault("message.player-not-online", MessageKey.PLAYER_NOT_ONLINE.getDefault(isPaperPlugin()));
        getConfig().addDefault("message.key-not-found", MessageKey.KEY_NOT_FOUND.getDefault(isPaperPlugin()));
        getConfig().addDefault("message.server-not-found", MessageKey.SERVER_NOT_FOUND.getDefault(isPaperPlugin()));
        getConfig().addDefault("message.connection-failed", MessageKey.CONNECTION_FAILED.getDefault(isPaperPlugin()));
        getConfig().options().copyDefaults(true);
        saveConfig();
    }

    JavaPlugin getPlugin();

    PluginCommand getCommand(String command);

    FileConfiguration getConfig();
    void saveConfig();

    default String getMessage(MessageKey key) {
        return getMessage(key, key.getDefault(isPaperPlugin()));
    }

    default String getMessage(MessageKey key, String fallback) {
        var message = getConfig().getString("message." + key.getKey());
        return message == null ? fallback : message;
    }
    void sendMessage(CommandSender sender, MessageKey key, String fallback);
    void sendMessage(CommandSender sender, MessageKey key);
}
