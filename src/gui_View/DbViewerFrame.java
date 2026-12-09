package gui_View;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.event.MouseEvent;
import java.io.File;
import java.nio.file.Path;
import java.util.List;
import java.util.function.Consumer;

import javax.swing.JButton;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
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
	private JButton jsonSpeichern;
	private JTextField dbField;
	private JButton dbLaden;
	/** Titeltext ueber der Liste, solange keine Datenbank geladen ist. */
	private static final String KEINE_DB = "(keine Datenbank)";
	private final JLabel dbTitel = new JLabel(KEINE_DB);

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
		listScroll.setColumnHeaderView(dbTitel);
		tabelle = new JTable();
		tabelle.setTableHeader(new JTableHeader(tabelle.getColumnModel()) {
			@Override
			public String getToolTipText(MouseEvent e) {
				int view = columnAtPoint(e.getPoint());
				if (view < 0) return null;                                  // Maus ueber keiner Spalte
				int model = getTable().convertColumnIndexToModel(view);     // Spalten sind verschiebbar
				return getTable().getModel().getColumnClass(model).getSimpleName();
			}
		});
		tabelle.setAutoCreateRowSorter(true);
		contentPane.add(new JScrollPane(tabelle), BorderLayout.CENTER);
		JPanel oberePanel = new JPanel();
		JLabel dbLabel = new JLabel("Datenbank: ");
		oberePanel.add(dbLabel);
		dbField = new JTextField("", 20);
		oberePanel.add(dbField);
		dbLaden = new JButton("Tabellen laden");
		oberePanel.add(dbLaden);
		jsonSpeichern = new JButton("JSON speichern");
		oberePanel.add(jsonSpeichern);
		contentPane.add(oberePanel,  BorderLayout.NORTH);
	}

	/**
	 * @return der im Textfeld eingegebene Datenbankname, ohne Leerzeichen am Rand
	 */
	public String getDatenbank() {
		return dbField.getText().trim();
	}

	/**
	 * Zeigt den Namen der geladenen Datenbank als Titel ueber der Tabellenliste.
	 *
	 * @param name Name der Datenbank oder {@code null}, wenn keine geladen ist
	 */
	public void showDatenbank(String name) {
		dbTitel.setText(name == null ? KEINE_DB : name);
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
	 * @param json JSON-Text mit Spalten und Zeilen
	 */
	public void showTableData(String json) {
		TableModel model = JsonToTable.toTable(json);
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
	 * Registriert einen Listener, der den Namen der angeklickten Tabelle erhaelt.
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
	
	/**
	 * Registriert die Aktion fuer den Button „JSON speichern“.
	 *
	 * @param aktion wird bei jedem Klick ausgefuehrt
	 */
	public void onSpeichern(Runnable aktion) {
		jsonSpeichern.addActionListener(e -> aktion.run());
	}

	/**
	 * Fragt mit einem Speichern-Dialog nach dem Zielpfad.
	 *
	 * @param ordner   Startordner des Dialogs
	 * @param fileName vorgeschlagener Dateiname ohne Endung (z. B. der Tabellenname)
	 * @return der gewaehlte Pfad oder {@code null}, wenn abgebrochen wurde
	 */
	public Path askSpeicherort(Path ordner, String fileName) {
		JFileChooser fch = new JFileChooser(ordner.toFile());
		fch.setSelectedFile(new File(fileName + ".json"));
		if (fch.showSaveDialog(contentPane) != JFileChooser.APPROVE_OPTION) return null;
		else return fch.getSelectedFile().toPath();
	}
	
	/**
	 * Registriert die Aktion fuer den Button „Tabellen laden“.
	 *
	 * @param aktion wird bei jedem Klick ausgefuehrt
	 */
	public void onLaden(Runnable aktion) {
		dbLaden.addActionListener(e -> aktion.run());
	}
}
