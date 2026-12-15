package gui;

import javax.swing.*;

import db.DataAccessException;

import java.awt.*;

public class MainUI extends JFrame {
	private JTabbedPane tabbedPane;
	private PatientUI patientUI;
	private ReservationMainPanel reservationMainPanel;
	private JournalUI journalUI;
	private TreatmentUI treatmentUI;
	
	
	public MainUI() throws DataAccessException {
			// Vinduesopsætning
			setTitle("Skønne Fødder - Kliniksystem");
			setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
			setSize(1150, 750); setLocationRelativeTo(null); // Centrerer vinduet på skærmen
		
			initComponents();
	}

	private void initComponents() throws DataAccessException {
		tabbedPane = new JTabbedPane();
		tabbedPane.setFont(new Font("SansSerif", Font.BOLD, 13));
	
		// 1. FANEBLAD: Reservationer (UC1 - Opret reservation)
		reservationMainPanel = new ReservationMainPanel();
		tabbedPane.addTab("📅 Booking & Reservationer", reservationMainPanel);

		// 2. FANEBLAD: Patientstyring (UC2 - Klar til PatientUI)
		patientUI = new PatientUI();
		tabbedPane.addTab("👤 Patienter", patientUI);

		// 3. FANEBLAD: Journaler (UC3 - Journalnotater)
		//createPlaceholderPanel( "Journalstyring (UC3)", "Her integreres JournalUI til historik, behandlingsoversigt og notater." );
//		journalUI = new JournalUI();
//		tabbedPane.addTab("📋 Journaler", journalUI);
		
		treatmentUI = new TreatmentUI();
		tabbedPane.addTab("🩺 Behandling", treatmentUI);

		// 4. FANEBLAD: Stamdata (Behandlinger & Medarbejdere)
		JPanel stamdataPanel = createPlaceholderPanel( "Ydelser & Medarbejdere", "Oversigt over klinikkens behandlinger, priser, varighed og behandlere." );
		tabbedPane.addTab("🛠️ Stamdata", stamdataPanel);
	
		// Tilføj fanebladskontrollen til hovedvinduet
		add(tabbedPane, BorderLayout.CENTER);
	}

	private JPanel createPlaceholderPanel(String title, String description) {
		JPanel pnl = new JPanel(new GridBagLayout());
		GridBagConstraints gbc = new GridBagConstraints();
		gbc.gridx = 0;
		gbc.gridy = 0;
		gbc.insets = new Insets(10, 10, 10, 10);
		JLabel lblTitle = new JLabel(title);
		lblTitle.setFont(new Font("SansSerif", Font.BOLD, 18));
		pnl.add(lblTitle, gbc);
		gbc.gridy = 1;
		JLabel lblDesc = new JLabel(description);
		lblDesc.setFont(new Font("SansSerif", Font.ITALIC, 14));
		lblDesc.setForeground(Color.GRAY); pnl.add(lblDesc, gbc); return pnl;
	}

	public static void main(String[] args) {
		// Sæt operativsystemets native Look and Feel for bedre brugervenlighed (FURPS+)
		try {
			UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
		} catch (Exception ignored) {} 
		// Kør GUI på Event Dispatch Thread
		SwingUtilities.invokeLater(() -> {
			MainUI mainFrame = null;
			try {
				mainFrame = new MainUI();
			} catch (DataAccessException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}
			mainFrame.setVisible(true);
		});
	}
}
	
