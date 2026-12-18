# PvP Styles 1.1.0 (Fabric / Minecraft 1.21.11)

## Änderungen in dieser Arbeitsversion
- Größeres, neu gestaltetes Auswahlmenü mit dunklem Navy-Layout, Akzentfarben, Kategorien, Item-Icons und separater Vorschaufläche.
- Bestehende PvP-Style-Auswahl und Anwenden-Funktionen bleiben erhalten.
- Eigene Textur-Styles werden weiterhin pro Target angeboten.
- Zusätzlich werden entpackte Resource-Packs aus `.minecraft/resourcepacks/` erkannt.
- ZIP-Resource-Packs aus `.minecraft/resourcepacks/` werden beim ersten Scan nach `config/pvpstyles/imported/` entpackt und ihre passenden Minecraft-Texturen werden als auswählbare Einzel-Styles angeboten.
- Eigene Packs können weiterhin in `config/pvpstyles/own/<Packname>/assets/minecraft/textures/` abgelegt werden.

## Öffnen
Im Spiel **P** drücken. Pack auswählen und anwenden. Die Mod erzeugt weiterhin `resourcepacks/pvpstyles_active` und lädt die Resource Packs neu.

## Noch nicht in dieser Arbeitsversion enthalten
Drop-Delay/Item-Schutz mit Q, Kill-/Death-Animationen, Custom Skies, Gegner-Totem-Counter und Hit-Color-Effekte sind noch nicht implementiert. Diese benötigen zusätzliche Client-Hooks bzw. Rendering- und Netzwerk-Logik; die sichtbaren Menüpunkte allein wären keine funktionierende Umsetzung.

## Build
Java 21 und Gradle werden benötigt: `gradle build`. Die fertige Datei liegt danach in `build/libs/`. In dieser Umgebung war kein Gradle-Programm und kein Netzwerkzugriff zum Nachladen der Build-Tools vorhanden; diese Version konnte daher hier nicht kompiliert oder im Spiel getestet werden.
