# PvP Styles (Fabric, Minecraft 1.21.11)

Taste **P** -> Menue -> Kategorie, Ding und Style waehlen -> **Anwenden**.
Die Mod schreibt ein Resource Pack nach `resourcepacks/pvpstyles_active`, aktiviert es ganz oben und laedt die Texturen neu.

## Bauen
1. Java 21 installieren.
2. In `gradle.properties` die Versionen von https://fabricmc.net/develop/ (MC 1.21.11) eintragen.
3. `gradle build` (oder `./gradlew build`, falls du den Wrapper aus der Fabric-Vorlage kopierst).
4. Fertige Mod: `build/libs/pvpstyles-1.0.0.jar` -> in `.minecraft/mods` zusammen mit der Fabric API.

## Eigene Texturpacks als Styles
Ordner anlegen: `.minecraft/config/pvpstyles/own/<Packname>/assets/minecraft/textures/...`
Alles, was darin zu einem Target passt (z.B. `entity/end_crystal/end_crystal.png`), taucht im Menue als Style auf.

## Neue Targets / Styles
- Targets: `Targets.java` (Texturpfade stehen dort).
- Farb-Styles: `Styles.java` (eine Zeile pro Style).
