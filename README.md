# EasyBans

> Lightweight ban plugin with a menu.

![Paper](https://img.shields.io/badge/Paper-26.3-blue) ![Java](https://img.shields.io/badge/Java-25-orange)

Ban players permanently or temporarily, unban them and manage banned players, all through an inventory menu. The bans are stored in the native Paper ban list; there is no separate data file.

## Features

- Bans via the native Paper ban list (profile bans), permanent or with an expiry time
- Ban menu (`/ban <player>`): head showing the status, buttons to permanently or temporarily ban or unban
- Duration menu with presets (1 hour to 30 days) and free input in chat (e.g. `1d12h`, `30m`, `2w`)
- Reason menu with presets (Hacking, Insult, Spam, Advertising, Griefing, Bug abuse, Other) and free input in chat
- List of all banned players (`/ban`) with page switching; clicking an entry opens the management view
- Banned players are kicked immediately; the kick and login message show the reason, ban date, expiry time and remaining duration (the issuer is not shown to the player)
- Other online players with `easysystems.bans.use` are notified about new bans
- Expired bans are removed automatically every minute

## Commands

| Command | Description | Permission |
|---------|-------------|------------|
| `/ban` (aliases `/tban`, `/tempban`) | Opens the list of banned players | `easysystems.bans.use` |
| `/ban <player>` | Opens the ban menu for the player (ban or unban) | `easysystems.bans.use` |

## Permissions

| Permission | Default | Description |
|------------|---------|-------------|
| `easysystems.bans.*` | op | All EasyBans functions |
| `easysystems.bans.use` | op | Open the menu and ban players |
| `easysystems.bans.unban` | op | Shows the unban button in the ban menu |
| `easysystems.bans.info` | op | Shows ban details (status, reason, issuer, expiry time) in the list and the ban menu |

`unban` and `info` only work together with `easysystems.bans.use`, since `/ban` cannot be executed otherwise.

## Configuration

`plugins/EasyBans/config.yml`:

```yaml
prefix: '<gold>EasyBans</gold> <dark_gray>┃</dark_gray> '
```

| Key | Description |
|-----|-------------|
| `prefix` | Prefix before every chat message of the plugin, format: [MiniMessage](https://docs.advntr.dev/minimessage/format.html). If the key is missing, the default value applies. |

## Installation

1. Put `EasyBans.jar` into the `plugins/` folder.
2. Restart the server.
3. If needed, adjust `plugins/EasyBans/config.yml`.

No other plugins required.

> Note: Old `easyban.*` permissions are now called `easysystems.bans.*` and must be updated in your permission management.

## Build

Requirements: JDK 25 and Maven.

```bash
JAVA_HOME=<JDK 25> mvn clean package
```

The result is in `target/EasyBans.jar`.

---

Part of **EasySystems** (Ivcx). Other plugins: EasyDeathCount, EasyHelp, EasyLogs, EasyMaintenance, EasyStats, EasyTeams, EasyTweaks, EasyVanish.
