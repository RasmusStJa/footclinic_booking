package gui;

import javax.swing.*;
import java.util.List;
import java.util.ArrayList;

import javax.swing.Box;

import controller.*;
import db.*;
import model.*;
import java.awt.*;
import java.time.LocalDate;

public class JournalUI extends JPanel implements PanelSetup{
	private ReservationController reservationCtrl;
	private PatientController patientCtrl;
	private JournalController journalCtrl;
	
	private Patient patient;
	
	private Reservation reservation;
	private int resIndex;
	
	private JLabel patientLabel;
	private JComboBox<Patient> patientCombo;
	
	private LocalDate currentDate;
	private ArrayList<Reservation> currentReservations;
	
	private static final long serialVersionUID = 1L;
	private JPanel leftPanel;
	private GridBagConstraints gbcLeft;
	private JPanel rightPanel;
	private GridBagConstraints gbcRight;
	private JPanel centerPanel;
	private GridBagConstraints gbcCenter;
	private JTextArea journalText;
	private JPanel topPanel;
	private JPanel bottomPanel;
	private GridBagConstraints gbcBottom;
	private JLabel dateLabel;
	
	private JButton NextBtn;
	private JButton PrevBtn;
	private JButton SaveBtn;

	/**
	 * Create the panel.	
	 */
	public JournalUI(){
		try {
			reservationCtrl = new ReservationController();
			patientCtrl = new PatientController();
			journalCtrl = new JournalController();
		} catch (DataAccessException e) {
			Popup.error(this, "Kunne ikke forbinde til databasen ved opstart: "+e.getMessage());
		}
		
		//list patients
		//list reservations
		//open journal entry
		
        initComponents();
        setupLayout();
        setupListeners();
        
        getReservation();
        updateJournal();
	}

	@Override
	public void initComponents() {
		resIndex = 0;
		currentDate = LocalDate.now();
		currentReservations = new ArrayList<Reservation>();
		
		patientLabel = new JLabel("Patienter:");
		patientCombo = new JComboBox<Patient>();
		
		leftPanel = new JPanel(new GridBagLayout());
		rightPanel = new JPanel(new GridBagLayout());
		GridBagLayout gbl_centerPanel = new GridBagLayout();
		gbl_centerPanel.rowWeights = new double[]{0.0, 1.0};
		gbl_centerPanel.columnWeights = new double[]{1.0};
		centerPanel = new JPanel(gbl_centerPanel);
		topPanel = new JPanel();
		bottomPanel = new JPanel();
		
		gbcLeft = new GridBagConstraints();
		gbcRight = new GridBagConstraints();
		gbcCenter = new GridBagConstraints();
		gbcBottom = new GridBagConstraints();
		
		journalText = new JTextArea();
		journalText.setFont(new Font("Tahoma", Font.PLAIN, 13));
		
		dateLabel = new JLabel(currentDate.toString());
		
		PrevBtn = new JButton("Tilbage");
		NextBtn = new JButton("Næste");
		SaveBtn = new JButton("Gem");
		
		loadDataFromDatabase();
	}
	
	private boolean isLoading = false;
	
	private void loadDataFromDatabase() {
        if (reservationCtrl == null || patientCtrl == null) return;
        isLoading = true; // prevents listener events
        try {
            patientCombo.removeAllItems();
            patientCtrl.getAllPatients().forEach(p -> patientCombo.addItem(p));
        } catch (DataAccessException e) {
            Popup.error(this, "Fejl ved indlæsning af stamdata fra databasen: " + e.getMessage());
        } finally {
        	isLoading = false; // opens for listener events again
        }
    }

	@Override
	public void setupLayout() {
		setLayout(new BorderLayout());
		
		topPanel.add(patientLabel);
		topPanel.add(patientCombo);
		add(topPanel, BorderLayout.NORTH);
		
		topPanel.add(dateLabel);
		
		gbcLeft.anchor = GridBagConstraints.SOUTHWEST;
		gbcLeft.insets = new Insets(0, 10, 10, 10);
		leftPanel.add(PrevBtn, gbcLeft);
		add(leftPanel, BorderLayout.WEST);
		
		gbcRight.anchor = GridBagConstraints.SOUTHEAST;
		gbcRight.insets = new Insets(0, 10, 10, 10);
		rightPanel.add(NextBtn, gbcRight);
		add(rightPanel, BorderLayout.EAST);
		
		gbcCenter.anchor = GridBagConstraints.CENTER;
		gbcCenter.insets = new Insets(0, 10, 10, 10);
		add(centerPanel, BorderLayout.CENTER);
		
		GridBagConstraints gbc_textArea = new GridBagConstraints();
		gbc_textArea.fill = GridBagConstraints.BOTH;
		gbc_textArea.gridx = 0;
		gbc_textArea.gridy = 1;
		centerPanel.add(journalText, gbc_textArea);
		
		gbcBottom.anchor = GridBagConstraints.SOUTH;
		gbcBottom.insets = new Insets(0, 10, 10, 10);
		bottomPanel.add(SaveBtn, gbcBottom);
		add(bottomPanel, BorderLayout.SOUTH);
	}

