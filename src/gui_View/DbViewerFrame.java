package gui_View;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.util.List;
import java.util.function.Consumer;

import javax.swing.JFrame;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableModel;

/**
 * Hauptfenster des DBViewers.
 * <p>
 * Verantwortung (SRP): reine Darstellung. Links eine Liste der Tabellennamen,
 * in der Mitte eine {@link JTable} mit dem Tabelleninhalt.
 * Das Fenster kennt weder JDBC noch SQL: Daten bekommt es von aussen
 * ({@link #showTableNames}, {@link #showTableData}), und Benutzeraktionen
 * meldet es ueber Listener weiter (z. B. an einen Controller).
 */
public class DbViewerFrame extends JFrame {

	private static final long serialVersionUID = 1L;

	private JPanel contentPane;
	private JList<String> tabellenListe;
	private JTable tabelle;

	/**
	 * Erstellt das Fenster (noch unsichtbar, ohne Daten).
	 */
	public DbViewerFrame() {
		initGUI();
	}

	private void initGUI() {
		setTitle("MySQL Database Viewer");
		setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		setBounds(100, 100, 900, 550);
		contentPane = new JPanel();
		contentPane.setBorder(new EmptyBorder(5, 5, 5, 5));
		contentPane.setLayout(new BorderLayout(5, 5));
		setContentPane(contentPane);

		tabellenListe = new JList<>();
		JScrollPane listScroll = new JScrollPane(tabellenListe);
		listScroll.setPreferredSize(new Dimension(180, 0));
		contentPane.add(listScroll, BorderLayout.WEST);

		tabelle = new JTable();
		contentPane.add(new JScrollPane(tabelle), BorderLayout.CENTER);
	}

	/**
	 * Fragt den Benutzer nach dem Datenbanknamen.
	 *
	 * @param baseUrl Server-URL, die im Dialog angezeigt wird
	 * @return der eingegebene Name oder {@code null}, wenn abgebrochen wurde
	 */
	public String askDatabaseName(String baseUrl) {
		return JOptionPane.showInputDialog(this,
				"Bitte geben Sie den Datenbanknamen ein",
				"Aktuelle Datenbanklokation: " + baseUrl,
				JOptionPane.QUESTION_MESSAGE);
	}

	/**
	 * Zeigt die Tabellennamen in der linken Liste an und leert die JTable.
	 *
	 * @param tableNames die anzuzeigenden Tabellennamen
	 */
	public void showTableNames(List<String> tableNames) {
		tabellenListe.setListData(tableNames.toArray(new String[0]));
		tabelle.setModel(new DefaultTableModel());
	}

	/**
	 * Zeigt den Inhalt einer Tabelle im zentralen Bereich an.
	 *
	 * @param model das fertige TableModel (Spalten + Zeilen)
	 */
	public void showTableData(TableModel model) {
		tabelle.setModel(model);
	}

	/**
	 * Zeigt eine Fehlermeldung in einem Dialog.
	 *
	 * @param message die Meldung
	 */
	public void showError(String message) {
		JOptionPane.showMessageDialog(this, message, "Fehler", JOptionPane.ERROR_MESSAGE);
	}

	/**
	 * Registriert einen Listener, der den Namen der angeklic
	 * kten Tabelle erhaelt.
	 *
	 * @param consumer bekommt den ausgewaehlten Tabellennamen
	 */
	public void onTableSelected(Consumer<String> consumer) {
		tabellenListe.addListSelectionListener(e -> {
			if (e.getValueIsAdjusting()) return;
			String tabellenName = tabellenListe.getSelectedValue();
			if (tabellenName != null) consumer.accept(tabellenName);
		}); 
	}
}
