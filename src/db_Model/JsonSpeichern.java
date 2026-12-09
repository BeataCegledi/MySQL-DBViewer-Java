package db_Model;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonParser;

/**
 * Speichert den JSON-Text einer Tabelle in eine Datei.
 * <p>
 * Verantwortung (SRP): nur Dateizugriff, ohne Swing. Den Speicherort
 * bestimmt der Aufrufer (Controller bzw. View).
 */
public final class JsonSpeichern {
	/** Formatiert lesbar (Einrueckung) und behaelt {@code null}-Werte. */
	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().serializeNulls().create();

	/** Keine Instanzen: statische Hilfsklasse */
	private JsonSpeichern() { }

	/**
	 * Schreibt den JSON-Text formatiert in eine Datei. Eine vorhandene Datei wird ueberschrieben.
	 *
	 * @param json der JSON-Text (z. B. vom {@link JsonMapper})
	 * @param ziel Pfad der Zieldatei
	 * @throws IOException wenn die Datei nicht geschrieben werden kann
	 */
	public static void speichern(String json, Path ziel) throws IOException {
		JsonElement inhalt = JsonParser.parseString(json);
		Files.writeString(ziel, GSON.toJson(inhalt));
	}

	/**
	 * Liefert den Standardordner {@code daten} (relativ zum Arbeitsverzeichnis,
	 * in Eclipse der Projektordner) und legt ihn an, falls er fehlt.
	 *
	 * @return der Pfad des Ordners {@code daten}
	 * @throws IOException wenn der Ordner nicht angelegt werden kann
	 */
	public static Path ordner() throws IOException {
		return Files.createDirectories(Path.of("daten"));
	}
}
