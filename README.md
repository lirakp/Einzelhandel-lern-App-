# Gilde der Händler – Lern-App für die Abschlussprüfung im Einzelhandel

Eine Lern-App im Fantasy-Stil für **Kaufmann/Kauffrau im Einzelhandel** und **Verkäufer/in**. Du bezwingst auf einer Quest-Karte 13 Reiche – von Beschaffung über Wareneingang und Lieferstörungen bis zu Kalkulation, Verkauf und WiSo – und lernst dabei alles, was in der Prüfung drankommt.

- **Im Browser spielen:** https://lirakp.github.io/Einzelhandel-lern-App-/
- **Android-App herunterladen:** [Gilde-der-Haendler.apk](https://github.com/lirakp/Einzelhandel-lern-App-/releases/latest/download/Gilde-der-Haendler.apk) (siehe [Releases](https://github.com/lirakp/Einzelhandel-lern-App-/releases))

## Inhalt

| Bereich | Was drin ist |
|---|---|
| Quest-Karte | 13 Reiche mit je einem Monster-Wächter, 164 Prüfungsfragen mit Erklärung, Schriftrolle (Spickzettel) pro Reich |
| Kernwissen | 45 Kernkarten: Fachwissen je Thema, Merksatz und eine Beispielaufgabe, bei der jede Antwort erklärt wird (warum richtig, warum falsch) |
| Grimoire | Wörterbuch mit 228 Fachbegriffen, Suche und Filter nach Thema |
| Lernkarten | Karteikarten mit Fächern, auch rückwärts (Erklärung → Begriff) |
| Rechenschmiede | 16 Aufgabenarten mit Zufallszahlen und komplettem Lösungsweg: Bezugs-, Verkaufs- und Rückwärtskalkulation, Zuschlag und Spanne, Lagerkennzahlen, Meldebestand, Skonto, Verzugszinsen, Rohgewinn, Umsatzsteuer, Kennzahlen, Dreisatz, Prozentrechnung, gewogener Durchschnitt, Lohn und Personalkosten, Angebotsvergleich. Eingebauter Taschenrechner, Modus „Schema ausfüllen“ und Rechenweg-Check mit Erkennung typischer Fehler |
| Probeprüfung | Klassisch (25 Fragen, 30 Minuten) oder mit Rechenteil (20 Fragen + 5 Rechenaufgaben, 45 Minuten), Bewertung nach IHK-Notenschlüssel |
| Fehlerbuch | Falsch beantwortete Fragen zum Wiederholen |
| Optionen | Töne und Vibration, tägliche Erinnerung (App), Sicherungscode für den Fortschritt |

Themen der Reiche: Beschaffung · Kaufvertrag · Wareneingang und Mängel · Lieferungs-, Annahme- und Zahlungsverzug, Mahnverfahren, Verjährung · Lager und Inventur · Kalkulation · Verkaufsgespräch und Reklamation · Marketing, UWG und Preisangaben · Ausbildung, BBiG, Jugendarbeitsschutz, Kündigung · Sozialversicherung, Tarifvertrag, Betriebsrat · Rechtsformen, Handelsregister, Vollmachten · Wirtschaftsordnung · Rechnungswesen und Kennzahlen.

> Hinweis: Die Inhalte orientieren sich an der Ausbildungsordnung von 2017. Verbindliche Infos zu deiner Prüfung gibt es bei deiner IHK.

## Android-App installieren

1. APK auf dem Handy herunterladen.
2. Antippen. Beim ersten Mal fragt Android, ob Apps aus dieser Quelle installiert werden dürfen – einmal erlauben.
3. Warnt Play Protect, „Trotzdem installieren“ wählen (die App stammt nicht aus dem Play Store).

Android 5.0 oder neuer. Die App funktioniert offline; der Fortschritt wird auf dem Gerät gespeichert. Mit dem Sicherungscode unter *Optionen* kannst du ihn zwischen App und Browser oder auf ein neues Handy übertragen.

## Projektaufbau

```
index.html                 Web-App (eine Datei, wird auch in die Android-App eingebaut)
android/                   Android-Projekt (WebView-Hülle, Erinnerung, Vibration, Datei-Sicherung)
  build.sh                 baut und signiert die APK ohne Gradle
  patch.py                 kopiert index.html in die Assets und bindet die Offline-Schriften ein
  src/de/gilde/haendler/   MainActivity, Reminder (Benachrichtigung), BootReceiver
  assets/fonts/            Cinzel und Alegreya Sans (SIL Open Font License)
apk/Gilde-der-Haendler.apk fertige, signierte App
.github/workflows/         erstellt bei einem Tag wie v1.2 automatisch ein Release mit der APK
```

## APK selbst bauen

```bash
sudo apt-get install android-sdk-platform-23 aapt zipalign apksigner dalvik-exchange default-jdk python3
bash android/build.sh
```

Für Updates, die sich über eine installierte Version legen, muss die APK mit demselben Schlüssel signiert werden. Lege dazu `gilde.keystore` in den Ordner `android/` (der Schlüssel wird nie ins Repository hochgeladen).

## Neue Version veröffentlichen

1. In `android/AndroidManifest.xml` `versionCode` erhöhen und `versionName` anpassen.
2. Optional Release-Notizen unter `.github/release-notes/vX.Y.md` anlegen.
3. `bash android/build.sh` ausführen, Änderungen committen und auf `main` pushen.
4. Der Workflow *Release* erstellt daraufhin automatisch das Release `vX.Y` mit der neuen APK. Er lässt sich unter *Actions* auch von Hand starten.
