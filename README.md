# Best Mod - Minecraft Fabric Mod

Dies ist die Dokumentation für das Minecraft-Mod-Projekt "Best Mod", entwickelt für die Minecraft Version 1.21.1 mit dem Fabric Loader.

## Projekt-Übersicht

*   **Minecraft Version:** 1.21.1
*   **Mod-ID:** `best_mod`
*   **Entwicklungsumgebung:** Java 21, Gradle
*   **Technologie:** Fabric API (Version 0.102.0+1.21.1)

## Hauptfeatures

### Items

*   **SoulDrinker (Seelentrinker):**
    *   Ein mächtiges Schwert auf Netherite-Basis.
    *   Sammelt "Kills" und "Ascensions" (Aufstiege) über Data Components.
    *   Besitzt ein komplexes Level-System mit verschiedenen Meilensteinen:
        *   Level 5: Schildbrecher
        *   Level 10: Immer kritische Treffer
        *   Level 20: Mace-Smash Mechanik
        *   Level 50: Seelenspaltung
        *   Level 100: Aufstieg (Ascend)
    *   Unterstützt verschiedene ascended Fähigkeiten wie Aura-Schaden, passive Effekte (Stärke, Regeneration, Resistenz) und mehr.
*   **Lemon (Zitrone):** Ein Nahrungsmittel mit moderaten Werten.
*   **Lemonade (Zitronenlimonade):** Ein Getränk, das starke Buffs verleiht (Regeneration, Resistenz, Geschwindigkeit, Stärke, Leuchten).
*   **Dmonski (Pocket Demon):** Ein Item, das dem Träger im Inventar permanent Eile (Haste) verleiht.

### Gameplay-Mechaniken

*   **AttackHandler:** Verarbeitet Angriffe mit dem Seelentrinker und steuert die Seelen-Sammel-Logik.
*   **DmonskiSummonHandler:** Spezielle Logik für das Beschwören/Interagieren mit dem "Dmonski".
*   **Rezepte:** Enthält benutzerdefinierte Rezepte für die Limonade und den Seelentrinker (inklusive Ascensions).

## Technische Details & Fixes

Während der Entwicklung wurden folgende wichtige Anpassungen für Minecraft 1.21.1 vorgenommen:

1.  **Attribut-System:** In Minecraft 1.21.1 wurde `EntityAttributes.ATTACK_DAMAGE` zu `EntityAttributes.GENERIC_ATTACK_DAMAGE` umbenannt. Die Mod wurde entsprechend aktualisiert.
2.  **Item Settings:** Die Methode `.fireResistant()` in `Item.Settings` wurde durch `.fireproof()` ersetzt (basierend auf den aktuellen Mappings).
3.  **Data Components:** Die Mod nutzt das neue Data Component System von 1.21 für die Speicherung von Item-Zuständen (Kills, Ascensions) anstelle von altem NBT.

## Installation & Entwicklung

Um das Projekt lokal zu bauen, wird das JDK 21 benötigt. Da der Gradle Wrapper (`gradlew`) aktuell im Root-Verzeichnis fehlt, sollte dieser bei Bedarf generiert oder Gradle lokal installiert werden.

### Befehle
*   Bauen: `gradle build`
*   Client starten: `gradle runClient`
