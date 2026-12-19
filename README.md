# Die drei Vermächtnisse – Minecraft Fabric Mod

**Neu dabei?** [Zum Spielerguide und zum Rennen um die schwarzen Flügel](SPIELERGUIDE.md)

Seit 1.12.0 heißt Best Mod **Die drei Vermächtnisse**. Die interne Mod-ID bleibt `best_mod`. Ersetze beim Update die bisherige JAR durch `die-drei-vermaechtnisse-1.14.0.jar`, damit nur eine Version geladen wird.

[Spielerguide](SPIELERGUIDE.md) · [Geschichte](STORY.md) · [Roadmap](ROADMAP.md)

> **Vor jedem Release die Mod-Version hochzählen!**
> Erhöhe `mod_version` in [gradle.properties](gradle.properties), bevor du die JAR baust.
> Für Fehlerkorrekturen zähle die letzte Stelle hoch (z. B. `1.4.0 → 1.4.1`).
> Für neue Features wie den Scheinriesen erhöhe die mittlere Stelle und setze die letzte auf null (z. B. `1.3.0 → 1.4.0`).
> Prüfe danach die Versionsnummer im JAR-Dateinamen unter `build/libs/`. Gradle übernimmt sie automatisch in `fabric.mod.json`.
> kopiere am Ende die gebaute JAR in build/libs/ nach \\192.168.178.1\fritz.nas\Dokumente\.

## Projekt-Übersicht

* Minecraft 26.4.1
* Mod-ID `best_mod`
* Java 25 und Gradle
* Fabric Loader 0.20.1 und Fabric API 0.170.0+26.4.1

## Hauptfeatures
### Kampagne ab 1.14.0

Beim ersten Schlaf beginnt der Traum. Nach dem Aufwachen wählt jeder Spieler seinen eigenen Pfad. Die Steintafel oder `/legacy` zeigt Mission, Prophezeiung, Ziel und Wettlauf. Tur Tur ermöglicht den Wechsel gegen einen Splitter des Vergessens. Der Zaubertisch dient als Altar für Echoscherbe und Netherstern.

Wer zuerst seine Waffe im Inventar hat, alle vier passenden Teile trägt und 1.000 Essenzen im Brustpanzer hat, bestimmt das Zeitalter. Blut verkürzt die Tage und bringt Vampire, Knochen bringt Beben und Knochenriesen. Schleichen und Rechtsklick mit der Tafel aktiviert Blutnebel oder Erdbeben mit zwölf Sekunden Abklingzeit. Das freie Gleichgewicht gewährt nach vier besuchten Pfeilern Regeneration.

Nach allen drei Abschlüssen öffnet Tur Tur den Weg zum Thron. Die erste Wahl zwischen Herrschaft und Widerstand gilt für die ganze Welt. Beide Enden sind solo spielbar.


### Scheinriese

Seit 1.13.0 erscheint Tur Tur in der Oberwelt zwischen **18 und 6 Uhr** bei Spielern in der Wüste. Alle fünf Sekunden sucht er eine freie Stelle unter offenem Himmel in 30 bis 60 Blöcken Entfernung. Seine Ankunft kündigen eine Nachricht und sein Ruf an. Bei Sonnenaufgang verabschiedet er sich in goldenen Partikeln.

Spieler im Umkreis von 150 Blöcken teilen sich die Begegnung. Weiter entfernte Gruppen können Tur Tur gleichzeitig treffen. Alte Spielstände brauchen keinen Neustart der Weltgenerierung.

Seit Version 1.5.0 trägt er einen breiten Strohhut und blaue Kleidung. Sein langer weißer Flechtbart schwingt beim Gehen mit.
Aus 64 Blöcken Entfernung wirkt er etwa 16 Blöcke groß. Je näher du kommst, desto kleiner erscheint er.
Bei höchstens vier Blöcken Abstand hat er normale Größe. Jeder Spieler sieht ihn aus seiner eigenen Perspektive.

Seit Version 1.6.0 erhalten alle Spieler im Umkreis von **8 Blöcken** Regeneration II, Sättigung II und Widerstand II. Die Aura wirkt alle 1,25 Sekunden. Sättigung wirkt sofort, die beiden anderen Effekte halten nach dem Verlassen der Aura noch bis zu 2,5 Sekunden an. Zuschauer sind ausgenommen.

Seit 1.12.0 ist Tur Tur unverwundbar. Das gilt auch für bereits vorhandene Scheinriesen.

