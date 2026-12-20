# Die drei Vermächtnisse · 1.17.0

**Neu dabei?** Der [Spielerguide](SPIELERGUIDE.md) führt vom ersten Traum bis zum Thron. Die [Geschichte](STORY.md) erzählt von Tur Turs Rolle an der Brücke. Die [Roadmap](ROADMAP.md) hält die Entwicklung der Kampagne fest.

## Installation

Minecraft Java 26.4.1 · Java 25 · Fabric Loader 0.20.1 · Fabric API 0.170.0+26.4.1

Ab 1.15.0 lautet die Mod-ID `the_three_legacies`. Installiere `the_three_legacies-1.17.0.jar` auf Client und Server und entferne die frühere JAR. Welten aus 1.15.0 verwenden bereits dieselbe Mod-ID. Für Testwelten vor 1.15.0 gibt es keine Migration.

## Kampagne und Fortschritt

Nach dem ersten Schlaf wählst du **Seele**, **Blut**, **Knochen** oder **Freiheit**. Eine geschlossene Auswahl lässt sich mit `/legacy` erneut öffnen. Die drei Waffenpfade geben dir nach der Bestätigung eine Steintafel. Ist das Inventar voll oder die Tafel verloren, sprich mit Tur Tur ohne Splitter. Ein Rechtsklick mit der Tafel oder `/legacy` öffnet Auftrag, Prophezeiung und Wettlauf.

| Zähler | Wo er gespeichert ist | Wofür er zählt |
| --- | --- | --- |
| Jagd und Waffenprüfung | Je Spieler und Pfad in dieser Welt | Schaltet das Ritual und einmalig die persönliche Waffenabholung frei |
| Waffenkills und Aufstiege | Auf der jeweiligen Waffe | Bestimmen Schadensbonus und Fähigkeiten |
| Essenzen | Auf dem Brustpanzer | Schalten Setboni frei und zählen für den Sieg |

**Der erste Sieg** erfordert gleichzeitig den aktiven Pfad, alle vier passenden Rüstungsteile am Körper, mindestens 1.000 Essenzen im Brustpanzer und die zugehörige Waffe im Inventar. Die Herkunft der Ausrüstung spielt keine Rolle. Weder der persönliche Missionsabschluss noch ein Aufstieg sind dafür erforderlich. Der Server prüft alle zehn Ticks. Der erste Abschluss ruft die Versammlung ein. Der Rennsieg bleibt auch bei einem späteren Machtwechsel gespeichert.

**Essenzen sammeln.** Trage das vollständige Set. Ein dir zugerechneter Kill bringt eine Essenz, mit der passenden Waffe in der Haupthand zwei. Die Rüstung zählt unabhängig von der Zielgruppe der Waffenprüfung. Die Essenzen wechseln mit dem Brustpanzer den Besitzer.

**Mehrspieler und Tod.** Mehrere Spieler dürfen denselben Pfad wählen. Die Tafel zeigt für jeden Pfad, wie viele Hüter gefallen sind und ob ihn schon jemand vollendet hat. Sie zeigt keine Liste der persönlichen Entscheidungen. Ausrüstung anderer Pfade lässt sich transportieren und handeln. Nutzen kannst du sie erst auf ihrem Pfad. Die persönliche Wahl und der Missionsstand bleiben beim Tod erhalten. Für die Ausrüstung gelten die Inventarregeln der Welt.

### Waffenprüfungen

Die drei Grundwaffen haben kein Werkbankrezept. Die Steintafel zählt deine Siege bei aktivem Pfad. Klicke in der Oberwelt mit der Tafel in der Haupthand auf die folgenden Stellen.

| Pfad | Jagd | Ort und Ritual | Persönlicher Gegner | Waffe |
| --- | --- | --- | --- | --- |
| Seele | 50 Untote | Flüsternde Krypta · vier Blöcke Seelenerde, dann der Altar aus gemeißeltem Tiefenschiefer | Mordain | Seelentrinker |
| Blut | 30 feindliche Monster | Kelch des Blutmonds · Kessel bei Nacht und Vollmond | Seraphina | Bluttrinker |
| Knochen | 64 Skelette | Amboss des Titanen · vier gemeißelte Tuffsteine, dann der Amboss | Kharum | Bonecrusher |

