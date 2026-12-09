package db_Model;

import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.time.temporal.Temporal;
import java.util.Date;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;

/**
 * Wandelt ein {@link ResultSet} in einen JSON-String um.
 * <p>
 * Verantwortung (SRP): nur die Umwandlung, ohne Swing. Der JSON-Text hat die Form:
 * <pre>
 * {
 *   "spalten": {"id" : "java.lang.Integer"},
 *   "zeilen":  [ {"id": 1, ...}, ... ]
 * }
 * </pre>
 * So kennt die View auch bei einer leeren Tabelle die Spaltennamen und -typen.
 */
public final class JsonMapper {
	private static final Gson GSON = new Gson();

	/** Keine Instanzen: statische Hilfsklasse */
	private JsonMapper() { }

	/**
	 * Liest Spalten und Zeilen des ResultSets als JSON.
	 * Muss aufgerufen werden, solange das ResultSet noch offen ist.
	 *
	 * @param rs das Ergebnis einer Abfrage
	 * @return die Tabelle als JSON-Text
	 * @throws SQLException beim Lesen des ResultSets
	 */
	public static String toJson(ResultSet rs) throws SQLException {
		ResultSetMetaData md = rs.getMetaData();
		JsonObject tabelle = new JsonObject();
		tabelle.add("spalten", spaltenAlsJson(md));
		tabelle.add("zeilen", zeilenAlsJson(rs, md));
		return tabelle.toString();
	}

	/**
	 * Baut den Kopf der Tabelle: ein Objekt mit Name und Java-Typ Paaren.
	 *
	 * @param md die Metadaten des ResultSets
	 * @return JSON-Object der Spaltenbeschreibungen
	 * @throws SQLException beim Lesen der Metadaten
	 */
	private static JsonObject spaltenAlsJson(ResultSetMetaData md) throws SQLException {
		int anzahlSpalten = md.getColumnCount();
		JsonObject spalten = new JsonObject();
		for (int i = 1; i <= anzahlSpalten; i++) {
			spalten.addProperty(md.getColumnLabel(i), md.getColumnClassName(i));
		}
		return spalten;
	}
	
	/** Baut die Zeilen der Tabelle: ein Array von Objekten mit Spaltennamen und dem dazugehörigen Wert je Zeile.
	 *
	 * @param rs das zu lesende ResultSet
	 * @param md die Metadaten des ResultSets
	 * @return JsonArray von JsonObjects der Zellendaten
	 * @throws SQLException beim Lesen des ResultSets oder seiner Metadaten
	 */
	private static JsonArray zeilenAlsJson(ResultSet rs, ResultSetMetaData md) throws SQLException {
		JsonArray zeilen = new JsonArray();
		int anzahlSpalten = md.getColumnCount();
		while (rs.next()) {
			JsonObject zeile = new JsonObject();
			for (int i = 1; i <= anzahlSpalten; i++) {
				Object wert = rs.getObject(i);
				if (wert instanceof Date || wert instanceof Temporal) {
					zeile.addProperty(md.getColumnLabel(i), wert.toString());
				} else {
					zeile.add(md.getColumnLabel(i), GSON.toJsonTree(wert));
				}
			}
			zeilen.add(zeile);
		}
		return zeilen;
	}
}
