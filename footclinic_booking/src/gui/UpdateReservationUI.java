package gui;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;
import java.util.List;

import controller.ReservationController;
import db.DataAccessException;
import model.Employee;
import model.Patient;
import model.Reservation;
import model.Treatment;

//LGoodDatePicker
import com.github.lgooddatepicker.components.DatePicker;
import com.github.lgooddatepicker.components.DatePickerSettings; 

public class UpdateReservationUI extends JPanel implements PanelSetup {
	private ReservationController resCtrl;
	
	private JTextField txtSearchPhone;
	private JButton btnSearch;
	private JTable tblReservations;
	private DefaultTableModel tableModel;
	private List<Reservation> upcomingReservations;
	
	private JComboBox<Treatment> comboTreatment;
	private JComboBox<Employee> comboEmployee;
	private DatePicker datePicker;
	private DayCalendarPanel dayCalendarPanel;
	private JTextArea txtSummary;
	private JButton btnSaveUpdate;
	private JButton btnCancel;
	private boolean isUpdatingForm = false;
	
	public UpdateReservationUI(ReservationController resCtrl) {
		try {
			this.resCtrl = new ReservationController();
		} catch (DataAccessException e) {
			Popup.error(this, "Kunne ikke forbinde til databasen ved opstart: " + e.getMessage());
		}
		initComponents();
		setupLayout();
		setupListeners();
	}

	@Override
	public void initComponents() {
		txtSearchPhone = new JTextField(12);
		btnSearch = new JButton("Søg Patient");
		
		String[] columnNames = {"ID", "Dato", "Tid", "Behandler", "Ydelse", "Status"};
		tableModel = new DefaultTableModel(columnNames, 0) {
			@Override
			public boolean isCellEditable(int row, int column) {
				return false; // table can't be modified directly
			}
		};
		tblReservations = new JTable(tableModel);
		tblReservations.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
		
		comboTreatment = new JComboBox<>();
		comboEmployee = new JComboBox<>();
		
		DatePickerSettings settings = new DatePickerSettings();
		settings.setFormatForDatesCommonEra("yyyy-MM-dd");
		datePicker = new DatePicker(settings);
		
		txtSummary = new JTextArea(8, 25);
		txtSummary.setEditable(false);
		
		btnSaveUpdate = new JButton("Gem ændringer");
		btnSaveUpdate.setEnabled(false); // only activate when a reservation is chosen
		btnCancel = new JButton("Nulstil");
		
		dayCalendarPanel = new DayCalendarPanel(resCtrl, () -> updateSummary());
		
		loadInitialData();
	}

