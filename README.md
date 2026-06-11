# 🛡️ AAtlas MobSpawnDisabler

![Version](https://img.shields.io/badge/version-1.1.0-green.svg)
![Platform](https://img.shields.io/badge/platform-Paper%20/%20Spigot-gold.svg)
![Java](https://img.shields.io/badge/java-21%2B-orange.svg)

**AAtlas MobSpawnDisabler** (formerly xAntiMobs) is a lightweight and customizable Minecraft plugin that empowers players to create a personal "protection zone" where specific mobs are blocked from spawning. This is ideal for players who want to secure their bases or builds from mob interference.

---

## ✨ Features

- **Personal Toggle**: Players can easily enable or disable their own anti-mob zone via commands or GUI.
- **Configurable Radius**: Define a specific protection radius around the player to block mob spawning.
- **Customizable Mob Blacklist**: Server owners can define exactly which entity types are blocked from spawning in these zones.
- **World Management**: Fully configurable world blacklist to disable the feature in specific dimensions.
- **Multiple Storage Backends**: Supports YAML, SQLite, and MySQL for persistent player data storage.
- **Sleek Admin Interface**: Manage the blocked mob list in-game through an interactive GUI.
- **PlaceholderAPI Integration**: Display a player's protection status in TAB or scoreboards.

---

## 🎮 Commands & Permissions

| Command | Description | Permission Node | Default |
| :--- | :--- | :--- | :--- |
| `/antimobs` | Toggle your personal protection zone | `aatlas.antimobs.use` | `true` |
| `/antimobs menu` | Open the personal status menu | `aatlas.antimobs.use` | `true` |
| `/antimobs admin` | Open the admin mob-blacklist editor | `aatlas.antimobs.admin` | `op` |
| `/antimobs reload` | Reload the plugin configuration | `aatlas.antimobs.reload` | `op` |

---

## 🔑 Permissions Reference

### Core Permissions
*   `aatlas.antimobs.use`: Allows players to toggle their anti-mob zone.
*   `aatlas.antimobs.admin`: Grants access to the admin GUI and blacklist management.
*   `aatlas.antimobs.reload`: Allows reloading the plugin configuration.

---

## 📊 Placeholders

If **PlaceholderAPI** is installed, you can use:
- `%aatlas_antimobs_enabled%`: Shows whether the player's zone is currently active (`true`/`false`).

---

## 🛠️ Installation

1. Download the latest `.jar` file.
2. Place it in your server's `plugins` folder.
3. Restart the server.
4. Configure the blocked mobs and radius in `plugins/AAtlas-MobSpawnDisabler/config.yml`.