Die vier Siegel liegen jeweils vier Blöcke in den Haupthimmelsrichtungen von der Mitte entfernt. Bei Blut entfällt dieser Schritt. Für Seraphinas Beschwörung zählt der normale Mondzyklus. Nur der Beschwörer auf dem passenden Pfad kann seinem Prüfungsgegner regulär Schaden zufügen. Nach dem eigenen Sieg mit einem freien Inventarplatz **erneut die Mitte mit der Tafel anklicken**. Die Abholung ist auch nach Ende der Vollmondnacht möglich.

### Kompass und Zufluchten

**Kompass der Verdammten** – Lege einen Kompass in die Mitte der Werkbank und je eine Echoscherbe darüber, darunter, links und rechts. Im Automatikmodus zeigt die Nadel in der Oberwelt zuerst zur offenen Waffenprüfung und danach zum nächsten lebenden Hüter deines Pfades. Rechtsklick zeigt den Namen und die Koordinaten. Mit Schleichen und Rechtsklick wechselst du zwischen einzelnen Zielen und der automatischen Suche.

Die Suche beginnt bei Waffenprüfungen etwa 500 bis 1.250 Blöcke vom Weltspawn entfernt, bei Hütern und Thron etwa 1.500 bis 4.000 Blöcke. Der Suchradius kann wachsen. Bauwerke entstehen nur in neu generierten Chunks der Oberwelt. Die Höhe mancher Oberflächenziele steht erst nach der Erzeugung fest. Bei Freiheit zeigt der Kompass nach dem Gespräch mit Tur Tur die noch offenen Zufluchten. In älteren Welten mit bereits entschiedenem Rennen gilt: Sobald alle drei Waffenpfade vollendet und deine eigenen Ziele abgearbeitet sind, kann die Nadel zum Thron weisen.

**Jeder der zwölf Hüter** erscheint einmal pro Welt und bewacht genau ein Unikat. Die Reihenfolge ist frei. Die Waffenprüfung ist keine Voraussetzung. Die Hüter warnen zunächst und kämpfen nach dem ersten Angriff. Jeder hat 500 Lebenspunkte. Reguläre Treffer zählen vor Rüstung mit höchstens 50 Schadenspunkten. Bei 250 Lebenspunkten beginnt die zweite Phase. Jeder bereits gefallene Hüter desselben Pfades erhöht den Grundschaden bestimmter Angriffe um 20 % und verkürzt den Abstand zwischen den regulären Zauberangriffen um drei Ticks. **Explosionen, Feuer und Blitze können die Umgebung zerstören.**

| Pfad und Set | Brustpanzer | Krone | Stiefel | Beinschutz |
| --- | --- | --- | --- | --- |
| Seele · Verdammte | Ignara | Nerith | Aelyra | Terrana |
| Blut · Blutmond | Aurelius | Lumina | Cassian | Seraphiel |
| Knochen · Weltenbrecher | Thorgrim | Astralis | Chronos | Ymirion |

