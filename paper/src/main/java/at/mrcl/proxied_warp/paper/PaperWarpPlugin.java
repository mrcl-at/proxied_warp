package at.mrcl.proxied_warp.paper;

import at.mrcl.proxied_warp.core.ProjectVariable;
import at.mrcl.proxied_warp.core.bukkit.BukkitPlugin;
import at.mrcl.proxied_warp.core.bukkit.MessageKey;
import net.kyori.adventure.text.minimessage.MiniMessage;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bstats.bukkit.Metrics;
import org.bukkit.command.CommandSender;
import org.bukkit.plugin.java.JavaPlugin;

public class PaperWarpPlugin extends JavaPlugin implements BukkitPlugin {

    @Override
    public void onEnable() {
        enable();
        new Metrics(this, ProjectVariable.B_STATS_ID_BUKKIT);
    }

    @Override
    public JavaPlugin getPlugin() {
        return this;
    }

    @Override
    public boolean isPaperPlugin() {
        return true;
    }

    @Override
    public void sendMessage(CommandSender sender, MessageKey key, String fallback) {
        sender.sendMessage(MiniMessage.miniMessage().deserialize(getMessage(key, fallback)));
    }

    @Override
    public void sendMessage(CommandSender sender, MessageKey key) {
        final var component = MiniMessage.miniMessage().deserialize(
                getMessage(key, MessageKey.KEY_NOT_FOUND.getDefault(isPaperPlugin())),
                Placeholder.parsed("key", key.getKey())
        );
        sender.sendMessage(component);
    }
}