#### Laterne des Wanderers

Sprich Tur Tur mit Rechtsklick an. Jeder Spieler erhält einmal eine goldene Laterne. Bei vollem Inventar kannst du nach dem Freiräumen eines Platzes erneut mit ihm sprechen. Für die Steintafel brauchst du einen weiteren Platz.

Mit Rechtsklick auf die Laterne rufst du Tur Tur einmal pro Nacht in jedem Biom der Oberwelt. Die Laterne bleibt erhalten und ist nicht craftbar. Der Besuch dauert fünf Spielminuten, auch über Sonnenaufgang hinaus. Ist er bereits in der Nähe, nennt die Laterne seine Koordinaten. Ein fehlgeschlagener Ruf verbraucht die Gelegenheit für diese Nacht nicht.

Zum Testen mit Cheats eignen sich `/time set night`, `/summon best_mod:scheinriese` und `/give @s best_mod:wanderer_lantern`.

### Seelentrinker – das Schwert

Der Seelentrinker ist ein unzerbrechliches Netheritschwert. Mit jedem besiegten Gegner sammelt es eine Seele. Je fünf Seelen erhöhen den Angriffsschaden um einen Punkt.

Die Waffenprüfung steht im [Spielerguide](SPIELERGUIDE.md).

#### Fähigkeiten und Aufstieg

| Seelen | Fähigkeit |
| ---: | --- |
| 5 | Schildbrecher |
| 10 | Jeder Treffer ist kritisch |
| 20 | Schmetterangriff wie mit dem Streitkolben |
| 30 | Passive Effekte |
| 40 | Feuerball |
| 50 | Seelenspaltung |
| 100 | Aufstieg möglich |

Für den **Aufstieg** legst du das Schwert in die Mitte der Werkbank und umgibst es mit acht Netheritbarren. Danach sammelst du erneut Seelen und schaltest weitere Fähigkeiten frei, darunter Widerstand ab 70, Stärke ab 80, Regeneration ab 90 und eine Schadensaura ab 100 neuen Seelen.

### Bluttrinker – der Speer

Der Bluttrinker ist ein unzerbrechlicher Netheritspeer. Jeder besiegte Gegner zählt als Blutopfer. Je fünf Blutopfer erhöhen den Angriffsschaden um einen Punkt.

Die Waffenprüfung steht im [Spielerguide](SPIELERGUIDE.md).

#### Fähigkeiten und Weihe

| Blutopfer | Fähigkeit |
| ---: | --- |
| 5 | Der Speer erhält Schärfe X. |
| 10 | Aderlass heilt dich pro Treffer um bis zu 2 Lebenspunkte. |
| 20 | Widerhaken belegt getroffene Gegner für 2 Sekunden mit Langsamkeit II. |
| 30 | Der Speer erhält Lunge V. |
| 40 | Jeder Speerstoß trifft kritisch und verursacht 50 % mehr Grundschaden. |
| 50 | Du erhältst dauerhaft Stärke II, solange du den Speer in der Haupthand hältst. |
| 75 | Schildbrecher deaktiviert den Schild eines blockenden Spielers für 5 Sekunden. |
| 100 | Du kannst den Speer weihen. |

Für die **Weihe** legst du den Speer in die Mitte der Werkbank und umgibst ihn mit acht Netheritbarren. Der Blutopferzähler und der Schadensbonus beginnen wieder bei null. Die freigeschalteten Fähigkeiten bleiben erhalten. Jede der ersten vier Weihen erhöht die maximale Heilung pro Treffer um einen Lebenspunkt auf bis zu 6 Lebenspunkte (3 Herzen).

### Rüstung der Verdammten

Alle vier Teile sind unzerbrechlich und haben die Schutzwerte von Netherit. Die Einzelboni gelten auch ohne vollständiges Set.

| Teil | Einzelbonus | Item-ID |
| --- | --- | --- |
| Krone | Wasseratmung und Immunität gegen Blindheit | `best_mod:damned_crown` |
| Brustpanzer | Zwei zusätzliche Herzen und Feuerresistenz | `best_mod:damned_chestplate` |
| Beinschutz | Schnelligkeit II und Sprungkraft II | `best_mod:damned_leggings` |
| Stiefel | Über Lava laufen und Fallschaden vermeiden | `best_mod:damned_boots` |

#### Die vier Schwestern der Elemente

