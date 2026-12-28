package at.mrcl.proxied_warp.example.provider;

import at.mrcl.proxied_warp.api.ProxiedWarpAPI;
import at.mrcl.proxied_warp.api.WarpProvider;
import org.bukkit.Location;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.HashMap;
import java.util.Map;

public class ProxiedWarpProviderPlugin extends JavaPlugin implements WarpProvider {

    private final Map<String, Location> warps = new HashMap<>();

    @Override
    public void onEnable() {
        ProxiedWarpAPI.setProvider(this);
        getCommand("warp").setExecutor(this);
    }

    @Override
    public void onDisable() {
        ProxiedWarpAPI.setProvider(null);
    }

    @Override
    public boolean warpExists(String warpName) {
        return this.warps.containsKey(warpName.toLowerCase());
    }

    @Override
    public boolean hasPermission(String warpName, String playerName) {
        return true;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendRichMessage("<red>Only players can use this command.");
            return true;
        }

        if (args.length == 1) {
            final String warpName = args[0].toLowerCase();
            final var warpLocation = this.warps.get(warpName);
            if (warpLocation != null) {
                player.teleport(warpLocation);
            } else {
                this.warps.put(warpName, player.getLocation());
                player.sendRichMessage("<red>Warp <gray>%s</gray> set.".formatted(warpName));
            }
            return true;
        }
        player.sendRichMessage("<red>Usage:</red> /warp <warp>");
        return true;
    }
}
