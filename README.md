# 🛡️ AAtlas MobSpawnDisabler (formerly xAntiMobs)

**AAtlas MobSpawnDisabler** is a lightweight and customizable Minecraft plugin that allows players to toggle a personal zone where specific mobs are blocked from spawning.

## Features
- **Personal Toggle:** Players can toggle their anti-mob zone on or off.
- **Configurable Radius:** Set the protection radius around the player where mobs cannot spawn.
- **Customizable Mob List:** Define exactly which mobs are blocked.
- **World Blacklist:** Disable the plugin in specific worlds.
- **Database Support:** Choose between YAML or SQLite storage for player states.
- **PlaceholderAPI Integration:** Use `%xantimobs_enabled%` to display whether the feature is toggled on (`true`) or off (`false`).
- **Dynamic Command Registration:** Supports multiple custom aliases.

## Commands
- `/antimobs` or `/antimobs toggle` - Toggles the anti-mobs zone for the player.
- `/antimobs reload` - Reloads the configuration and language files.

## Permissions
- `antimobs.use` - Allows toggling the anti-mobs system (default: true).
- `antimobs.reload` - Allows reloading the config (default: op).

## Configuration
See the `config.yml` file for all configurable options, including the protection radius, storage type, blocked mobs list, and disabled worlds. Messages are fully customizable in the `lang/en_US.yml` file.
