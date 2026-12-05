package logik_Controller;

import java.awt.EventQueue;

import gui_View.DbViewerFrame;

/**
 * Einstiegspunkt des MySQL-DBViewers.
 * <p>
 * Verantwortung (SRP): erzeugt Fenster und Controller und startet die
 * Anwendung (Composition Root). Enthaelt selbst keine Logik.
 */
public class DbViewerMain {

	/**
	 * Startet die Anwendung im Event Dispatch Thread (EDT), damit alle
	 * Swing-Komponenten im richtigen Thread erzeugt werden.
	 *
	 * @param args Kommandozeilenargumente (werden nicht verwendet)
	 */
	public static void main(String[] args) {
		EventQueue.invokeLater(() -> new DBViewerController(new DbViewerFrame()).start());
	}
}
