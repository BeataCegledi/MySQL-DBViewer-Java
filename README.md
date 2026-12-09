# MySQL-DBViewer-Java

> Swing-Anwendung, die alle Tabellen einer MySQL-Datenbank auflistet, ihren Inhalt über JSON in einer `JTable` anzeigt und als JSON-Datei speichern kann — entwickelt im Rahmen der Berufsschulausbildung zur Fachinformatikerin Anwendungsentwicklung.

## Projektbeschreibung

Nach Eingabe eines Datenbanknamens zeigt der DBViewer links alle Tabellen der Datenbank an.
Ein Klick auf einen Tabellennamen lädt mit `SELECT * FROM tabellenname` den gesamten Inhalt, wandelt ihn in JSON um (Spaltennamen, Spaltentypen und Zeilen) und zeigt ihn im zentralen Bereich (`BorderLayout.CENTER`) an – für jede beliebige Tabelle, ohne ihre Spalten vorher zu kennen.
Die angezeigte Tabelle kann als formatierte JSON-Datei gespeichert werden.
Schwerpunkt ist die Softwarearchitektur nach dem **Single Responsibility Principle (SRP)**: jede Klasse hat genau eine Aufgabe, und die Datenschicht enthält keinen Swing-Code mehr.

## Versionen

| Version | Inhalt |
|---|---|
| V1 | `ResultSet` → `TableModel` direkt im Model (`TableModelMapper`), Datenbankname per `JOptionPane` |
| V2 | JSON als Austauschformat zwischen Model und View (Gson), Datenbankname im Textfeld, JSON-Export, sortierbare Spalten, JUnit-Tests |

## Funktionsumfang

### Eingaben
- Datenbankname im Textfeld, Button „Tabellen laden“ (Server: `jdbc:mysql://localhost:3306/`)
- Auswahl einer Tabelle per Mausklick oder Pfeiltasten in der Liste
- Button „JSON speichern“ mit Speicherdialog (`JFileChooser`, Standardordner `daten`)

### Ablauf / Regeln
| Situation | Ergebnis |
|---|---|
| Leerer Datenbankname | Fehlermeldung, Liste wird geleert |
| Datenbank existiert nicht / Server nicht erreichbar | Fehlermeldung (`SQLException`), keine Datenbank ausgewählt |
| Datenbank gefunden | links alle Tabellennamen, Datenbankname als Titel |
| Klick auf eine Tabelle | Inhalt erscheint in der `JTable` (nur lesbar, nach Spalten sortierbar) |
| Mauszeiger auf Spaltenkopf | Tooltip mit dem Java-Typ der Spalte |
| „JSON speichern“ ohne ausgewählte Tabelle | Fehlermeldung |
| Speicherdialog abgebrochen | nichts passiert |
| Tabellenname nicht in der Datenbank | wird abgelehnt (Whitelist, Schutz vor SQL-Injection) |

### Architektur (SRP)
| Klasse | Paket | Aufgabe |
|---|---|---|
| `DbConnectionFactory` | `db_Model` | URL, Benutzer, Passwort → `Connection` |
| `TableRepository` | `db_Model` | Tabellennamen (`DatabaseMetaData`) und `SELECT *` ausführen |
| `JsonMapper` | `db_Model` | `ResultSet` → JSON (`spalten` mit Typen, `zeilen`) |
| `JsonSpeichern` | `db_Model` | JSON formatiert in eine Datei schreiben |
| `JsonToTable` | `gui_View` | JSON → `TableModel` (Spaltentypen wieder als `Class`) |
| `DbViewerFrame` | `gui_View` | nur Darstellung: Textfeld und Buttons (NORTH), `JList` (WEST), `JTable` (CENTER) |
| `DBViewerController` | `logik_Controller` | verbindet GUI-Ereignisse mit dem Repository, Fehlerbehandlung |
| `DbViewerMain` | `logik_Controller` | Einstiegspunkt, startet im Event Dispatch Thread |
| `JsonTest1` | `logik_Controller` | JUnit-5-Tests (leere Tabelle, Boolean, `null`-Werte, Speichern) |

