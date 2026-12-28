package at.mrcl.proxied_warp.core.bukkit.command;

import at.mrcl.proxied_warp.core.bukkit.BukkitPlugin;
import at.mrcl.proxied_warp.core.bukkit.LocationSerializer;
import at.mrcl.proxied_warp.core.bukkit.MessageKey;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.jspecify.annotations.NullMarked;

import java.util.List;

@NullMarked
public class ProxiedWarpOtherCommand extends AbstractProxiedWarpCommand {

    public ProxiedWarpOtherCommand(BukkitPlugin plugin) {
        super(plugin, "proxiedwarp.warp.other.");
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        final var warpInfo = WarpInfo.getInfo(
                plugin,
                true,
                args.length > 0 ? args[0] : null,
                args,
                sender instanceof Player p ? LocationSerializer.serialize(p.getLocation()) : "{}"
        );
        makeChecksThenSendPluginMessage(sender, warpInfo);
        return true;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String label, String[] args) {
        if (args.length == 1) {
            return filterSuggestions(args[0], Bukkit.getOnlinePlayers().stream().map(Player::getName).toList());
        } else if (args.length == 2) {
            return filterSuggestions(args[1], getFirstArgSuggestions());
        } else if (args.length == 3) {
            return filterSuggestions(args[2], getStringList("whitelisted-warps"));
        }
        return List.of();
    }

    @Override
    protected MessageKey getUsage() {
        return MessageKey.USAGE_OTHER;
    }
}
