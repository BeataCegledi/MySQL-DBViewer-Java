package logik_Controller;

import java.io.IOException;
import java.nio.file.Path;
import java.sql.SQLException;
import java.util.List;

import db_Model.DbConnectionFactory;
import db_Model.JsonSpeichern;
import db_Model.TableRepository;
import gui_View.DbViewerFrame;

/**
 * Steuert den Ablauf des DBViewers.
 * <p>
 * Verantwortung (SRP): verbindet die Oberflaeche ({@link DbViewerFrame}) mit
 * der Datenschicht ({@link TableRepository}). Der Controller legt die
 * Reihenfolge fest (DB-Name erfragen, Tabellen laden, auf Klicks reagieren)
 * und behandelt Fehler, zeichnet aber selbst nichts und fuehrt kein SQL aus.
 */
public class DBViewerController {
	private TableRepository repo;
	private final DbViewerFrame frame;
	private String aktuelleTabelle;
	private String aktuelleJson;

	/**
	 * Erstellt den Controller. Es wird noch nichts angezeigt oder geladen;
	 * das passiert erst in {@link #start()}.
	 *
	 * @param dbViewerFrame das (noch unsichtbare) Hauptfenster
	 */
	public DBViewerController(DbViewerFrame dbViewerFrame)  {
		frame = dbViewerFrame;
	}

	/**
	 * Startet die Anwendung: registriert die Reaktionen auf „Tabellen laden“,
	 * „JSON speichern“ und die Tabellenauswahl und macht das Fenster sichtbar.
	 * <p>
	 * Die Listener werden nur hier, also genau einmal, registriert. Eine Datenbank
	 * wird erst geladen, wenn der Benutzer einen Namen eingibt und „Tabellen laden“ klickt.
	 */
	public void start() {
		frame.onLaden(this::dbLaden);
		frame.onSpeichern(this::jsonSpeichern);
		frame.onTableSelected(this::tabelleAnzeigen);
		frame.setVisible(true);
	}
	
	/**
	 * Laedt die Tabellennamen der im Textfeld eingegebenen Datenbank.
	 * Wird ueber {@link DbViewerFrame#onLaden} aufgerufen.
	 * <p>
	 * Die zuletzt angezeigte Tabelle wird vergessen. Bei leerem Namen oder wenn die
	 * Datenbank nicht gelesen werden kann, erscheint eine Fehlermeldung, die Liste
	 * wird geleert und es ist keine Datenbank mehr ausgewaehlt.
	 */
	private void dbLaden() {
		// alten Zustand zuerst loeschen: gilt fuer Erfolg und Fehler gleichermassen
		repo = null;
		aktuelleTabelle = null;
		aktuelleJson = null;
		frame.showTableNames(List.of());          // leere Liste, nicht null
		frame.showDatenbank(null);

		String dbName = frame.getDatenbank();
		if (dbName.isEmpty()) {
			frame.showError("Fehler! Bitte einen gültigen Datenbanknamen eingeben! ");
			return;
		}
		TableRepository neu = new TableRepository(new DbConnectionFactory(dbName));
		try {
			frame.showTableNames(neu.getTabellenNamen());
			repo = neu;                            // erst nach Erfolg
			frame.showDatenbank(dbName);
		} catch (SQLException ex) {
			frame.showError("Fehler beim Laden der Tabellennamen: " + ex.getMessage());
		}
	}

	/**
	 * Speichert die aktuell angezeigte Tabelle als JSON-Datei.
	 * Wird ueber {@link DbViewerFrame#onSpeichern} aufgerufen.
	 * Ohne ausgewaehlte Tabelle erscheint eine Fehlermeldung, bei Abbruch passiert nichts.
	 */
	private void jsonSpeichern() {
		if (aktuelleTabelle == null) frame.showError("Erstmal bitte eine Tabelle auswählen!");
		else {
			try {
				Path ordner = JsonSpeichern.ordner();
				Path fileName = frame.askSpeicherort(ordner, aktuelleTabelle);
				if (fileName == null) return;
				JsonSpeichern.speichern(aktuelleJson, fileName);
			} catch (IOException ex) {
				frame.showError("Speichern fehlgeschlagen: " + ex.getMessage());
			}
		}
		
	}
	/**
	 * Laedt den Inhalt der angeklickten Tabelle und zeigt ihn in der JTable an.
	 * Wird ueber {@link DbViewerFrame#onTableSelected} aufgerufen.
	 *
	 * @param name Name der ausgewaehlten Tabelle
	 */
	private void tabelleAnzeigen(String name) {
		try {
			if (repo == null) return;
			this.aktuelleJson = repo.loadTabelle(name);
			this.aktuelleTabelle = name;          // erst nach erfolgreichem Laden: Name und JSON passen zusammen
			frame.showTableData(aktuelleJson);
		} catch (SQLException ex) {
			frame.showError("Fehler beim Laden der Tabelle: " + ex.getMessage());
		}
	}
}
