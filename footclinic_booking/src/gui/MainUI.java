package gui;

import javax.swing.*;
import java.awt.*;

public class MainUI extends JFrame {
	private JTabbedPane tabbedPane;
	private ReservationMainPanel reservationMainPanel;
	
	public MainUI() {
			// Vinduesopsætning
			setTitle("Skønne Fødder - Kliniksystem");
			setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
			setSize(1150, 750); setLocationRelativeTo(null); // Centrerer vinduet på skærmen
		
			initComponents();
	}

	private void initComponents() {
		tabbedPane = new JTabbedPane();
		tabbedPane.setFont(new Font("SansSerif", Font.BOLD, 13));
	
		// 1. FANEBLAD: Reservationer (UC1 - Opret reservation)
		reservationMainPanel = new ReservationMainPanel();
		tabbedPane.addTab("📅 Booking & Reservationer", reservationMainPanel);

		// 2. FANEBLAD: Patientstyring (UC2 - Klar til PatientUI)
		JPanel patientPanel = createPlaceholderPanel( "Patientstyring (UC2)", "Her integreres PatientUI til søgning, oprettelse og opdatering af patienter." );
		tabbedPane.addTab("👤 Patienter", patientPanel);

		// 3. FANEBLAD: Journaler (UC3 - Journalnotater)
		JPanel journalPanel = createPlaceholderPanel( "Journalstyring (UC3)", "Her integreres JournalUI til historik, behandlingsoversigt og notater." );
		tabbedPane.addTab("📋 Journaler", journalPanel);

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
			MainUI mainFrame = new MainUI();
			mainFrame.setVisible(true);
		});
	}
}
	