Seit **1.11.2** erhält der Spieler mit dem letzten Treffer das Rüstungsteil direkt ins Inventar. Bei vollem Inventar erscheint es leuchtend an seiner Position. Die Koordinaten stehen im Chat. Ohne Spieler als Verursacher erscheint das Teil am Todesort der Schwester.

Seit **1.11.0** lässt sich die Rüstung nur noch bei den vier Hüterinnen erbeuten. Vorhandene Teile behalten ihre Werte und Seelen. Jede Schwester existiert nur einmal pro Spielstand und hinterlässt ihr Teil garantiert. Im Mehrspieler zählt der Sieg für die ganze Welt. Die Reihenfolge ist frei.

| Hüterin | Ort in der Oberwelt | Beute | Gefahren |
| --- | --- | --- | --- |
| Ignara | Basaltvulkan | Brustpanzer | Feuerbälle, Feuerring, Meteore und Blazes |
| Nerith | Versunkener Prismarintempel | Krone | Wasserspeere, Strudel, Ertrunkene und Dreizack |
| Aelyra | Wolkenfestung auf Höhe 245 | Stiefel | Windstöße, Tornados, Gewitter und Blitze |
| Terrana | Kristallheiligtum auf Höhe −32 | Beinschutz | Felsbrocken, Steinwände, Beben, Kristallstacheln und Steingolems |

Die Bauwerke entstehen nur in neu generierten Chunks, auch in älteren Welten. Die Suche beginnt etwa 1.500 bis 4.000 Blöcke vom Weltspawn entfernt und weicht bei Bedarf in unerforschtes Gebiet aus. Die Höhenangabe im Kompass ist vor der Entdeckung bei Vulkan und Tempel ein Richtwert.

**Kompass der Verdammten** – Lege einen Kompass in die Mitte der Werkbank und je eine Echoscherbe darüber, darunter, links und rechts. Die Nadel zeigt in der Oberwelt zuerst zur offenen Waffenprüfung und danach zum nächsten lebenden Hüter deines Pfades. Rechtsklick zeigt den Namen und die Koordinaten. Mit Schleichen und Rechtsklick wechselst du zwischen einzelnen Zielen und der automatischen Suche.

**Steintafel der Prophezeiung** – Nach der Pfadwahl erhältst du die Tafel. Tur Tur ersetzt sie. Rechtsklick öffnet das Menü, ein Rechtsklick auf Ritualblöcke aktiviert diese.

Die Schwestern warnen dich zuerst. Erst ein Angriff beginnt den Kampf. Jede hat 500 Lebenspunkte. Pro Treffer werden vor Rüstung höchstens 50 Punkte angerechnet. Bei 250 Lebenspunkten beginnt die zweite Phase. Jede gefallene Schwester erhöht den direkten Schaden der übrigen um 20 Prozent des Grundwerts und verkürzt ihre Angriffspausen. **Explosionen, Feuer und Blitze können die Umgebung zerstören.**

#### Das Zeitalter der Zerstörung

Gewinnt Seele den Wettlauf, beginnt ein Gewitter. Nachts erscheinen Verdammte Ritter und Seelenjäger. Dorfbewohner fliehen vor dem Träger des vollständigen Sets und Eisengolems greifen ihn an.

Mit Cheats erhältst du den Kompass über `/give @s best_mod:damned_compass` und die Tafel über `/give @s best_mod:prophecy`. Teste Kämpfe am besten in einer eigenen Welt, da die Schwestern nach dem Tod nicht wiederkehren.

#### Seelenbindung

Trage alle vier Teile, um pro besiegtem Gegner eine Seele zu sammeln. Der Brustpanzer speichert den Zähler und zeigt ihn im Tooltip an. Beim Ablegen bleibt der Fortschritt erhalten. Die Setboni sind nur mit dem vollständigen Set aktiv.

| Seelen | Neuer Setbonus |
| ---: | --- |
| 10 | Regeneration I und erste leuchtende Risse |
| 25 | Widerstand I |
| 50 | Insgesamt 7 zusätzliche Herzen inklusive Brustpanzer |
| 100 | Angreifer erleiden 4 Punkte Gegenschaden |
| 250 | Insgesamt 10 zusätzliche Herzen und Immunität gegen Gift und Wither |
| 500 | Insgesamt 15 zusätzliche Herzen. Ein tödlicher Treffer lässt dir ein halbes Herz. Danach muss sich der Brustpanzer fünf Spielminuten aufladen. Schaden, der Unverwundbarkeit umgeht, ist ausgenommen. |
| 1.000 | Insgesamt 20 zusätzliche Herzen und schwarze Elytra-Flügel. Drücke in der Luft die Sprungtaste zum Gleiten. Zwei schnelle Tastendrücke geben dir auch im Flug etwa zehn Blöcke Auftrieb ohne Abklingzeit. Blickrichtung und Flugtempo beeinflussen die Höhe. |

