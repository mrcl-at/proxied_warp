package at.mrcl.proxied_warp.core.bukkit.command;

import at.mrcl.proxied_warp.core.bukkit.BukkitPlugin;
import at.mrcl.proxied_warp.core.bukkit.LocationSerializer;
import at.mrcl.proxied_warp.core.bukkit.MessageKey;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.jspecify.annotations.NonNull;

import java.util.List;

public class ProxiedWarpCommand extends AbstractProxiedWarpCommand {

    public ProxiedWarpCommand(BukkitPlugin plugin) {
        super(plugin, "proxiedwarp.warp.");
    }

    @Override
    public boolean onCommand(@NonNull CommandSender sender, @NonNull Command command, @NonNull String label, String @NonNull [] args) {
        if (sender instanceof Player player) {
            final var warpInfo = WarpInfo.getInfo(
                    plugin,
                    false,
                    player.getName(),
                    args,
                    LocationSerializer.serialize(player.getLocation())
            );
            makeChecksThenSendPluginMessage(sender, warpInfo);
        } else {
            sender.sendMessage("§cThis command can only be executed by players.");
        }
        return true;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String label, String[] args) {
        if (args.length == 1) {
            return filterSuggestions(args[0], getFirstArgSuggestions());
        } else if (args.length == 2) {
            return filterSuggestions(args[1], getStringList("whitelisted-warps"));
        }
        return List.of();
    }

    @Override
    protected MessageKey getUsage() {
        return MessageKey.USAGE;
    }
}
