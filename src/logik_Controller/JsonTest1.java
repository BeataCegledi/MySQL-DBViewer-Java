package logik_Controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.SQLException;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import db_Model.DbConnectionFactory;
import db_Model.JsonSpeichern;
import db_Model.TableRepository;

class JsonTest1 {

	/** Laedt eine Tabelle und gibt die JSON-Antwort als JsonObject zurueck. */
	private JsonObject lade(String db, String tabelle) throws SQLException {
		String json = new TableRepository(new DbConnectionFactory(db)).loadTabelle(tabelle);
		return JsonParser.parseString(json).getAsJsonObject();
	}

	@Test
	void leereTabelleTest() throws SQLException {
		TableRepository repo = new TableRepository(new DbConnectionFactory("schule"));
		assertEquals(List.of("personen"), repo.getTabellenNamen());
		assertEquals("{\"spalten\":{\"ID\":\"java.lang.Integer\",\"vorname\":\"java.lang.String\",\"nachname\":\"java.lang.String\"},\"zeilen\":[]}",
				repo.loadTabelle("personen"));
	}

	@Test
	void booleanTest() throws SQLException {
		JsonObject json = lade("tierheim_nerd", "tiere");
		// TINYINT(1) kommt vom Treiber als Boolean, nicht als Zahl
		assertEquals("java.lang.Boolean", json.getAsJsonObject("spalten").get("vermittelt").getAsString());
		JsonObject miaucifer = json.getAsJsonArray("zeilen").get(0).getAsJsonObject();   // tier_id 1
		assertFalse(miaucifer.get("vermittelt").getAsBoolean());
	}

	@Test
	void nullWertTest() throws SQLException {
		JsonObject json = lade("tierheim_nerd", "tiere");
		JsonObject nullTest = json.getAsJsonArray("zeilen").get(4).getAsJsonObject();     // tier_id 5
		assertTrue(nullTest.has("klasse"));                 // Schluessel ist da ...
		assertTrue(nullTest.get("klasse").isJsonNull());    // ... mit dem Wert null
	}
	
	@TempDir 
	Path tmp;
	
	@Test
	void speicherTest() throws IOException {
		Path ziel = tmp.resolve("test.json");
		JsonSpeichern.speichern("{\"a\":1}", ziel);
		assertTrue(Files.exists(ziel));
		// Datei ist formatiert (Einrueckung) → Inhalt vergleichen, nicht den Text
		assertEquals(JsonParser.parseString("{\"a\":1}"), JsonParser.parseString(Files.readString(ziel)));
	}
}
