# GoonerMachinesV1

Paper-Plugin für Minecraft **1.21.4** mit Java **21**.

## Funktionen

- Schnellere Hopper durch einen einstellbaren Transfer-Cooldown.
- Schnellere Vanilla-Crafter durch eine einstellbare Crafting-Dauer.
- Konfiguration über `plugins/GoonerMachinesV1/config.yml`.

## Installation auf einem Paper-Server

1. Lade die Datei `GoonerMachinesV1.jar` aus dem GitHub-Actions-Artefakt herunter (Anleitung unten).
2. Lege die JAR in den `plugins/`-Ordner deines Paper-Servers.
3. Starte den Server.
4. Passe bei Bedarf `plugins/GoonerMachinesV1/config.yml` an und starte neu.

## JAR automatisch mit GitHub bauen

Du musst lokal nichts kompilieren:

1. Erstelle auf GitHub ein neues Repository, z. B. `GoonerMachinesV1`.
2. Lade **alle Dateien und Ordner aus diesem Projekt** in das Repository hoch. Wichtig: Der Ordner `.github/workflows/` muss mit hochgeladen werden.
3. Committe die Dateien auf `main` oder `master`.
4. Öffne im GitHub-Repository den Tab **Actions**. Der Workflow „Build GoonerMachinesV1“ baut das Plugin automatisch.
5. Öffne den erfolgreichen Workflow-Lauf und lade unter **Artifacts** das ZIP `GoonerMachinesV1` herunter. Darin liegt `GoonerMachinesV1.jar`.

Bei jedem Push auf `main`/`master` wird erneut gebaut.

## Einstellungen

Nach dem ersten Serverstart wird diese Datei erstellt:

```yaml
hopper:
  cooldown-ticks: 1

autocrafter:
  crafting-ticks: 0
```

Kleinere Werte bedeuten schnelleres Verhalten. Sehr niedrige Hopper-Cooldowns können die Serverlast deutlich erhöhen.

## Lokal bauen (optional)

Voraussetzungen: Java 21 und Maven.

```bash
mvn clean package
```

Die JAR liegt danach in `target/GoonerMachinesV1.jar`.

## Versionen

- Minecraft/Paper API: 1.21.4
- Java: 21
- Maven
