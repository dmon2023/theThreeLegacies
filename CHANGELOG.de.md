# Changelog – Die drei Vermächtnisse

🌐 **Deutsch** · [English](CHANGELOG.md)

Alle hier aufgeführten Versionen sind für Minecraft Java 26.4.1 mit Fabric erschienen.

## [1.17.1](https://github.com/dmon2023/theThreeLegacies/releases/tag/v1.17.1) – 29.12.2026

### Bosskämpfe und Steintafel

- Hüter und Throngegner haben solo 250 Lebenspunkte. Jeder weitere aktive Kämpfer im Umkreis von 48 Blöcken erhöht die effektiven Lebenspunkte um 150. Der Lebensbalken behält seinen prozentualen Stand. Persönliche Prüfungsbosse haben 180 Lebenspunkte.
- Solo starten Bosse mit 65 % Grundschaden und 80 % Angriffstempo. Beides steigt mit der Gruppengröße. Jeder gefallene Hüter desselben Pfades erhöht den Grundschaden der übrigen Hüter um 10 % statt 20 %. Die zweite Phase beginnt bei halbem Leben.
- Ein Warnton und ein Partikelkreis kündigen Spezialangriffe eine Sekunde vorher an. Danach pausiert der Boss für 1,5 Sekunden. Die Selbstheilung ist insgesamt auf 15 % begrenzt. Solo können Bosse nur einen Diener gleichzeitig in ihrer Nähe beschwören.
- Beim Aktivieren von Siegeln und beim Start der Prüfung am Altar bleibt die Statusanzeige der Steintafel geschlossen.

### Dokumentation und Werkzeuge

- Die Projektdokumentation gibt es auf Deutsch und Englisch. Im Repository steht das Duelllabor für PvP-Simulationen bereit.

## [1.17.0](https://github.com/dmon2023/theThreeLegacies/releases/tag/v1.17.0) – 20.12.2026

### Thron der Ewigkeit

- Wer das Rennen allein gewinnt, wird sofort gekrönt. Im Mehrspieler ruft der erste Sieg nach 60 Sekunden alle zur Versammlung in eine eigene Dimension mit vier Gruppentoren.
- Während der zehn Sekunden Waffenruhe entscheidest du, ob du dich dem Anwärter unterwirfst oder Widerstand leistest. Für den Kampf muss PvP aktiviert sein.
- Fällt der Anwärter, gewinnt, wer den Thron 15 Sekunden lang allein hält. Nach fünf Minuten schrumpft das Kampffeld.
- Wanderer im Widerstand erhalten **Tur Turs Segen**. Er gewährt vier zusätzliche Herzen, sechs Rüstungspunkte und vier Punkte mehr Nahkampfschaden.
- Unterbricht ein Serverneustart das Finale, beginnt ein neuer Countdown, sobald der Anwärter wieder online ist.

Zum Zeitpunkt der Veröffentlichung stand ein Test der Kampfbalance mit echten Spielern noch aus.

## [1.16.4](https://github.com/dmon2023/theThreeLegacies/releases/tag/v1.16.4) – 20.12.2026

### Rüstungen

- Die Oberseite des **Helms der Verdammten** ist jetzt geschlossen. Seelenrisse und Runen lassen die Augen auf allen sechs Stufen frei.
- Die **Worldbreaker-Rüstung** des Knochenpfads hat einen neuen Schädelhelm, helle Rippen und knöcherne Beinschienen auf dunklem Grund.

Die Rüstungswerte bleiben unverändert.

## [1.16.3](https://github.com/dmon2023/theThreeLegacies/releases/tag/v1.16.3) – 19.12.2026

- Die Mod-Version wurde von 1.16.2 auf 1.16.3 angehoben. Das Spielverhalten bleibt unverändert.
- Für die Veröffentlichung gibt es jetzt ein lokales Skript, das die Mod baut, die GameTests ausführt und die NAS-Kopie per SHA-256 prüft.
