# Changelog

## [1.4.1] - 2026-12-30 (unreleased)

### Added
- **API documentation**: Added Javadoc and a documentation link to the README. No plugin functionality changed.

## [1.4.0] - 2026-12-28

### Added
- **Warp provider API**: Added a separate API module for registering a provider that checks warp existence and player permissions.
- **Warp fallbacks**: Return players to their source server and location when a warp check fails.

### Changed
- Centralized Bukkit message defaults and improved plugin-message handling.
- Compare server names case-insensitively and delay plugin-message sends asynchronously.
- Refactored command handling, codecs, and platform-specific plugin classes.

### Fixed
- Compare server names case-insensitively.

## [1.3.0] - 2026-08-09

### Added
- **BungeeCord support**: Added a BungeeCord proxy module for forwarding warp requests and switching players between servers.
- **Warp other command**: Added `/proxiedwarpother` to trigger a warp for another online player.
- **Tab completion**: Added context-aware suggestions for players, servers, aliases, and warps.
- **Connection feedback**: Added configurable messages for missing players or servers and failed connections.

### Changed
- Refactored the Bukkit/Paper/Spigot command and plugin-message handling into shared components.
- Added a dedicated plugin-message channel for status and error messages.
- Improved proxy-side error handling and player connection handling.

## [1.2.0] - 2026-08-01

### Added
- **Whitelist System**: Optional whitelists for servers (`whitelisted-servers`) and warps (`whitelisted-warps`).
- **Warp Aliases**: Allows defining aliases in the configuration (e.g., `/proxiedwarp spawn` instead of `/proxiedwarp lobby spawn`).

### Changed
- Refactored the plugin architecture for better maintainability and extensibility.
