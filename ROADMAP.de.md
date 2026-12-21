# Die drei Vermächtnisse · Roadmap

🌐 **Deutsch** · [English](ROADMAP.md)

Ab 1.15.0 gilt die Mod-ID `the_three_legacies`. Die Angaben zur Erhaltung des Fortschritts gelten innerhalb desselben Namensraums. Für frühere Testwelten gibt es keine Migration.

Seit 1.14.0 sind alle fünf Etappen der [Geschichte](STORY.de.md) eingebaut. Der [Spielerguide](SPIELERGUIDE.md) erklärt den Einstieg. Die Prüfungen unten beschreiben die Abnahmekriterien. Der automatisierte Testumfang steht in der [README](README.de.md).

## Vereinbarte Spielregeln

| Entscheidung | Regel |
| --- | --- |
| Traum | Beim ersten Schlafen stehen Seele, Blut, Knochen und die Ablehnung aller drei Angebote zur Wahl. |
| Pfadwechsel | Jeder Wechsel bei Tur Tur kostet einen Splitter des Vergessens. Das gilt auch für den Wechsel zu oder von Freiheit. Der bisherige Fortschritt bleibt erhalten. |
| Mehrspieler | Mehrere Spieler dürfen denselben Pfad wählen. Sie können zusammenarbeiten oder konkurrieren. |
| Ausrüstung | Nur der aktive Pfad erlaubt die Verwendung seiner legendären Waffen und Rüstung. Beute darf den Besitzer wechseln. |
| Tod | Keine besondere Sicherung. Waffen und Rüstungen fallen nach den normalen Weltregeln aus dem Inventar. |
| Beute | Ein Rüstungsteil pro Hüter und Welt. Auch bei Gruppenkämpfen gibt es genau ein Exemplar. |
| Sieg | Ein Spieler braucht gleichzeitig die zugehörige Waffe, das vollständige Set und mindestens 1.000 Essenzen desselben Pfades. Fortschritte mehrerer Spieler werden nicht zusammengerechnet. |
| Solospiel | Alle drei Geschichten sind nacheinander in derselben Welt abschließbar. |
| Freiheit | Ablehnen ist eine gültige Entscheidung. Bei Tur Tur kann sich später der geheime Pfad des Gleichgewichts öffnen. |

## Etappe 1 · Die erste Nacht

- [x] Zitronenbaum, Zitronen, Limonade und beide Bomben vorerst deaktivieren. Rezepte, Beute, Kreativmenü und Weltgenerierung berücksichtigen. Vorhandene Blöcke und Gegenstände beim Laden alter Welten erhalten.
- [x] Traumsequenz mit drei Stimmen und vier Antworten umsetzen. Pfadwahl pro Spieler und Welt speichern. Bei einem Verbindungsabbruch die Auswahl fortsetzen.
- [x] Beim Erwachen die persönliche Steintafel mit dem ersten Auftrag übergeben. Wer ablehnt, bleibt ohne Pflichtquest. Tur Turs Dialog an die Entscheidung anpassen.
- [x] Fortschritt, Waffenmission und Abschluss pro Pfad speichern. Den Tod, einen Neustart und einen Wechsel überstehen lassen.
- [x] Alle Texte auf Deutsch und Englisch anbieten.

- [x] Am Altar aus einer Echoscherbe und einem Netherstern einen **Splitter des Vergessens** herstellen.
- [x] Tur Tur zeigt vor dem Pfadwechsel, welche Ausrüstung ihre Macht verliert. Erst wenn der Spieler einen anderen Pfad bestätigt und der Wechsel gelingt, verbraucht Tur Tur einen Splitter. Bei Abbruch bleibt er erhalten.

**Prüfung:** Zwei Spieler schlafen in derselben Nacht, entscheiden sich unabhängig und können denselben Pfad wählen. Nach einem Neustart bleibt ihre Wahl erhalten. Ablehnen löst beim nächsten Schlafen keinen erneuten Zwangsdialog aus.

## Etappe 2 · Die drei Waffenmissionen

Die Grundrezepte entfallen. Die Steintafel aktiviert die Rituale. Die bisherigen Aufstiege bleiben zugänglich.

| Pfad | Auftrag | Prüfung und Belohnung |
| --- | --- | --- |
| Seele | 50 Seelen von Untoten sammeln und vier Seelenfeuer in der Krypta entzünden | Mordain besiegen und Seelentrinker aus dem Altar ziehen |
| Blut | 30 Blutessenzen sammeln und bei Vollmond den Kelch füllen | Seraphina besiegen und Bluttrinker aus dem Kelch nehmen |
| Knochen | 64 uralte Knochen sammeln und vier Runensteine aktivieren | Kharum besiegen und Bonecrusher aus dem Amboss lösen |