```
Frame ──Klick──► Controller ──► Repository ──► JsonMapper
  ▲                                │  Connection von der DbConnectionFactory
  └── JsonToTable ◄──── JSON ◄─────┘
                         └──► JsonSpeichern ──► Datei
```

JSON-Format:
```json
{
  "spalten": { "id": "java.lang.Integer", "name": "java.lang.String" },
  "zeilen":  [ { "id": 1, "name": "Beispiel" } ]
}
```

### Ausgabe
- Fenster mit Tabellenliste links und Tabelleninhalt in der Mitte
- JSON-Datei der angezeigten Tabelle
- Fehlermeldungen als Dialog

## Verwendete Java-Konzepte

| Konzept | Anwendung im Projekt |
|---|---|
| SRP (SOLID) | eine Klasse pro Aufgabe: Verbindung, Abfrage, Umwandlung, Speichern, Anzeige, Steuerung |
| MVC-ähnliche Schichten | Pakete `db_Model`, `gui_View`, `logik_Controller`; JSON als Schnittstelle zwischen Model und View |
| Dependency Injection (Konstruktor) | `TableRepository` bekommt die `DbConnectionFactory`, der Controller das Fenster |
| JDBC (`DriverManager`, `PreparedStatement`) | Verbindung und `SELECT * FROM` |
| `DatabaseMetaData.getTables(...)` | alle Tabellennamen einer Datenbank ermitteln |
| `ResultSetMetaData` | Spaltennamen und Spaltentypen (`getColumnClassName`) für das JSON |
| Gson (`JsonObject`, `JsonArray`, `JsonParser`, `GsonBuilder`) | JSON erzeugen, lesen und formatiert speichern |
| Utility-Klassen (`final`, privater Konstruktor, `static`) | `JsonMapper`, `JsonSpeichern`, `JsonToTable` |
| `Class.forName` + `getColumnClass` | richtige Anzeige und Sortierung je Spaltentyp |
| `setAutoCreateRowSorter(true)` | Spalten per Klick auf den Kopf sortieren |
| `java.nio.file` (`Path`, `Files`) | Ordner anlegen und Datei schreiben |
| `JFileChooser` | Speicherort wählen |
| try-with-resources | `Connection`, `PreparedStatement`, `ResultSet` werden automatisch geschlossen |
| Whitelist + Backticks | Tabellenname kann kein `?`-Parameter sein → Schutz vor SQL-Injection |
| `Consumer<String>` / `Runnable` als Callback | die View meldet Ereignisse, ohne den Controller zu kennen |
| Methodenreferenzen (`this::dbLaden`, `this::tabelleAnzeigen`) | Callbacks im Controller |
| JUnit 5 (`@Test`, `@TempDir`, `assertEquals`) | automatische Tests für den JSON-Weg |
| `EventQueue.invokeLater` | GUI-Start im Event Dispatch Thread |
| Javadoc | alle Klassen und Methoden dokumentiert |

## Ausführen

1. MySQL-Server lokal starten (z. B. XAMPP), Benutzer `root` ohne Passwort.
2. `mysql-connector-j` (JDBC-Treiber) und `gson` in den Modulepath aufnehmen, für die Tests zusätzlich JUnit 5.
3. `logik_Controller.DbViewerMain` starten, einen vorhandenen Datenbanknamen eingeben und „Tabellen laden“ klicken.

Javadoc erzeugen (im Projektordner):
```bash
javadoc -d doc -private -encoding UTF-8 -docencoding UTF-8 -charset UTF-8 -sourcepath src -subpackages db_Model:gui_View:logik_Controller
```

> **Voraussetzungen:** Java 21+ (entwickelt mit Java 25), MySQL/MariaDB, `mysql-connector-j`, `gson`, JUnit 5

## Über die Entwicklerin

Dieses Projekt entstand als Übungsaufgabe in der Berufsschule.
Es zeigt meine Fähigkeit, eine Datenbankanwendung mit JDBC nach dem Single Responsibility Principle in klar getrennte Schichten aufzuteilen, JSON als Austauschformat zwischen Datenschicht und Oberfläche einzusetzen, Metadaten für eine generische Tabellenanzeige zu nutzen und die Funktionen mit JUnit zu testen.
