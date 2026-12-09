package gui_View;

import java.sql.Date;
import java.sql.Time;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;

import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableModel;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

/**
 * Wandelt den JSON-Text des {@code JsonMapper} in ein TableModel fuer eine JTable um.
 * <p>
 * Verantwortung (SRP): nur die Umwandlung JSON → TableModel, keine Darstellung.
 * Erwartete Form:
 * <pre>
 * {
 *   "spalten": {"id": "java.lang.Integer", ...},
 *   "zeilen":  [ {"id": 1, ...}, ... ]
 * }
 * </pre>
 * Die Typnamen aus {@code spalten} werden wieder zu {@link Class}-Objekten, damit
 * die JTable mit {@code getColumnClass} richtig anzeigt und sortiert.
 */
public final class JsonToTable {
	private static final Gson GSON = new Gson();
	/** Keine Instanzen: nur statische Hilfsmethoden. */
	private JsonToTable() { }

	/**
	 * Baut aus dem JSON-Text ein nicht editierbares TableModel.
	 *
	 * @param daten JSON-Text mit {@code spalten} (Name → Java-Typ) und {@code zeilen}
	 * @return TableModel mit Spaltennamen, Spaltentypen und allen Zeilen
	 */
	public static TableModel toTable(String daten) {
		JsonObject json = JsonParser.parseString(daten).getAsJsonObject();
		JsonObject spalten = json.getAsJsonObject("spalten");
		JsonArray zeilen = json.getAsJsonArray("zeilen");
		String[] spaltenNamen = spalten.keySet().toArray(new String[0]);
		Class<?>[] typen = new Class<?>[spaltenNamen.length];
		for (int i = 0; i < spaltenNamen.length; i++) {
			try {
			    typen[i] = Class.forName(spalten.get(spaltenNamen[i]).getAsString());
			} catch (ClassNotFoundException e) {
			    typen[i] = Object.class;
			}
		}
		DefaultTableModel model = new DefaultTableModel(spaltenNamen, 0) {
			private static final long serialVersionUID = 1L;

			@Override
			public boolean isCellEditable(int row, int column) {
				return false;                         
			}
			
			@Override
			public Class<?> getColumnClass(int c) {
				return typen[c];
			}			
		};
		for (JsonElement element : zeilen) {
			JsonObject zeile = element.getAsJsonObject();
			Object[] zeilenObjekte = new Object[spaltenNamen.length];
			for (int i = 0; i < spaltenNamen.length; i++) {
				JsonElement wert = zeile.get(spaltenNamen[i]);
				zeilenObjekte[i] = konvertiere(wert, typen[i]);
			}
			model.addRow(zeilenObjekte);
		}
		return model;
	}

	/**
	 * Wandelt einen JSON-Wert in den Java-Typ seiner Spalte um.
	 * Datums- und Zeitwerte kommen als ISO-Text und werden zurueck geparst.
	 *
	 * @param wert der JSON-Wert einer Zelle (darf {@code null} oder JSON-null sein)
	 * @param typ  der Java-Typ der Spalte
	 * @return der umgewandelte Wert, {@code null} bei leerer Zelle,
	 *         sonst per {@code Gson.fromJson} in den Spaltentyp (z. B. BigInteger)
	 */
	private static Object konvertiere(JsonElement wert, Class<?> typ) {
		if (wert == null || wert.isJsonNull()) return null;
		return switch (typ.getName()) {
		case "java.lang.Integer" 		-> wert.getAsInt();
		case "java.lang.Long"			-> wert.getAsLong();
		case "java.lang.Double"			-> wert.getAsDouble();
		case "java.lang.Boolean"		-> wert.getAsBoolean();
		case "java.lang.Float"	    	-> wert.getAsFloat();
		case "java.lang.Short"			-> wert.getAsShort();
		case "java.lang.Byte"			-> wert.getAsByte();
		case "java.math.BigDecimal"		-> wert.getAsBigDecimal();
		case "java.sql.Time"			-> Time.valueOf(wert.getAsString());
		case "java.sql.Date"     		-> Date.valueOf(wert.getAsString());
		case "java.sql.Timestamp" 		-> Timestamp.valueOf(wert.getAsString());
		case "java.time.LocalDate"	    -> LocalDate.parse(wert.getAsString());
		case "java.time.LocalDateTime" 	-> LocalDateTime.parse(wert.getAsString());
	    default                  		-> GSON.fromJson(wert, typ);
		};
	}
}