- [x] Die Steintafel zeigt Ziel, Fortschritt und nächsten Schritt. Ein verlorenes Exemplar lässt sich bei Tur Tur ersetzen.
- [x] Normale Angriffe, Spezialfähigkeiten, passive Boni, Seteffekte und Essenzgewinn an den aktiven Pfad binden. Bereits angelegte fremde Teile beim Wechsel sicher ablegen.
- [x] Vorhandene Waffen und Rüstungen samt Zählern übernehmen. Keine Quest darf einem Spieler bereits erworbene Gegenstände ungefragt löschen.

**Prüfung:** Ein Spieler findet eine fremde Waffe und darf sie transportieren und übergeben. Erst ein passender Pfad erlaubt die Nutzung. Nach dem Tod kann ein Rivale die fallen gelassene Ausrüstung aufnehmen.

## Etappe 3 · Zwölf Hüter und drei Rüstungen

- [x] Seele als ersten vollständigen Pfad mit den vorhandenen Schwestern, dem Kompass und der Seelenfürsten-Verwandlung verbinden.
- [x] Blut mit Aurelius, Lumina, Cassian und Seraphiel umsetzen. Die Rüstung des Blutmondes erhält Lebensraub, Blutnebel und eine Verwandlung zum Vampirfürsten.
- [x] Knochen mit Thorgrim, Astralis, Chronos und Ymirion umsetzen. Die Rüstung des Weltenbrechers erhält Titanensprünge, Erdbeben und eine Verwandlung zum Urtitan.
- [x] Alle zwölf Zufluchten, Wächterdialoge und Prophezeiungen in die Suche einbinden. Der Kompass berücksichtigt den aktiven Pfad.
- [x] Einmalige Beute auch bei gleichzeitigem Angriff mehrerer Spieler, vollem Inventar und erneutem Laden absichern. Die Übergabe an den Spieler mit dem letzten Treffer bleibt der Ausgangspunkt.

**Prüfung:** Zwei Spieler desselben Pfades töten gemeinsam einen Hüter. Es entsteht genau ein Rüstungsteil. Ein Besitzerwechsel über Kampf oder Handel überträgt das Teil, ohne es zu kopieren.

## Etappe 4 · Das Rennen um die Welt

- [x] Waffenfortschritt und die für den Sieg maßgeblichen 1.000 Essenzen klar unterscheiden. Die Anzeige erklärt, welche Bedingung noch fehlt.
- [x] Den bisherigen Auslöser beim bloßen Anlegen des Sets durch die vollständige Siegprüfung ersetzen. Eine bereits veränderte Welt behält ihre Geschichte.
- [x] Ersten Sieger, Pfad und Zeitalter genau einmal pro Welt speichern. Das Ergebnis bekannt geben. Weitere Abschlüsse bleiben möglich und überschreiben den ersten Sieg nicht.
- [x] Zerstörung, ewige Nacht und Zeitalter der Titanen mit eigenen Kreaturen und Weltereignissen umsetzen.
- [x] Fortschrittsansicht für die drei Pfade ergänzen. Die persönliche Wahl bleibt bis zur Enthüllung geheim.

**Prüfung:** 999 Essenzen reichen ebenso wenig wie 1.000 ohne Waffe oder mit einem falschen Rüstungsteil. Bei zwei Abschlüssen im selben Tick erhält die Welt nur einen ersten Sieger. Im Solospiel kann dieselbe Person anschließend beide anderen Pfade vollenden.

## Etappe 5 · Die vierte Antwort und das Finale

- [x] Tur Tur offenbart freien Spielern die Bedeutung des vierten Brückenpfeilers. Das Gleichgewicht erhält einen eigenen Auftrag, der auch nach dem Tod der Hüter lösbar bleibt.
- [x] Nach drei unterschiedlichen Pfadabschlüssen öffnet sich der Weg zum Thron der Ewigkeit. Dafür müssen keine drei Spieler gleichzeitig online sein.
- [x] Zwei Ausgänge ausarbeiten – den Kampf um den Thron und den gemeinsamen Widerstand gegen Malakar, Valdrian und Gorath. Eine allein spielbare Variante beider Ausgänge vorsehen.

## Spielregeln im ersten Kampagnenrelease

1. Essenzen bleiben auf dem Brustpanzer. Wer ihn erbeutet, übernimmt seinen Zähler.
2. Jeder Anwärter kann jede Waffenprüfung einmal abschließen. Jede Rüstung bleibt weltweit einzigartig.
3. Bei endgültigem Verlust kann ein Spielleiter im Kreativmodus mit `/legacy restore_ignara` oder dem entsprechenden Hüternamen ein neues Teil ohne Essenzen erzeugen. Das entwertet alle früheren Exemplare dieses Teils.
4. Zum Sieg genügt die Waffe im Inventar.
5. Das Gleichgewicht heilt Spieler in der Nähe. Es verhindert kein Zeitalter. Der gemeinsame Widerstand beendet die zusätzlichen Weltereignisse.
