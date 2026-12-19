## Releases

Für lokale Probeläufe `./release.ps1` verwenden. Nur auf ausdrücklichen Release-Wunsch die Version prüfen, deutsche Änderungsnotizen schreiben, die vorgesehenen Änderungen auf main committen und `./release.ps1 -Publish -Notes "…"` ausführen. Das Skript baut lokal, führt die GameTests aus, prüft die NAS-Kopie, pusht main und erstellt das GitHub-Release am getesteten Commit.

Der Nutzer hat dauerhaft freigegeben, nach erfolgreichen Tests die fertige, versionierte Mod-JAR nach `\\192.168.178.1\fritz.nas\Dokumente\` zu kopieren. Danach die SHA-256-Prüfsummen vergleichen. Keine Sources oder Testdateien mitkopieren.
