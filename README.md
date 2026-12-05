# Wyrmborn – Spiele als Drache (NeoForge 1.21.1)

Eigene Drachenspezies: Alterstufen, echter Flug (nicht Elytra), eigenes Spielermodell mit frei wählbaren
Farben, Idle-/Flug-/Start-Animationen.

## Bauen
Cloud-Build über GitHub (wie bei der Flügel-Mod): Inhalt dieses Ordners in ein GitHub-Repository hochladen
(inkl. `.github/workflows/build.yml`), Reiter *Actions → Mod bauen → Run workflow*, danach unter *Artifacts*
die `.jar` herunterladen und in den `mods`-Ordner legen (NeoForge 1.21.1, Java 21).

Lokal: JDK 21 + Gradle 8.10, dann `gradle build` (Jar in `build/libs`) oder `gradle runClient`.
Falls `neo_version=21.1.+` in `gradle.properties` Probleme macht: feste Version eintragen
(Liste: projects.neoforged.net/neoforged/neoforge).

## Drache werden
- **Drachenherz** (Rezept: 4 Glühstaub, 4 Goldbarren, 1 Enderauge – oder Kreativ-Tab „Wyrmborn"): Rechtsklick = Drache.
- Danach schaltet **G** jederzeit zwischen Mensch und Drache um.
- Befehle (OP): `/wyrmborn become`, `/wyrmborn human`, `/wyrmborn stage <hatchling|juvenile|adult|elder>`, `/wyrmborn age <ticks>`

## Alter
Schlüpfling (klein, kann noch nicht fliegen) → Jungdrache → Drache → Urdrache. Das Alter zählt nur in Drachenform.
Größe, Leben, Schaden und Flugtempo wachsen mit. Schwellen/Tempo: Config `wyrmborn-common.toml`
(`juvenileAgeTicks`, `adultAgeTicks`, `elderAgeTicks`, `ageSpeed`, `flightSpeedMultiplier`).

## Flug
| Eingabe | Wirkung |
|---|---|
| Leertaste doppelt tippen oder **V** | Abheben (Start-Animation) / Flug ein-aus |
| Maus | Flugrichtung |
| W / S | vorwärts / langsam rückwärts |
| A / D | seitlich |
| Leertaste / Shift | steigen / sinken |
| Sprinten (Strg) + W | Turbo |
| nichts drücken | der Drache bremst sanft ab und **schwebt** |

Landen beendet den Flug automatisch. Kein Fallschaden als Drache.

## Aussehen
**K** öffnet den Drachen-Editor: Körper, Bauch, Flügelhaut und Augen per RGB-Regler, dazu 8 Farbvorlagen
und Live-Vorschau. Andere Spieler sehen die Farben ebenfalls.