	@Override
	public void setupLayout() {
		setLayout(new BorderLayout(10, 10));
		
		// TOP: Search and choose reservation
		JPanel topPanel = new JPanel(new BorderLayout(5, 5));
		topPanel.setBorder(BorderFactory.createTitledBorder("1. Søg patient og vælg reservation til opdatering"));
		
		JPanel searchBar = new JPanel(new FlowLayout(FlowLayout.LEFT));
		searchBar.add(new JLabel("Patient Tlf:"));
		searchBar.add(txtSearchPhone);
		searchBar.add(btnSearch);
		topPanel.add(searchBar, BorderLayout.NORTH);
		
		JScrollPane tableScroll = new JScrollPane(tblReservations);
		tableScroll.setPreferredSize(new Dimension(800, 120));
		topPanel.add(tableScroll, BorderLayout.CENTER);
		
		add(topPanel, BorderLayout.NORTH);
		
		// CENTER: Form = LEFT, Calendar = MIDDLE, Resume = RIGHT
		JPanel centerPanel = new JPanel(new GridBagLayout());
		GridBagConstraints gbc = new GridBagConstraints();
		gbc.insets = new Insets(5, 5, 5, 5);
		gbc.fill = GridBagConstraints.BOTH;
		
		//FORMPANEL: LEFT
		JPanel formPanel = new JPanel(new GridBagLayout());
		formPanel.setBorder(BorderFactory.createTitledBorder("2. Rediger oplysninger"));
		GridBagConstraints fGbc = new GridBagConstraints();
		fGbc.insets = new Insets(5, 5, 5, 5);
		fGbc.fill = GridBagConstraints.HORIZONTAL;
		fGbc.gridx = 0;
		fGbc.gridy = 0;
		
		formPanel.add(new JLabel("Vælg ny ydelse:"), fGbc);
		fGbc.gridy++;
		formPanel.add(comboTreatment, fGbc);
		formPanel.add(new JLabel("Vælg ny behandler:"), fGbc);
		fGbc.gridy++;
		formPanel.add(comboEmployee, fGbc);
		formPanel.add(new JLabel("Vælg ny dato:"), fGbc);
		fGbc.gridy++;
		formPanel.add(datePicker, fGbc);
		
		gbc.gridx = 0;
		gbc.gridy = 0;
		gbc.weightx = 0.25;
		gbc.weighty = 1.0;
		centerPanel.add(formPanel, gbc);
		
		// CALENDAR: MIDDLE
		gbc.gridx = 1;
		gbc.weightx = 0.5;
		centerPanel.add(dayCalendarPanel, gbc);
		
		// RESUME: RIGHT
		JPanel rightPanel = new JPanel(new BorderLayout(5, 5));
		rightPanel.setBorder(BorderFactory.createTitledBorder("3. Bekræft Opdatering"));
		rightPanel.add(new JScrollPane(txtSummary), BorderLayout.CENTER);
		
		JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
		btnPanel.add(btnCancel);
		btnPanel.add(btnSaveUpdate);
		rightPanel.add(btnPanel, BorderLayout.SOUTH);
		
		gbc.gridx = 2;
		gbc.weightx = 0.25;
		centerPanel.add(rightPanel, gbc);
		
		add(centerPanel, BorderLayout.CENTER);
	}
	
	@Override
	public void setupListeners() {
		btnSearch.addActionListener(e -> searchReservations());
		txtSearchPhone.addActionListener(e -> searchReservations());
		
		tblReservations.getSelectionModel().addListSelectionListener(e -> {
			if (!e.getValueIsAdjusting()) {
				int selectedRow = tblReservations.getSelectedRow();
				if (selectedRow >= 0 && upcomingReservations != null && selectedRow < upcomingReservations.size()) {
					Reservation selectedRes = upcomingReservations.get(selectedRow);
					loadReservationIntoForm(selectedRes);
				}
			}
		});
		
		datePicker.addDateChangeListener(event -> {
			if (event.getNewDate() != null) {
				refreshCalendar();
			}
		});
		comboEmployee.addActionListener(e -> refreshCalendar());
		comboTreatment.addActionListener(e -> refreshCalendar());
		
		btnSaveUpdate.addActionListener(e -> saveUpdate());
		btnCancel.addActionListener(e -> resetForm());
	}
	
	private void searchReservations() {
		String phone = txtSearchPhone.getText().trim();
		if (phone.isEmpty()) {
			Popup.warning(this, "Indtast venligst et telefonnummer for at søge.");
			return;
		}
		
		try {
			Patient p = resCtrl.findPatient(phone);
			if (p == null) {
				Popup.warning(this, "Ingen patient fundet med tlf: " + phone);
				return;
			}
			
			upcomingReservations = resCtrl.getUpcomingReservationsByPatient(p.getId());
			tableModel.setRowCount(0);
			
			for (Reservation r : upcomingReservations) {
				tableModel.addRow(new Object[] {
						r.getReservationId(),
						r.getDate(),
						r.getStartTime(),
						r.getEmployee() != null ? r.getEmployee().getName() : "",
						r.getTreatment() != null ? r.getTreatment().getName() : "",
						r.getStatusString()
				});
			}
			
			if (upcomingReservations.isEmpty()) {
				Popup.info(this, "Patienten har ingen kommende reservationer.");
			}
		} catch (DataAccessException ex) {
			Popup.error(this, "Databasefejl ved søgning: " + ex.getMessage());
		}
	}
	
