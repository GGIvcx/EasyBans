# EasyBans

Leichtgewichtiges Ban-Plugin mit Menü: Spieler dauerhaft oder temporär bannen, entbannen und gebannte Spieler verwalten.

Teil der **EasySystems**-Pluginreihe von Ivcx.

## Features

- Bans über die native Paper-Banliste (Profil-Bans), dauerhaft oder mit Ablaufzeit
- Ban-Menü (`/ban <Spieler>`): Kopf mit Status, Buttons zum permanenten oder temporären Bannen bzw. Entbannen
- Dauer-Menü mit Vorgaben (1 Stunde bis 30 Tage) und freier Eingabe im Chat (z. B. `1d12h`, `30m`, `2w`)
- Grund-Menü mit Vorgaben (Hacking, Beleidigung, Spam, Werbung, Griefing, Bugusing, Sonstiges) und freier Eingabe im Chat
- Liste aller gebannten Spieler (`/ban`) mit Seitenwechsel; Klick auf einen Eintrag öffnet die Verwaltung
- Kick-Nachricht für gebannte Spieler mit Grund, Aussteller und Ablaufzeit
- Abgelaufene Bans werden jede Minute automatisch entfernt
- Konfigurierbarer Chat-Präfix (MiniMessage)

## Voraussetzungen

- Paper 26.3
- Java 25
- Keine weiteren Plugins

## Installation

1. `EasyBans.jar` in den Ordner `plugins/` legen.
2. Server neu starten.
3. Bei Bedarf `plugins/EasyBans/config.yml` anpassen.

Hinweis: Die Permissions wurden umbenannt. Alte `easyban.*`-Nodes heißen jetzt `easysystems.bans.*` und müssen in deiner Rechteverwaltung angepasst werden.

## Befehle

| Befehl | Aliase | Beschreibung | Permission |
|--------|--------|--------------|------------|
| `/ban` | `/tban`, `/tempban` | Öffnet die Liste der gebannten Spieler | `easysystems.bans.use` |
| `/ban <Spieler>` | `/tban`, `/tempban` | Öffnet das Ban-Menü für den Spieler (Bannen oder Entbannen) | `easysystems.bans.use` |

## Permissions

| Permission | Standard | Beschreibung |
|------------|----------|--------------|
| `easysystems.bans.*` | op | Alle EasyBans-Funktionen |
| `easysystems.bans.use` | op | Menü öffnen und Spieler bannen |
| `easysystems.bans.unban` | op | Zeigt im Ban-Menü den Button zum Entbannen |
| `easysystems.bans.info` | op | Zeigt Ban-Details (Status, Grund, Aussteller, Ablaufzeit) in Liste und Ban-Menü |

`easysystems.bans.unban` und `easysystems.bans.info` wirken nur zusammen mit `easysystems.bans.use`, da `/ban` ohne diese Permission nicht ausgeführt werden kann.

## Konfiguration

`plugins/EasyBans/config.yml`:

```yaml
# Präfix für Chat-Rückmeldungen (MiniMessage-Format)
prefix: '<gold>EasyBans</gold> <dark_gray>┃</dark_gray> '
```

- `prefix`: Wird jeder Chat-Nachricht des Plugins vorangestellt. Das Format ist [MiniMessage](https://docs.advntr.dev/minimessage/format.html). Fehlt der Key, gilt der Standardwert.

## Bauen

```bash
JAVA_HOME=/pfad/zu/jdk-25 mvn clean package
```

Das Ergebnis liegt in `target/EasyBans.jar`.
