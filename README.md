# MySQL-DBViewer-Java

> Swing-Anwendung, die alle Tabellen einer MySQL-Datenbank auflistet und ihren Inhalt in einer `JTable` anzeigt — entwickelt im Rahmen der Berufsschulausbildung zur Fachinformatikerin Anwendungsentwicklung.

## Projektbeschreibung

Nach Eingabe eines Datenbanknamens zeigt der DBViewer links alle Tabellen der Datenbank an.
Ein Klick auf einen Tabellennamen lädt mit `SELECT * FROM tabellenname` den gesamten Inhalt und zeigt ihn im zentralen Bereich (`BorderLayout.CENTER`) an – für jede beliebige Tabelle, ohne ihre Spalten vorher zu kennen.
Schwerpunkt ist die Softwarearchitektur nach dem **Single Responsibility Principle (SRP)**: jede Klasse hat genau eine Aufgabe.

## Funktionsumfang

### Eingaben
- Datenbankname per `JOptionPane`-Dialog (Server: `jdbc:mysql://localhost:3306/`)
- Auswahl einer Tabelle per Mausklick oder Pfeiltasten in der Liste

### Ablauf / Regeln
| Situation | Ergebnis |
|---|---|
| Dialog abgebrochen oder leere Eingabe | Programm endet ohne Fenster |
| Datenbank existiert nicht / Server nicht erreichbar | Fehlermeldung (`SQLException`) |
| Datenbank gefunden | Fenster öffnet sich, links alle Tabellennamen |
| Klick auf eine Tabelle | Inhalt erscheint in der `JTable` (nur lesbar) |
| Tabellenname nicht in der Datenbank | wird abgelehnt (Whitelist, Schutz vor SQL-Injection) |

### Architektur (SRP)
| Klasse | Paket | Aufgabe |
|---|---|---|
| `DbConnectionFactory` | `db_Model` | URL, Benutzer, Passwort → `Connection` |
| `TableRepository` | `db_Model` | Tabellennamen (`DatabaseMetaData`) und `SELECT *` ausführen |
| `TableModelMapper` | `db_Model` | `ResultSet` → `TableModel` (Spalten aus `ResultSetMetaData`) |
| `DbViewerFrame` | `gui_View` | nur Darstellung: `JList` (WEST), `JTable` (CENTER) |
| `DBViewerController` | `logik_Controller` | verbindet GUI-Ereignisse mit dem Repository, Fehlerbehandlung |
| `DbViewerMain` | `logik_Controller` | Einstiegspunkt, startet im Event Dispatch Thread |

```
Frame ──Klick──► Controller ──► Repository ──► Mapper
  ▲                                │  Connection von der DbConnectionFactory
  └──────────── TableModel ◄───────┘
```

### Ausgabe
- Fenster mit Tabellenliste links und Tabelleninhalt in der Mitte
- Fehlermeldungen als Dialog

## Verwendete Java-Konzepte

| Konzept | Anwendung im Projekt |
|---|---|
| SRP (SOLID) | eine Klasse pro Aufgabe: Verbindung, Abfrage, Umwandlung, Anzeige, Steuerung |
| MVC-ähnliche Schichten | Pakete `db_Model`, `gui_View`, `logik_Controller` |
| Dependency Injection (Konstruktor) | `TableRepository` bekommt die `DbConnectionFactory`, der Controller das Fenster |
| JDBC (`DriverManager`, `PreparedStatement`) | Verbindung und `SELECT * FROM` |
| `DatabaseMetaData.getTables(...)` | alle Tabellennamen einer Datenbank ermitteln |
| `ResultSetMetaData` | Spaltenanzahl und Spaltennamen für die `JTable` |
| `rs.getObject(i)` + `Object[]` | Werte jeder Tabelle ohne Kenntnis der Spaltentypen |
| try-with-resources | `Connection`, `PreparedStatement`, `ResultSet` werden automatisch geschlossen |
| Whitelist + Backticks | Tabellenname kann kein `?`-Parameter sein → Schutz vor SQL-Injection |
| `Consumer<String>` als Callback | die View meldet die gewählte Tabelle, ohne den Controller zu kennen |
| Methodenreferenz `this::tabelleAnzeigen` | Callback im Controller |
| `ListSelectionListener` + `getValueIsAdjusting()` | Reaktion auf die Auswahl in der `JList` (Guard Clause) |
| `DefaultTableModel` (anonyme Unterklasse) | `isCellEditable` → `false`: nur lesen |
| `EventQueue.invokeLater` | GUI-Start im Event Dispatch Thread |
| Javadoc | alle Klassen und Methoden dokumentiert |

## Ausführen

1. MySQL-Server lokal starten (z. B. XAMPP), Benutzer `root` ohne Passwort.
2. `mysql-connector-j` (JDBC-Treiber) in den Build Path / Classpath aufnehmen.
3. `logik_Controller.DbViewerMain` starten und einen vorhandenen Datenbanknamen eingeben.

Javadoc erzeugen (im Projektordner):
```bash
javadoc -d doc -private -encoding UTF-8 -docencoding UTF-8 -charset UTF-8 -sourcepath src -subpackages db_Model:gui_View:logik_Controller
```

> **Voraussetzungen:** Java 21+ (entwickelt mit Java 25), MySQL/MariaDB, `mysql-connector-j`

## Über die Entwicklerin

Dieses Projekt entstand als Übungsaufgabe in der Berufsschule.
Es zeigt meine Fähigkeit, eine Datenbankanwendung mit JDBC nach dem Single Responsibility Principle in klar getrennte Schichten aufzuteilen, Metadaten für eine generische Tabellenanzeige zu nutzen und eine Swing-Oberfläche ereignisgesteuert mit dem Controller zu verbinden.
