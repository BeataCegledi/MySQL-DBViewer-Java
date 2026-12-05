package db_Model;

import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;

import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableModel;

/**
 * Wandelt ein {@link ResultSet} in ein {@link TableModel} fuer eine JTable um.
 * <p>
 * Verantwortung (SRP): nur die Umwandlung. Spaltennamen kommen aus der
 * {@link ResultSetMetaData}, die Werte per {@code getObject(i)} – so muss der
 * Spaltentyp nicht bekannt sein. Die Klasse fuehrt selbst keine Abfragen aus.
 */
public class TableModelMapper {

	/**
	 * Liest alle Zeilen des ResultSets und baut daraus ein TableModel.
	 * Muss aufgerufen werden, solange das ResultSet noch offen ist.
	 *
	 * @param rs das Ergebnis einer Abfrage
	 * @return ein nicht editierbares TableModel mit Spaltennamen und Zeilen
	 * @throws SQLException beim Lesen des ResultSets
	 */
	public TableModel toTableModel(ResultSet rs) throws SQLException {
		ResultSetMetaData md = rs.getMetaData();
		int spalten = md.getColumnCount();

		String[] spaltenNamen = new String[spalten];
		for (int i = 1; i <= spalten; i++) {          // JDBC zaehlt ab 1
			spaltenNamen[i - 1] = md.getColumnLabel(i);
		}

		DefaultTableModel model = new DefaultTableModel(spaltenNamen, 0) {
			private static final long serialVersionUID = 1L;

			@Override
			public boolean isCellEditable(int row, int column) {
				return false;                         // Viewer: nur anzeigen
			}
		};

		while (rs.next()) {
			Object[] zeile = new Object[spalten];
			for (int i = 1; i <= spalten; i++) {
				zeile[i - 1] = rs.getObject(i);
			}
			model.addRow(zeile);
		}
		return model;
	}
}
