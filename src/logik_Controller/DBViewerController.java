package logik_Controller;

import java.sql.SQLException;

import db_Model.DbConnectionFactory;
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
	 * Startet die Anwendung: fragt den Datenbanknamen ab, zeigt die
	 * Tabellennamen in der Liste an, registriert die Reaktion auf die
	 * Tabellenauswahl und macht das Fenster sichtbar.
	 * <p>
	 * Bei Abbruch oder leerer Eingabe passiert nichts; kann die Datenbank
	 * nicht gelesen werden, erscheint eine Fehlermeldung.
	 */
	public void start() {
		String dbName = frame.askDatabaseName(DbConnectionFactory.getBaseUrl());
		if (dbName == null || dbName.isBlank()) return;
		repo = new TableRepository(new DbConnectionFactory(dbName));
		try {
			frame.showTableNames(repo.getTabellenNamen());
		} catch (SQLException ex) {
			frame.showError("Fehler beim Laden der Tabellennamen: " + ex.getMessage());
			return;
		}
		frame.onTableSelected(this::tabelleAnzeigen);
		frame.setVisible(true);
	}


	/**
	 * Laedt den Inhalt der angeklickten Tabelle und zeigt ihn in der JTable an.
	 * Wird ueber {@link DbViewerFrame#onTableSelected} aufgerufen.
	 *
	 * @param name Name der ausgewaehlten Tabelle
	 */
	private void tabelleAnzeigen(String name) {
		try {
			frame.showTableData(repo.loadTabelle(name));
			
		} catch (SQLException ex) {
			frame.showError("Fehler beim Laden der Tabelle: " + ex.getMessage());
		}
	}
}
