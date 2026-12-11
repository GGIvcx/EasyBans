# EasyBans

Paper plugin for permanent/temporary player bans, managed through an inventory GUI (`/ban`). Uses the native Paper profile ban list.

## Build

```bash
JAVA_HOME=/home/jan/.jdks/temurin-25 mvn -q clean package
```

Default system java is 21 and cannot compile against paper-api 26.3, so always set JAVA_HOME. Output: `target/EasyBans.jar` (finalName `EasyBans`).

## Structure

Non-standard layout: `pom.xml`, `plugin.yml`, `config.yml` live at the folder root (resources dir is `.`), sources in `src/de/ivcx/easybans/` (`sourceDirectory` = `src`). `bin/` and `target/` are build/IDE output.

- `TempBanPlugin` - main class; saveDefaultConfig, `Msg.load(prefix)`, registers command, listeners, and a 60 s task calling `BanManager.checkExpiredBans()`.
- `BanCommand` - `/ban [player]` (aliases tban, tempban), tab completion of online players.
- `BanManager` - wraps `Bukkit.getBanList(BanListType.PROFILE)`: ban, unban, isBanned, ban info component, expiry check. No own data file.
- `BanGui` - InventoryHolder + Listener; screens LIST, MAIN, DURATION, REASON. Click dispatch: `onClick` checks holder instanceof `BanGui`, cancels, then switches on `screen` and then on the clicked slot. Free-text input (custom duration/reason) via `AsyncChatEvent`, "cancel" cancels.
- `LoginListener` - `AsyncPlayerPreLoginEvent` at HIGHEST, disallows banned players with the ban info component.
- `TimeUtil` - duration parsing (`1d12h30m`, units s/m/h/d/w, max 10 years) and formatting.
- `Msg` - MiniMessage helper: cached config prefix, `send`/`ok`/`err` (ok/err add sounds), `c(mm, resolvers...)`.
- `config.yml` - only key `prefix`. `plugin.yml` - command `ban`, permissions.

## Conventions

- Paper API 26.3 + Adventure/MiniMessage only. No legacy `ChatColor`, no `§`. This plugin has no exceptions.
- User input (player names, reasons) always via `Placeholder.unparsed`, never concatenated into MiniMessage strings.
- Default texts English (changed 2026-12-11 for the Modrinth release); README.md stays German, MODRINTH.md English.
- Permissions: `easysystems.bans.<action>` (use, unban, info) plus `easysystems.bans.*` with children. `use` is checked in `BanCommand` and `BanGui` (ban buttons, screens, staff broadcast); `unban` gates the unban button in `BanGui`; `info` gates ban details in the list and head lore. `unban`/`info` are only reachable with `use`. Old `easyban.*` nodes are obsolete.
- Config keys: lowercase kebab-case; chat prefix from config `prefix`, applied through `Msg`.
- Part of the EasySystems suite (siblings: EasyBans, EasyTeams, EasyHelp, EasyDeathCount, EasyTweaks, EasyVanish) - keep structure, texts and design consistent across all of them.

## Dokumentation aktuell halten

Bei jeder Änderung an diesem Plugin (Befehle, Permissions, Config-Keys, Features, Abhängigkeiten, Beschreibung) im selben Commit auch anpassen:
- die `README.md` dieses Plugins
- die Übersichts-README im EasySystems-Repo (`../README.md`, GitHub: GGIvcx/EasySystems): Plugin-Tabelle, Konventionen, Build-Schleife, soweit betroffen. Das Übersichts-Repo wird separat committet und gepusht.

## Design language

Identisch in allen EasySystems-Plugins – bei Änderungen überall anpassen.

Root: /run/media/jan/Massenspeicher A/Jan/Development/workspace spigot/EasySystems
Author: Ivcx. Target: Paper API 26.3 (paper-api 26.3.build.237-stable), Adventure + MiniMessage.

### 1. Text-API
- ALLE Ausgaben über Adventure/MiniMessage (`MiniMessage.miniMessage().deserialize(...)`).
- Kein `§`, kein `ChatColor` (weder org.bukkit noch net.md_5), kein `LegacyComponentSerializer`, kein `translateAlternateColorCodes`.
- Spielernamen/Nutzereingaben NIE roh in MiniMessage-Strings einsetzen: `Placeholder.unparsed("name", value)` bzw. TagResolver verwenden.
- Deprecated Bukkit-String-APIs ersetzen durch Component-Varianten (sendMessage(Component), Bukkit.createInventory(holder, size, Component), meta.displayName/lore, AsyncChatEvent statt AsyncPlayerChatEvent, player.sendActionBar(Component), ...).

### 2. Chat
- Präfix: `<gold>{PluginName}</gold> <dark_gray>┃</dark_gray> ` (PluginName = z.B. EasyBans, EasyTeams, EasyHelp, Vanish).
- Farben (Rollen):
  - Fließtext: `<gray>`
  - Werte, Spielernamen, Zahlen, Befehle: `<yellow>`
  - Erfolg: `<green>` (ganze Nachricht nach Präfix)
  - Fehler: `<red>` (ganze Nachricht nach Präfix)
  - Hervorhebung/Überschrift: `<gold>`
  - Trenner/Klammern: `<dark_gray>`
