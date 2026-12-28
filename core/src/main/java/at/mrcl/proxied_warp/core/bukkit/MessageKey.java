package at.mrcl.proxied_warp.core.bukkit;

public enum MessageKey {
    USAGE(
            "usage",
            "&cUsage:&r /proxiedwarp <server/alias> [<warp>]",
            "<red>Usage:</red> /proxiedwarp <server/alias> [<warp>]"
    ),
    USAGE_OTHER(
            "usage-other",
            "&cUsage:&r /proxiedwarpother <player> <server/alias> [<warp>]",
            "<red>Usage:</red> /proxiedwarpother <player> <server/alias> [<warp>]"
    ),
    PERMISSION(
            "permission",
            "&cYou do not have permission to do that!",
            "<red>You do not have permission to do that!"
    ),
    SERVER_NOT_WHITELISTED(
            "server-not-whitelisted",
            "&cThis server is not whitelisted!",
            "<red>This server is not whitelisted!"
    ),
    WARP_NOT_WHITELISTED(
            "warp-not-whitelisted",
            "&cThis warp is not whitelisted!",
            "<red>This warp is not whitelisted!"
    ),
    PLAYER_NOT_ONLINE(
            "player-not-online",
            "&cPlayer is not online!",
            "<red>Player is not online!"
    ),
    KEY_NOT_FOUND(
            "key-not-found",
            "&cKey &f'%s' &cnot found!",
            "<red>Key <gray>'<key>'</gray> not found!"
    ),
    SERVER_NOT_FOUND(
            "server-not-found",
            "&cServer not found!",
            "<red>Server not found!"
    ),
    WARP_NOT_FOUND(
            "warp-not-found",
            "&cWarp not found!",
            "<red>Warp not found!"
    ),
    CONNECTION_FAILED(
            "connection-failed",
            "&cConnection failed!",
            "<red>Connection failed!"
    );

    private final String key, defaultBukkit, defaultPaper;

    MessageKey(String key, String defaultBukkit, String defaultPaper) {
        this.key = key;
        this.defaultBukkit = defaultBukkit;
        this.defaultPaper = defaultPaper;
    }

    public String getKey() {
        return key;
    }

    public String getDefault(boolean paper) {
        return paper ? defaultPaper : defaultBukkit;
    }

    public String getDefaultBukkit() {
        return defaultBukkit;
    }

    public String getDefaultPaper() {
        return defaultPaper;
    }
}
