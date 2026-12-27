package at.mrcl.proxied_warp.spigot;

import at.mrcl.proxied_warp.core.ProjectVariable;
import at.mrcl.proxied_warp.core.bukkit.BukkitPlugin;
import at.mrcl.proxied_warp.core.bukkit.MessageKey;
import org.bstats.bukkit.Metrics;
import org.bukkit.command.CommandSender;
import org.bukkit.plugin.java.JavaPlugin;

public class SpigotWarpPlugin extends JavaPlugin implements BukkitPlugin {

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
    public void sendMessage(CommandSender sender, MessageKey key, String fallback) {
        sender.sendMessage(getMessage(key, fallback).replace("&", "§"));
    }

    @Override
    public boolean isPaperPlugin() {
        return false;
    }

    @Override
    public void sendMessage(CommandSender sender, MessageKey key) {
        sender.sendMessage(getMessage(key, MessageKey.KEY_NOT_FOUND.getDefault(isPaperPlugin())).formatted(key).replace("&", "§"));
    }
}