- Jede Chatnachricht an Spieler beginnt mit dem Präfix (Ausnahme: mehrzeilige Blöcke wie Hilfe/Info → nur Header).
- Header/Footer mehrzeiliger Blöcke:
  - Header: `<dark_gray><st>        </st></dark_gray> <gold>Titel</gold> <dark_gray><st>        </st></dark_gray>`
  - Footer: `<dark_gray><st>                              </st></dark_gray>`
  - Zeilen: `<dark_gray>»</dark_gray> <gray>Label: <yellow>Wert`
- Klickbare Buttons in Chat: `<dark_gray>[</dark_gray><green>Accept</green><dark_gray>]</dark_gray>` mit `<hover:show_text:...>` / `<click:run_command:...>`.
- Standardtexte (English, with period):
  - Nur Spieler: `<red>This command is for players only.`
  - Keine Rechte: `<red>You don't have permission to do that.`
  - Verwendung: `<red>Usage: <yellow>/command <argument>`
  - Spieler nicht gefunden: `<red>Player <yellow><name></yellow> was not found.`
  - Chat-Eingabe-Prompt: `<gray>Enter <...> in chat. <dark_gray>(</dark_gray><yellow>cancel</yellow><dark_gray>)</dark_gray>`
  - Abbruch: `<gray>Input cancelled.`
- Actionbar/Titel: gleiche Farbrollen, kein Präfix.
- Sprache: Default texts English (changed 2026-12-11 for the Modrinth release); README.md stays German, MODRINTH.md English. Gilt auch für Konsolen-Logs und Command-Descriptions in plugin.yml.

### 3. Sounds (Player#playSound, Volume 1f, Pitch 1f)
- Erfolg: `Sound.ENTITY_EXPERIENCE_ORB_PICKUP`
- Fehler (Rechte, falsche Verwendung, nicht gefunden): `Sound.ENTITY_VILLAGER_NO`
- GUI-Klick auf aktives Item: `Sound.UI_BUTTON_CLICK`
- Nicht bei jeder Info-Zeile, nur bei Ergebnis einer Aktion.

### 4. GUI
- Titel: `<dark_gray>Titel` (z.B. `<dark_gray>Banned players <gray>(1/2)`).
- Füller: `GRAY_STAINED_GLASS_PANE`, displayName `Component.empty()`, alle leeren Slots.
- Item-Namen: Rollenfarbe (gold = Hauptobjekt/Spieler, green = bestätigen/positiv, red = destruktiv, yellow = Option/Navigation, aqua = Sonderfunktion), immer `decoration(ITALIC, false)` (bzw. `<!italic>` in MiniMessage).
- Lore: `<gray>`, Werte `<yellow>`, nicht kursiv. Klick-Hinweis als letzte Lore-Zeile: `<dark_gray>» <yellow>Click to …`.
- Navigation (unterste Reihe):
  - Vorherige Seite: `ARROW`, `<yellow>Previous page`, Slot = erster Slot der letzten Reihe (bei 54: 45)
  - Nächste Seite: `ARROW`, `<yellow>Next page`, letzter Slot (bei 54: 53)
  - Zurück: `ARROW`, `<yellow>Back`, Mitte der letzten Reihe (bei 54: 49)
  - Schließen: `BARRIER`, `<red>Close`, Mitte der letzten Reihe (wenn kein Zurück)
- Bestätigungsdialog: `LIME_WOOL` `<green>Confirm`, `RED_WOOL` `<red>Cancel`.
- Leerzustand: `BARRIER` `<red>No entries` (passend formuliert) mittig.
- Klicks/Drags in Plugin-GUIs immer canceln; UI_BUTTON_CLICK bei Klick auf aktives Item.

### 5. plugin.yml
- 2 Spaces Einrückung, Reihenfolge: name, version, main, api-version, author, description, prefix, website (falls vorhanden), depend/softdepend, commands, permissions.
- `name` = Ordnername (EasyBans, EasyTeams, EasyHelp, EasyDeathCount, EasyTweaks, Vanish).
- `version: '${project.version}'` mit Maven resource filtering (falls nicht vorhanden: einrichten).
- `api-version: '26.3'`, `author: Ivcx`, `description:` English sentence, `prefix:` = name.
- Commands: English `description`, `usage` in der Form `/<command> <argument>`.
- Alle Permissions in plugin.yml deklarieren, with English description und default.

### 6. Permissions
- Schema: `easysystems.<plugin>.<aktion>` lowercase, plugin = bans | teams | help | deathcount | tweaks | vanish.
- Pro Plugin zusätzlich `easysystems.<plugin>.*` mit children.

### 7. Konfigurierbarer Präfix
- Jedes Plugin mit Chat-Rückmeldungen hat eine `config.yml` (in src/main/resources bzw. neben plugin.yml bei Non-Standard-Layout, per saveDefaultConfig) mit dem Top-Level-Key:
  `prefix: '<gold>{PluginName}</gold> <dark_gray>┃</dark_gray> '`
  inkl. englischem Kommentar darüber: `# Prefix for chat feedback (MiniMessage format)`.
- Der Präfix wird beim Enable (und ggf. Reload) gelesen und von der Msg-Hilfsklasse verwendet. Fehlt der Key → Default.
- Config-Keys generell: lowercase kebab-case auf oberster Ebene, englische Kommentare.

### 8. Plugin-Liste
EasyBans, EasyTeams, EasyHelp, EasyDeathCount, EasyTweaks, EasyVanish (vorher "Vanish"). Permission-Kürzel: bans, teams, help, deathcount, tweaks, vanish.