	@Override
	public void setupListeners() {
		SaveBtn.addActionListener(e -> save() );
		NextBtn.addActionListener(e -> getNextReservation() );
		PrevBtn.addActionListener(e -> getPreviousReservation() );
		patientCombo.addActionListener(e -> {
			if (!isLoading) {
				onPatientSelected();
			}
		});
	}
	
	private void save() {
		if (reservation == null) {
			Popup.warning(this, "Der er ingen aktiv reservation valgt at gemme journal for");
			return;
		}
		try {
			journalCtrl.informationJournalEntry(reservation);
			journalCtrl.updateJournalEntry(journalText.getText());
			journalCtrl.confirmJournalEntry(reservation);
			
			Popup.info(this, "Journalnotat gemt i databasen!");
		} catch (DataAccessException e) {
			Popup.error(this, "Fejl ved gemning af journalnotat: " + e.getMessage());
		}
	}
	
	private void onPatientSelected() {
		Patient selectedPatient = (Patient) patientCombo.getSelectedItem();
		if (selectedPatient == null || reservationCtrl == null) return;
		
		try {
			List<Reservation> patientReservations = reservationCtrl.getUpcomingReservationsByPatient(selectedPatient.getId());
			if (patientReservations != null && !patientReservations.isEmpty()) {
				Reservation nextRes = patientReservations.get(0);
				this.currentDate = nextRes.getDate();
				this.resIndex = 0;
				this.dateLabel.setText(currentDate.toString());
				getReservation();
				updateJournal();
			} else {
				Popup.info(this, "Patienten har ingen kommende reservationer");
				this.reservation = null;
				updateJournal();
			}
		} catch (DataAccessException e) {
			Popup.error(this, "Fejl ved hentning af patientens reservationer: " + e.getMessage());
		}
	}
	
	private void getReservation() {
		try {
			Patient selectedPatient = (Patient) patientCombo.getSelectedItem();
			if (reservationCtrl != null) {
				List<Reservation>allDateRes = reservationCtrl.getReservationsForDate(currentDate);
				
				if (selectedPatient != null && allDateRes != null) {
					currentReservations = new ArrayList<>();
					for (Reservation r : allDateRes) {
						if (r.getPatient() != null && r.getPatient().getId() == selectedPatient.getId()) {
							currentReservations.add(r);
						}
					}
				} else {
					currentReservations = new ArrayList<>(allDateRes);
				}
			}
			if (currentReservations != null && !currentReservations.isEmpty() && resIndex >= 0 && resIndex < currentReservations.size()) {
				reservation = currentReservations.get(resIndex);
				journalCtrl.getJournalEntry(reservation);
			} else {
				reservation = null;
			}
		} catch (DataAccessException e) {
			Popup.error(this, "Kunne ikke tilgå databasen: " + e.getMessage());
		}
	}
	
	private void getNextReservation() {
		if (currentReservations != null && !currentReservations.isEmpty() && resIndex < currentReservations.size() - 1) {
			resIndex++;
		} else {
			currentDate = currentDate.plusDays(1);
			resIndex = 0;
		}
		dateLabel.setText(currentDate.toString());
		getReservation();
		updateJournal();
	}
	
	private void getPreviousReservation() {
		if (currentReservations != null && !currentReservations.isEmpty() && resIndex > 0) {
			resIndex--;
		} else {
			currentDate = currentDate.minusDays(1);
			resIndex = 0;
		}
		dateLabel.setText(currentDate.toString());
		getReservation();
		updateJournal();
	}
	
	void updateJournal() {
		if (reservation == null) {
			journalText.setText("ingen reservationer fundet for den valgte dato");
			journalText.setEditable(false);
			return;
		}
		
		journalText.setEditable(true);
		journalCtrl.informationJournalEntry(reservation);
		journalText.setText(journalCtrl.getNotes());
	}
}
