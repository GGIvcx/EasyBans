# EasyBans

> Leichtgewichtiges Ban-Plugin mit Menü.

![Paper](https://img.shields.io/badge/Paper-26.3-blue) ![Java](https://img.shields.io/badge/Java-25-orange)

Spieler dauerhaft oder temporär bannen, entbannen und gebannte Spieler verwalten, alles über ein Inventar-Menü. Die Bans liegen in der nativen Paper-Banliste, es gibt keine eigene Datendatei.

## Features

- Bans über die native Paper-Banliste (Profil-Bans), dauerhaft oder mit Ablaufzeit
- Ban-Menü (`/ban <Spieler>`): Kopf mit Status, Buttons zum permanenten oder temporären Bannen bzw. Entbannen
- Dauer-Menü mit Vorgaben (1 Stunde bis 30 Tage) und freier Eingabe im Chat (z. B. `1d12h`, `30m`, `2w`)
- Grund-Menü mit Vorgaben (Hacking, Beleidigung, Spam, Werbung, Griefing, Bugusing, Sonstiges) und freier Eingabe im Chat
- Liste aller gebannten Spieler (`/ban`) mit Seitenwechsel; Klick auf einen Eintrag öffnet die Verwaltung
- Gebannte Spieler werden sofort gekickt; Kick- und Login-Nachricht zeigen Grund, Ban-Datum, Ablaufzeit und Restdauer (der Aussteller wird dem Spieler nicht angezeigt)
- Andere Online-Spieler mit `easysystems.bans.use` werden über neue Bans informiert
- Abgelaufene Bans werden jede Minute automatisch entfernt

## Befehle

| Befehl | Beschreibung | Permission |
|--------|--------------|------------|
| `/ban` (Aliase `/tban`, `/tempban`) | Öffnet die Liste der gebannten Spieler | `easysystems.bans.use` |
| `/ban <Spieler>` | Öffnet das Ban-Menü für den Spieler (Bannen oder Entbannen) | `easysystems.bans.use` |

## Berechtigungen

| Permission | Standard | Beschreibung |
|------------|----------|--------------|
| `easysystems.bans.*` | op | Alle EasyBans-Funktionen |
| `easysystems.bans.use` | op | Menü öffnen und Spieler bannen |
| `easysystems.bans.unban` | op | Zeigt im Ban-Menü den Button zum Entbannen |
| `easysystems.bans.info` | op | Zeigt Ban-Details (Status, Grund, Aussteller, Ablaufzeit) in Liste und Ban-Menü |

`unban` und `info` wirken nur zusammen mit `easysystems.bans.use`, da `/ban` sonst nicht ausgeführt werden kann.

## Konfiguration

`plugins/EasyBans/config.yml`:

```yaml
# Präfix für Chat-Rückmeldungen (MiniMessage-Format)
prefix: '<gold>EasyBans</gold> <dark_gray>┃</dark_gray> '
```

| Key | Beschreibung |
|-----|--------------|
| `prefix` | Präfix vor jeder Chat-Nachricht des Plugins, Format: [MiniMessage](https://docs.advntr.dev/minimessage/format.html). Fehlt der Key, gilt der Standardwert. |

## Installation

1. `EasyBans.jar` in den Ordner `plugins/` legen.
2. Server neu starten.
3. Bei Bedarf `plugins/EasyBans/config.yml` anpassen.

Keine weiteren Plugins nötig.

> Hinweis: Alte `easyban.*`-Permissions heißen jetzt `easysystems.bans.*` und müssen in der Rechteverwaltung angepasst werden.

## Build

Voraussetzung: JDK 25 und Maven.

```bash
JAVA_HOME=<JDK 25> mvn clean package
```

Das Ergebnis liegt in `target/EasyBans.jar`.

---

Teil von **EasySystems** (Ivcx). Weitere Plugins: EasyDeathCount, EasyHelp, EasyLogs, EasyMaintenance, EasyStats, EasyTeams, EasyTweaks, EasyVanish.
