package db_Model;

import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import javax.swing.table.TableModel;

/**
 * Liest Daten aus der Datenbank.
 * <p>
 * Verantwortung (SRP): Diese Klasse fuehrt die Abfragen aus – sie ermittelt die
 * Tabellennamen und laedt den Inhalt einer Tabelle. Die Verbindung bekommt sie
 * von der {@link DbConnectionFactory}, die Umwandlung in ein TableModel
 * uebernimmt der {@link TableModelMapper}.
 */
public class TableRepository {

	private final DbConnectionFactory factory;
	private final TableModelMapper mapper = new TableModelMapper();

	/**
	 * @param factory liefert die Verbindungen zur Datenbank
	 */
	public TableRepository(DbConnectionFactory factory) {
		this.factory = factory;
	}

	/**
	 * Ermittelt alle Tabellennamen der Datenbank ueber {@link DatabaseMetaData}.
	 *
	 * @return Liste der Tabellennamen (ohne Views)
	 * @throws SQLException bei Verbindungs- oder Abfragefehlern
	 */
	public List<String> getTabellenNamen() throws SQLException {
		List<String> tabellenNamen = new ArrayList<>();
		try (Connection con = factory.getConnection();
				ResultSet rs = con.getMetaData().getTables(factory.getDbName(), null, "%", new String[] { "TABLE" })) {
			while (rs.next()) {
				tabellenNamen.add(rs.getString("TABLE_NAME"));
			}
		}
		return tabellenNamen;
	}

	/**
	 * Laedt den gesamten Inhalt einer Tabelle ({@code SELECT * FROM name}).
	 * <p>
	 * Der Tabellenname kann kein {@code ?}-Parameter sein, deshalb wird vorher
	 * geprueft, ob er wirklich in der Datenbank existiert (Schutz vor SQL-Injection).
	 *
	 * @param name Name der Tabelle
	 * @return Spalten und Zeilen als TableModel fuer die JTable
	 * @throws SQLException bei Verbindungs- oder Abfragefehlern
	 * @throws IllegalArgumentException wenn die Tabelle nicht existiert
	 */
	public TableModel loadTabelle(String name) throws SQLException {
		if (!getTabellenNamen().contains(name)) {
			throw new IllegalArgumentException("Unbekannte Tabelle: " + name);
		}
		try (Connection con = factory.getConnection();
				PreparedStatement ps = con.prepareStatement("SELECT * FROM `" + name + "`");
				ResultSet rs = ps.executeQuery()) {
			return mapper.toTableModel(rs);   // innerhalb des try: rs ist noch offen
		}
	}
}