	private void loadReservationIntoForm(Reservation r) {
		if (r == null) return;
		
		isUpdatingForm = true;
		try {
			resCtrl.selectReservationToUpdate(r);
			
			if ( r.getEmployee() != null) {
				for (int i = 0; i < comboEmployee.getItemCount(); i++) {
					Employee e = comboEmployee.getItemAt(i);
					if (e != null && e.getId() == r.getEmployee().getId()) {
						comboEmployee.setSelectedIndex(i);
						break;
					}
				}
			}
			
			if (r.getTreatment() != null) {
				for (int i = 0; i < comboTreatment.getItemCount(); i++) {
					Treatment t = comboTreatment.getItemAt(i);
					if (t != null && t.getTreatmentId() == r.getTreatment().getTreatmentId()) {
						comboTreatment.setSelectedIndex(i);
						break;
					}
				}
			}
			
			if (r.getDate() != null) {
				datePicker.setDate(r.getDate());
			}
			
			btnSaveUpdate.setEnabled(true);
		} finally {
			isUpdatingForm = false;
		}
		
		refreshCalendar();
		updateSummary();
	}
	
	private void refreshCalendar() {
		if (isUpdatingForm) {
			return;
		}
		
		LocalDate date = datePicker.getDate();
		Employee emp = (Employee) comboEmployee.getSelectedItem();
		Treatment treat = (Treatment) comboTreatment.getSelectedItem();
		if (date != null && emp != null) {
			dayCalendarPanel.updateCalendar(date, List.of(emp), treat);
		}
	}
	
	private void updateSummary() {
		Reservation r = resCtrl.getCurrentReservation();
		if (r == null) {
			txtSummary.setText("Ingen reservation valgt");
			return;
		}
		
		StringBuilder sb = new StringBuilder();
		sb.append("=== OPDATER RESERVATION (ID: ").append(r.getReservationId()).append(") === \n\n");
		if (r.getPatient() != null) sb.append("Patient: ").append(r.getPatient().getName()).append("\n");
		if (r.getEmployee() != null) sb.append("Behandler: ").append(r.getEmployee().getName()).append("\n");
		if (r.getTreatment() != null) sb.append("Ydelse: ").append(r.getTreatment().getName()).append("\n");
		if (r.getDate() != null) sb.append("Dato: ").append(r.getDate()).append("\n");
		if (r.getStartTime() != null) sb.append("Starttid: ").append(r.getStartTime()).append("\n");
		
		txtSummary.setText(sb.toString());
	}
	
	private void saveUpdate() {
		try {
			boolean success = resCtrl.confirmUpdateReservation();
			if (success) {
				Popup.info(this, "Reservationen blev opdateret og gemt i databasen!");
				resetForm();
			} else {
				Popup.warning(this, "Kunne ikke opdatere reservationen. Tjek om det valgte tidspunkt er ledigt.");
			}
		} catch(DataAccessException ex) {
			Popup.error(this, "Databasefejl ved gemning: " + ex.getMessage());
		}
	}
	
	private void loadInitialData() {
		try {
			comboTreatment.removeAllItems();
			for (Treatment t : resCtrl.getAllTreatments()) {
				comboTreatment.addItem(t);
			}
			
			comboEmployee.removeAllItems();
			for (Employee e : resCtrl.getAllEmployees()) {
				if ("Behandler".equalsIgnoreCase(e.getType())) {
					comboEmployee.addItem(e);
				}
			}
		} catch (DataAccessException e) {
			Popup.error(this, "Fejl ved indlæsning af stamdata: " + e.getMessage());
		}
	}
	
	private void resetForm() {
		isUpdatingForm = true;
		
		try {
			tableModel.setRowCount(0);
			tblReservations.clearSelection();
			if (upcomingReservations != null) {
				upcomingReservations.clear();
			}
			
			txtSearchPhone.setText("");
			txtSummary.setText("Ingen reservationer er valgt");
			
//			comboTreatment.setSelectedIndex(-1);
//			comboEmployee.setSelectedIndex(-1);
			datePicker.setDate(null);
			
			if (dayCalendarPanel != null) {
				dayCalendarPanel.updateCalendar(null, null, null);
			}
			
			btnSaveUpdate.setEnabled(false);
			if (resCtrl != null) resCtrl.cancelReservation();
		} finally {
			isUpdatingForm = false;
		}
	}
}