Die violetten Risse werden bei 100, 500 und 1.000 Seelen stärker. Mit dem **Seelentrinker** in der Haupthand erhältst du zwei Seelen pro Gegner. Überschüssige Heilung des **Bluttrinkers** füllt bis zu fünf zusätzliche Absorptionsherzen. **Dmonski** im Inventar verleiht zusätzlich Glück II und seine Partikel werden violett.

Mit Cheats kannst du die letzte Stufe direkt ausprobieren. Lege alle vier Teile an.

```mcfunction
/give @s best_mod:damned_crown
/give @s best_mod:damned_chestplate[best_mod:kills=1000]
/give @s best_mod:damned_leggings
/give @s best_mod:damned_boots
```

#### Verwandlung zum Seelenfürsten

Ab 1.000 Seelen löst das vollständige Set mit dem Seelentrinker im Inventar eine achtsekündige Verwandlung aus. Spieler im Umkreis von 32 Blöcken erleben die Verdunkelung und den Titel mit. Blitze sind rein optisch. Die abschließende Druckwelle stößt nicht verbündete Kreaturen weg.

Die abgeschlossene Verwandlung wird pro Spieler und Spielstand gespeichert. Runen und Flügelaura erscheinen wieder, sobald du das vollständige Set mit mindestens 1.000 Seelen und das Schwert wieder zusammen trägst. Zum Gleiten brauchst du das Schwert nicht.

### Bonecrusher

Besiege Kharum nach der Prüfung mit 64 Skeletten und vier Runen. Hole Bonecrusher mit der Tafel am Amboss ab.

Der unzerbrechliche Streitkolben gewinnt pro fünf Kills einen Punkt Angriffsschaden.

| Kills | Freischaltung |
| ---: | --- |
| 5 | Dichte X |
| 10 | Langsamkeit III für drei Sekunden beim Treffer |
| 20 | Schockwelle beim Schmetterangriff |
| 30 | Windstoß V |
| 40 | Jeder Treffer ist kritisch |
| 50 | Rechtsklick löst ein Erdbeben aus. Vier Sekunden Abklingzeit. |
| 75 | Durchbruch X (Breach) |
| 100 | Aufstieg zum Weltenbrecher |

Umgib den Bonecrusher in der Werkbank mit acht Netheritbarren. Jeder Aufstieg verbraucht 100 Kills, erhält Fähigkeiten und Schadensbonus und erhöht den Erdbebenschaden um zwei Punkte. Testbefehl `/give @s best_mod:bonecrusher[best_mod:kills=100]`.

### Alte Spielstände

Zitronenbäume, Beute, Rezepte, Limonade und Bomben sind pausiert. Alte Blöcke und Gegenstände behalten ihre IDs. Vorhandene Waffen und Rüstungen behalten ihre Zähler. Wähle nach dem ersten Schlaf deinen Pfad. Fremde Rüstung wandert ins Inventar, bei Platzmangel wird sie bis zum nächsten freien Platz verwahrt. Ein früher ausgelöstes Zeitalter der Zerstörung bleibt bestehen.

Für eine verlorene Rüstung siehe [Wiederherstellung](ROADMAP.md#spielregeln-im-ersten-kampagnenrelease).


## Installation & Entwicklung

Um das Projekt lokal zu bauen, wird das JDK 25 benötigt. Da der Gradle Wrapper (`gradlew`) aktuell im Root-Verzeichnis fehlt, sollte dieser bei Bedarf generiert oder Gradle lokal installiert werden.

### Befehle
*   Bauen: `gradle build`
*   Client starten: `gradle runClient`
*   Minecraft-Servertests mit `gradle runGameTest` prüfen unter anderem Tur Tur, Hüter, Beute, Ritualkämpfe, Siegbedingungen und beide Enden. Clientdarstellung, echte Verbindungsabbrüche und die Migration einer Welt aus 1.13 separat testen.
