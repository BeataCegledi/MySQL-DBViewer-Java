package db_Model;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Erzeugt JDBC-Verbindungen zu einer MySQL-Datenbank.
 * <p>
 * Verantwortung (SRP): Diese Klasse kennt als einzige die Zugangsdaten
 * (Server-URL, Benutzer, Passwort) und baut daraus eine {@link Connection}.
 * Sie fuehrt selbst keine SQL-Abfragen aus.
 */
public class DbConnectionFactory {

	private static final String BASE_URL = "jdbc:mysql://localhost:3306/";
	private static final String USER = "root";
	private static final String PWD = "";

	private final String dbName;

	/**
	 * @param dbName Name der Datenbank, zu der verbunden werden soll
	 * @throws IllegalArgumentException wenn der Name leer oder {@code null} ist
	 */
	public DbConnectionFactory(String dbName) {
		if (dbName == null || dbName.isBlank()) {
			throw new IllegalArgumentException("Datenbankname darf nicht leer sein.");
		}
		this.dbName = dbName.trim();
	}

	/**
	 * Oeffnet eine neue Verbindung. Der Aufrufer ist fuer das Schliessen
	 * verantwortlich (am besten mit try-with-resources).
	 *
	 * @return eine offene Verbindung zur Datenbank
	 * @throws SQLException wenn der Server nicht erreichbar ist oder die Datenbank nicht existiert
	 */
	public Connection getConnection() throws SQLException {
		return DriverManager.getConnection(BASE_URL + dbName, USER, PWD);
	}

	/**
	 * @return der Name der Datenbank dieser Factory
	 */
	public String getDbName() {
		return dbName;
	}

	/**
	 * @return die Server-URL ohne Datenbankname (fuer Anzeigezwecke)
	 */
	public static String getBaseUrl() {
		return BASE_URL;
	}
}
