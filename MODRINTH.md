# EasyBans

Lightweight ban plugin with an inventory menu. Ban players permanently or temporarily, unban them and manage banned players, all from a GUI.

Bans are stored in the native Paper ban list (profile bans); there is no separate data file.

## Features

- Bans through the native Paper ban list (profile bans), permanent or with an expiry time
- Ban menu (`/ban <player>`): player head with status, buttons to ban permanently, ban temporarily or unban
- Duration menu with presets (1 hour to 30 days) and free input in chat (e.g. `1d12h`, `30m`, `2w`)
- Reason menu with presets (Hacking, Insult, Spam, Advertising, Griefing, Bug abuse, Other) and free input in chat
- List of all banned players (`/ban`) with paging; clicking an entry opens its management menu
- Banned players are kicked immediately; the kick and login message show reason, ban date, expiry and remaining time (the issuer is not shown to the player)
- Other online players with `easysystems.bans.use` are notified about new bans
- Expired bans are removed automatically every minute

## Commands

| Command | Description | Permission |
|---|---|---|
| `/ban` (aliases `/tban`, `/tempban`) | Open the list of banned players | `easysystems.bans.use` |
| `/ban <player>` | Open the ban menu for a player (ban or unban) | `easysystems.bans.use` |

## Permissions

| Permission | Default | Description |
|---|---|---|
| `easysystems.bans.*` | op | All EasyBans permissions |
| `easysystems.bans.use` | op | Open the menu and ban players |
| `easysystems.bans.unban` | op | Shows the unban button in the ban menu |
| `easysystems.bans.info` | op | Shows ban details (status, reason, issuer, expiry) in the list and ban menu |

`unban` and `info` only work together with `easysystems.bans.use`, since `/ban` cannot be run without it.

## Configuration

`plugins/EasyBans/config.yml`:

```yaml
prefix: '<gold>EasyBans</gold> <dark_gray>┃</dark_gray> '
```

`prefix` is shown before every chat message of the plugin, in [MiniMessage](https://docs.advntr.dev/minimessage/format.html) format.

## Requirements

- Paper 26.3 (`api-version: 26.3`); Spigot/Bukkit is not supported as the plugin uses the Paper API
- Java 25
- No other plugins required

## Installation

1. Put `EasyBans.jar` into your server's `plugins/` folder.
2. Restart the server.
3. Optionally adjust `plugins/EasyBans/config.yml`.

If upgrading from an older version: old `easyban.*` permissions are now `easysystems.bans.*` and must be adjusted.

## Part of EasySystems

EasyBans is part of the EasySystems plugin suite by Ivcx (EasyDeathCount, EasyHelp, EasyLogs, EasyMaintenance, EasyStats, EasyTeams, EasyTweaks, EasyVanish).

## Support

Source and issues: https://github.com/GGIvcx/EasyBans