Der [Spielerguide](SPIELERGUIDE.md#die-zwölf-hüter) nennt Orte und Gefahren aller zwölf Hüter. Wer den letzten Treffer landet, erhält das Rüstungsteil direkt ins Inventar. Bei vollem Inventar erscheint das Teil leuchtend an der Position des Siegers. Die Koordinaten stehen im Chat. Ohne Spieler als Verursacher erscheint das Teil am Todesort.

### Tur Tur und der Pfadwechsel

Tur Tur erscheint in der Oberwelt zwischen **18 und 6 Uhr Spielzeit** bei Spielern in der Wüste. Alle fünf Sekunden sucht er eine freie Stelle unter offenem Himmel in 30 bis 60 Blöcken Entfernung. Seine Ankunft kündigen eine Nachricht und sein Ruf an. Bei Sonnenaufgang verabschiedet er sich in goldenen Partikeln.

Ist Tur Tur horizontal höchstens 150 Blöcke entfernt, erscheint kein zweiter bei dir. Weiter entfernte Gruppen können Tur Tur gleichzeitig treffen.

Er trägt einen breiten Strohhut und blaue Kleidung. Sein langer weißer Flechtbart schwingt beim Gehen mit.
Aus 64 Blöcken Entfernung wirkt er etwa 16 Blöcke groß. Je näher du kommst, desto kleiner erscheint er.
Bei höchstens vier Blöcken Abstand hat er normale Größe. Jeder Spieler sieht ihn aus seiner eigenen Perspektive.

Alle lebenden Spieler im Umkreis von **8 Blöcken** erhalten Regeneration II, Sättigung II und Widerstand II. Die Aura wirkt alle 1,25 Sekunden. Sättigung wirkt sofort, die beiden anderen Effekte halten nach dem Verlassen der Aura noch bis zu 2,5 Sekunden an. Zuschauer sind ausgenommen.

Tur Tur ist unverwundbar.

#### Laterne des Wanderers

Sprich Tur Tur mit Rechtsklick an. Jeder Spieler erhält einmal eine goldene Laterne. Bei vollem Inventar kannst du nach dem Freiräumen eines Platzes erneut mit ihm sprechen. Für die Steintafel brauchst du einen weiteren Platz.

Mit Rechtsklick auf die Laterne rufst du Tur Tur einmal pro Nacht in jedem Biom der Oberwelt. Die Laterne bleibt erhalten und ist nicht craftbar. Der Besuch dauert fünf Spielminuten, auch über Sonnenaufgang hinaus. Ist er bereits in der Nähe, nennt die Laterne seine Koordinaten. Ein fehlgeschlagener Ruf verbraucht die Gelegenheit für diese Nacht nicht.

Zum Testen mit Cheats eignen sich `/time set night`, `/summon the_three_legacies:scheinriese` und `/give @s the_three_legacies:wanderer_lantern`.

#### Splitter des Vergessens

1. Halte eine Echoscherbe in der Haupthand und einen Netherstern in der Zweithand. Lass einen Inventarplatz frei und klicke mit rechts auf einen Zaubertisch.
2. Halte den Splitter in einer Hand und sprich Tur Tur an. Bleib bis zur Bestätigung höchstens sechs Blöcke entfernt. Schaffe Platz für abzulegende Rüstung.
3. Wähle einen anderen Pfad und bestätige. Nur ein erfolgreicher Wechsel verbraucht einen Splitter. Das gilt auch für Wechsel zu und von Freiheit. Der bisherige Fortschritt bleibt erhalten.

### Zeitalter, Freiheit und Finale

| Krönung | Wirkung in der Oberwelt |
| --- | --- |
| Seele · Zeitalter der Zerstörung | Gewitter zum Auftakt. Nachts können Verdammte Ritter und Seelenjäger erscheinen. Dorfbewohner fliehen vor dem Träger des vollständigen Seelensets, Eisengolems greifen ihn an. |
| Blut · Ewige Nacht | Der Tag läuft bei aktiver Weltuhr etwa doppelt so schnell. Vampire können jede Nacht erscheinen. Jede dritte Nacht ist Blutmond mit erhöhter Chance. |
| Knochen · Zeitalter der Titanen | Knochenriesen können auch tagsüber erscheinen. Etwa alle 90 Sekunden erschüttert ein Beben Spieler am Boden. |

**Freiheit.** Sprich ohne Splitter mit Tur Tur. Wähle bei Ignaras Vulkan, Aurelius’ Kathedrale des Lichts, Thorgrims Zwergenfestung und Chronos’ Tempel der Zeit jeweils „Lauschen“. Maximaler Abstand zur Mitte sind 16 Blöcke. Reihenfolge und Überleben der Hüter sind egal. Nach allen vier Orten verleiht der aktive freie Pfad dir und Spielern in weniger als zehn Blöcken Entfernung Regeneration I. Das Gleichgewicht ist freiwillig und verhindert kein Zeitalter.

**Thron der Ewigkeit.** Nach 60 Sekunden beginnt die Versammlung in einer eigenen Dimension. Die 151 × 151 Blöcke große Halle hat vier Starttore. Nach zehn Sekunden Waffenruhe beginnt der Kampf. Fällt der Anwärter, können die überlebenden Gegner den Thron 15 Sekunden lang allein besetzen. Die [Regeln im Spielerguide](SPIELERGUIDE.md) erklären Abstimmung und Rückreise. Im Mehrspieler ist PvP erforderlich. Nach einem Serverneustart beginnt ein unterbrochenes Finale mit einem neuen Countdown, sobald der Anwärter online ist.

**Ältere Welten mit bereits entschiedenem Rennen.** Ein Abschluss je Waffenpfad in derselben Welt genügt. Dieselbe Person kann alle drei nacheinander abschließen. Wähle in der Oberwelt höchstens sechs Blöcke von Tur Tur entfernt „Zum Thron“. Am Ziel öffnest du die Tafel erneut. Die erste Wahl am Thron bindet die ganze Welt. Beide Enden sind solo möglich.

- **Thron beanspruchen** ruft Gorath. Wer ihn besiegt, wird als Herrscher gespeichert. Das Zeitalter läuft weiter.
- **Widerstand leisten** ruft Malakar, Valdrian und Gorath nacheinander. Der Sieg beendet die zusätzlichen Spawns, Beben und die Tagesbeschleunigung. Die Reaktion der Dörfer im Zeitalter der Zerstörung bleibt bestehen.

„Zurückreisen“ führt in die Nähe des gespeicherten Ausgangspunkts, sofern dort ein sicherer Platz frei ist.

## Waffen und Kampfbalance

Alle drei Waffen sind unzerbrechlich. Für Waffenkills zählt die Haupthand. Fische der Spielklasse `AbstractFish` sind ausgeschlossen. Beim Schwert zählen auch indirekt zugerechnete Siege, bei Speer und Streitkolben muss der Spieler die direkte Schadensquelle sein. Der Streitkolben schließt zusätzlich Dornenschaden aus.

**Aufstieg und Weihe.** Lege die Waffe mit mindestens 100 unverbrauchten Kills in die Mitte der Werkbank und acht Netheritbarren außen herum.

Jeder Aufstieg oder jede Weihe wandelt genau 100 Kills in einen Rang um. Für den Schadensbonus zählen alle Ränge und die übrigen Kills zusammen. Vorhandene Waffen aktualisieren ihren Bonus beim Halten in der Haupthand. Bereits vor 1.16.0 beim Aufstieg gelöschte überschüssige Kills lassen sich nicht rekonstruieren.

| Kills insgesamt | Kills je weiterem Schadenspunkt | Bonus am Ende der Stufe |
| --- | --- | --- |
| 0 bis 100 | 5 | +20 |
| 100 bis 300 | 20 | +30 |
| 300 bis 800 | 50 | +40 |
| 800 bis 1.800 | 100 | +50 |
| Ab 1.800 | Maximum erreicht | +50 |

Im PvP zählen nach der Rüstung noch 60 % des Schadens direkter legendärer Waffentreffer und markierter Seelenfeuerbälle. Pro Schadensereignis gilt vor weiteren Schutzeffekten eine Grenze von 11 Lebenspunkten für Seele, 9 für Blut und 14 für Knochen. Gegen das vollständige gegnerische Set kommt nach der Begrenzung ein Konterbonus von 15 % hinzu. Seele kontert Knochen, Knochen kontert Blut und Blut kontert Seele. Für normale Waffen und Angriffe gegen Kreaturen gilt diese PvP-Regel nicht.

### Seelentrinker

| Kills insgesamt | Fähigkeit |
| ---: | --- |
| 5 | Deaktiviert den Schild eines blockenden Spielers für fünf Sekunden |
| 10 | Kritische Nahkampftreffer |
| 20 | Schmetterangriff wie beim Streitkolben ab mehr als 1,5 Blöcken Fallstrecke außerhalb des Gleitflugs. Ein erfolgreicher Treffer setzt die Fallstrecke zurück. |
| 30 | Stärke I, Widerstand I und Schnelligkeit I in der Haupthand |
| 40 | Feuerresistenz und Feuerball per Rechtsklick mit fünf Sekunden Abklingzeit |
| 50 | Seelenspaltung überträgt die Hälfte des Schadens auf andere Kreaturen im Umkreis von sechs Blöcken um das Ziel |

**Schmetterschaden.** Die ersten drei Fallblöcke geben je vier Schadenspunkte, die nächsten fünf je zwei, jeder weitere einen. Bei fünf Blöcken sind das +16 vor kritischem Treffer, Rüstung und PvP-Regeln. Dichte erhöht den Bonus nach der normalen Streitkolbenformel. Der Bonus gehört zum selben Treffer.

Für die folgenden Fähigkeiten brauchst du mindestens einen Aufstieg. Bei insgesamt 110, 120, 130, 140, 150 und 160 Kills folgen Schärfe X, Verbrennung X, Bann X, Dichte X, Windstoß V und Durchbruch X. In der Haupthand folgen bei 170 Widerstand II, bei 180 Stärke II und bei 190 Regeneration II. Ab 200 trifft die Aura einmal pro Sekunde Monster im Umkreis von zehn Blöcken mit fünf Punkten Magieschaden.

### Bluttrinker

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

Jede der ersten vier Weihen erhöht die maximale Heilung der Waffe je Treffer um einen Lebenspunkt auf bis zu sechs Lebenspunkte. Die Grenzen für das Blutmondset und PvP stehen unten.

### Bonecrusher

| Kills | Freischaltung |
| ---: | --- |
| 5 | Dichte X |
| 10 | Langsamkeit III für drei Sekunden beim Treffer |
| 20 | Schockwelle beim Schmetterangriff mit sechs Punkten Schaden im Umkreis von fünf Blöcken |
| 30 | Windstoß V |
| 40 | Jeder Treffer ist kritisch |
| 50 | Rechtsklick löst ein Erdbeben mit zwölf Punkten Grundschaden im Umkreis von acht Blöcken aus. Vier Sekunden Abklingzeit. |
| 75 | Durchbruch X (Breach) |
| 100 | Aufstieg zum Weltenbrecher |

Die ersten sechs Aufstiege erhöhen den Schaden des Waffenbebens jeweils um zwei Punkte auf bis zu 24. Das Beben des Weltenbrechersets ist eine eigene Fähigkeit.

## Rüstungen

Alle drei Sets sind unzerbrechlich und haben die Grundschutzwerte von Netherit. Für Setboni musst du auf dem passenden Pfad alle vier Teile tragen. Die Angaben zu Herzen sind Gesamtwerte ohne Absorption. Ab 500 Essenzen kann dich jedes Set einmal in fünf Minuten mit einem halben Herz retten. Die Abklingzeit liegt auf dem Brustpanzer. Schaden, der Unverwundbarkeit umgeht, ist ausgenommen.

### Blutmond und Weltenbrecher

Bei 1.000 Essenzen und mit der passenden Waffe im Inventar wirst du zum Vampirfürsten oder Urtitan. Ohne Waffe bleiben die Herzen und die zuvor freigeschalteten Setboni erhalten.

| Essenzen | Blutmond | Weltenbrecher |
| --- | --- | --- |
| 0 | Lebensraub, Tempo im Schatten, Blutnebel | Titanensprung, Fallschutz, Erdbeben, Langsamkeit I |
| 10 | 11 Herzen, Nachtsicht | 12 Herzen |
| 25 | 12 Herzen, überschüssige Heilung lädt bis zu fünf Absorptionsherzen | 14 Herzen, Widerstand I |
| 50 | 13 Herzen, Blutnebel weicht innerhalb von zwei Sekunden einem Angriff aus | 17 Herzen, alle fünf Sekunden ein halbes Herz Heilung |
| 100 | 14 Herzen, Tempo II im Schatten, Nebelsprung bis sechs Blöcke | 20 Herzen |
| 250 | 16 Herzen, Stärke I | 25 Herzen, Stärke I |
| 500 | 18 Herzen, Rettung mit Fledermausschwarm und Unsichtbarkeit | 32 Herzen, Rettung mit fünf Sekunden Widerstand V |
| 1.000 | 20 Herzen, mit Waffe Stärke II, Tempo III im Schatten und zehn Blöcke Nebelsprung | 40 Herzen, mit Waffe doppelte Größe, mehr Reichweite, Stärke II und Widerstand II |

**Setkraft.** Schleichen und Rechtsklick mit der Tafel oder `/legacy power` aktiviert die zum Set passende Kraft. Beide teilen eine Abklingzeit von zwölf Sekunden.

- **Blutnebel** gibt sechs Sekunden Unsichtbarkeit und Schnelligkeit IV. Feindlich gesinnte Kreaturen in der Nähe verlieren dich als Ziel. Ab 50 Essenzen kannst du in den ersten zwei Sekunden einem Angriff ausweichen. Ab 100 versetzt dich der Nebelsprung horizontal in Blickrichtung, soweit der Weg frei und der Zielboden sicher ist.
- **Erdbeben** schleudert Kreaturen in der Nähe hoch und verursacht zwölf Punkte Schaden, als Urtitan 25. Das Set verleiht außerdem fünf Punkte zusätzliche Rüstungshärte, als Urtitan zwölf.

**Lebensraub.** Das Blutmondset heilt bei direkten Treffern 25 % des Schadens, höchstens drei Lebenspunkte, als Vampirfürst sechs. Die Speerheilung kommt hinzu. Zusammen sind es höchstens der verursachte Schaden und gegen Spieler maximal zwei Lebenspunkte. Direkte Sonne halbiert diesen Wert beim Tragen des Sets und unterdrückt dessen passives Tempo. Überschuss kann ab 25 Essenzen den Absorptionsschild füllen.

### Rüstung der Verdammten

Die folgenden Einzelboni gelten auf dem Seelenpfad auch ohne vollständiges Set.

| Teil | Einzelbonus | Item-ID |
| --- | --- | --- |
| Krone | Wasseratmung und Immunität gegen Blindheit | `the_three_legacies:damned_crown` |
| Brustpanzer | Zwei zusätzliche Herzen und Feuerresistenz | `the_three_legacies:damned_chestplate` |
| Beinschutz | Schnelligkeit II und Sprungkraft II | `the_three_legacies:damned_leggings` |
| Stiefel | Über Lava laufen und Fallschaden vermeiden | `the_three_legacies:damned_boots` |

#### Seelenbindung

Trage alle vier Teile, um pro besiegter feindlicher Kreatur oder besiegtem Mitspieler eine Seele zu sammeln. Der Brustpanzer speichert den Zähler und zeigt ihn im Tooltip an. Beim Ablegen bleibt der Fortschritt erhalten. Die Setboni sind nur mit dem vollständigen Set aktiv.

| Seelen | Neuer Setbonus |
| ---: | --- |
| 10 | Regeneration I und erste leuchtende Risse |
| 25 | Widerstand I |
| 50 | 17 Herzen |
| 100 | Angreifer erleiden 4 Punkte Gegenschaden. Alle zehn Sekunden lädt sich ein Absorptionsherz auf, bis zu drei Herzen. |
| 250 | 20 Herzen und Immunität gegen Gift und Wither |
| 500 | 25 Herzen. Ein tödlicher Treffer lässt dir ein halbes Herz. Danach muss sich der Brustpanzer fünf Spielminuten aufladen. Schaden, der Unverwundbarkeit umgeht, ist ausgenommen. |
| 1.000 | 30 Herzen und schwarze Elytra-Flügel. Drücke in der Luft die Sprungtaste zum Gleiten. Zwei schnelle Tastendrücke geben dir auch im Flug etwa zehn Blöcke Auftrieb ohne Abklingzeit. Blickrichtung und Flugtempo beeinflussen die Höhe. |

Die violetten Risse werden bei 100, 500 und 1.000 Seelen stärker. Mit dem **Seelentrinker** in der Haupthand erhältst du zwei Seelen pro Gegner. Mit **Dmonski** im Inventar gewährt das Set zusätzlich Glück II.

#### Verwandlung zum Seelenfürsten

Ab 1.000 Seelen löst das vollständige Set mit dem Seelentrinker im Inventar eine achtsekündige Verwandlung aus. Spieler im Umkreis von 32 Blöcken erleben die Verdunkelung und den Titel mit. Blitze sind rein optisch. Die abschließende Druckwelle stößt nicht verbündete Kreaturen weg.

Die abgeschlossene Verwandlung wird pro Spieler und Spielstand gespeichert. Runen und Flügelaura erscheinen wieder, sobald du das vollständige Set mit mindestens 1.000 Seelen und das Schwert wieder zusammen trägst. Zum Gleiten brauchst du das Schwert nicht.

## Testen und Entwickeln

Verwende für Tests eine eigene Welt. Wähle nach dem Schlaf den Seelenpfad, lege die vier Teile an und nimm das Schwert ins Inventar. Damit kannst du den ersten Sieg auslösen.

```mcfunction
/give @s the_three_legacies:damned_crown
/give @s the_three_legacies:damned_chestplate[the_three_legacies:kills=1000]
/give @s the_three_legacies:damned_leggings
/give @s the_three_legacies:damned_boots
/give @s the_three_legacies:souldrinker
```

Weitere Beispiele sind `/give @s the_three_legacies:damned_compass`, `/give @s the_three_legacies:prophecy` und `/give @s the_three_legacies:bonecrusher[the_three_legacies:kills=100]`.

**Unikate wiederherstellen.** Ein Spielleiter im Kreativmodus kann nach dem Tod des jeweiligen Hüters beispielsweise `/legacy restore_ignara` ausführen. Dafür muss ein Inventarplatz frei sein. Das neue Teil hat keine Essenzen und entwertet alle früheren Exemplare dieses Teils in der Welt.

**Weitere Inhalte.** Die Chatnachricht `dmonski dmonski dmonski` gibt dir Dmonski einmal pro Stunde Spielweltzeit. Die Wartezeit gilt pro Spieler und bleibt nach Tod und Serverneustart erhalten. Im Inventar verleiht er Eile I und Nachtsicht. Die Zitroneninhalte sind pausiert.

### Build und Tests

Mit JDK 25 und lokalem Gradle im Projektverzeichnis ausführen. Das Projekt enthält derzeit kein Startskript für den Gradle Wrapper.

| Befehl | Zweck |
| --- | --- |
| `gradle build` | Release-JAR unter `build/libs/` erzeugen |
| `gradle runClient` | Entwicklungsclient starten |
| `gradle runGameTest` | Servertests für Tur Tur, Hüter, Beute, Waffenprüfungen, Sieg, beide Enden, Schadensgrenzen und Setboni ausführen |

Die automatisierten Tests ersetzen keine Sichtprüfung im Client und keine Duelle zwischen echten Spielern.

### Release

> **Vor jedem Release die Mod-Version hochzählen!**
> Erhöhe `mod_version` in [gradle.properties](gradle.properties), bevor du die JAR baust.
> Für Fehlerkorrekturen zähle die letzte Stelle hoch (z. B. `1.4.0 → 1.4.1`).
> Für neue Features wie den Scheinriesen erhöhe die mittlere Stelle und setze die letzte auf null (z. B. `1.3.0 → 1.4.0`).
> Prüfe danach die Versionsnummer im JAR-Dateinamen unter `build/libs/`. Gradle übernimmt sie automatisch in `fabric.mod.json`.
> Kopiere nach erfolgreichen Tests nur die Release-JAR aus `build/libs/` nach `\\192.168.178.1\fritz.nas\Dokumente\`. Vergleiche anschließend die SHA-256-Prüfsummen.
