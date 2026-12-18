# PvP Styles 1.2.0 (Fabric / Minecraft 1.21.11)

Taste **P** im Spiel, um das größere PvP-Styles-Menü zu öffnen.

## Texture Packs
- Die Mod erkennt entpackte Resource Packs in `.minecraft/resourcepacks/`.
- ZIP-Resource-Packs in `.minecraft/resourcepacks/` werden beim Scan nach `.minecraft/config/pvpstyles/imported/` importiert.
- Eigene Packs können auch in `.minecraft/config/pvpstyles/own/<Packname>/assets/minecraft/textures/` liegen.
- Angezeigt wird der tatsächliche Packname. Die gewählte Textur wird in das von der Mod verwaltete Resource Pack `resourcepacks/pvpstyles_active` übernommen.
- Die ausgewählte Textur ist damit auch in Hotbar, Inventar und Spiel sichtbar, sofern das Resource Pack die jeweilige Minecraft-Textur enthält.

## Build
Java 21 und Gradle werden benötigt: `gradle build`. Die fertige Datei liegt danach in `build/libs/`.

## Noch nicht implementiert
Die folgenden gewünschten Funktionen sind in dieser Quellversion noch nicht enthalten und werden nicht nur als funktionslose Menüpunkte vorgetäuscht:
- Q-Drop-Verzögerung und Inventar-Auswahl für gesperrte Items
- Kill-/Todesanimationen
- Custom Skies mit eigenem Auswahlmenü
- Gegner-Totem-Counter
- konfigurierbare Hit-Colors

Diese Funktionen benötigen zusätzliche Eingriffe in Client-Spielabläufe, Rendering und teilweise Netzwerk-/Entity-Updates. Sie müssen separat implementiert und anschließend in Minecraft getestet werden.
