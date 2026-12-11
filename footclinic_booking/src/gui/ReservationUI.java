package gui;

import controller.ReservationController;
import model.Patient;
import model.Employee;
import model.Treatment;
import model.Reservation;
import db.DataAccessException;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

// LGoodDatePicker
import com.github.lgooddatepicker.components.DatePicker;
import com.github.lgooddatepicker.components.DatePickerSettings;
import com.github.lgooddatepicker.optionalusertools.DateChangeListener;
import com.github.lgooddatepicker.zinternaltools.DateChangeEvent;

/**
 * Brugerflade til Opret Reservation (UC1).
 * Anvender GridBagLayout.
 */
public class ReservationUI extends JPanel implements PanelSetup{

    private ReservationController resCtrl;

    // GUI Komponenter - Indtastning
    private JTextField txtPhone;
    private JButton btnSearchPatient;
    private JLabel lblPatientInfo;

    private JComboBox<Employee> comboEmployee;
    private JComboBox<Treatment> comboTreatment;
    private DatePicker datePicker;
    private JComboBox<String> comboTime;

    private DayCalendarPanel dayCalendarPanel;
    
    // GUI Komponenter - Resume & Handlinger
    private JTextArea txtSummary;
    private JButton btnConfirm;
    private JButton btnCancel;

    public ReservationUI(ReservationController resCtrl) {
    	this.resCtrl = resCtrl;
    	initComponents();
    	setupLayout();
    	setupListeners();
    }
    
    public ReservationUI() {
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
    	// Trin 1: Patient oplysninger
    	txtPhone = new JTextField(10);
    	btnSearchPatient = new JButton("Søg Patient");
    	lblPatientInfo = new JLabel("Ingen patient valgt", SwingConstants.LEFT);
    	lblPatientInfo.setForeground(Color.GRAY);

    	// Trin 2 & 3: Behandler og Ydelse
    	comboEmployee = new JComboBox<>();
    	comboTreatment = new JComboBox<>();

    	// Trin 4: Dato (Dagens dato som standard)
    	DatePickerSettings dateSettings = new DatePickerSettings();
    	dateSettings.setFormatForDatesCommonEra("yyyy-MM-dd");
    	datePicker = new DatePicker(dateSettings);
    	dateSettings.setVetoPolicy(date -> !date.isBefore(LocalDate.now()));
    	datePicker.setDateToToday();
    	
    	// NOTE: comboTime er midlertidigt udkommenteret indtil kalenderen er 100% testet
    	// comboTime = new JComboBox<>(new String[]{"08:00", "08:30", "09:00", "09:30", "10:00", "10:30", "11:00", "11:30", "12:00", "12:30", "13:00", "13:30", "14:00", "14:30", "15:00", "15:30", "16:00", "16:30"});

    	// Dagskalender-panel med callback
    	dayCalendarPanel = new DayCalendarPanel(resCtrl, () -> {
    		Reservation draft = resCtrl.getCurrentReservation();
    		updateSummary();
    		if (draft != null) {
    			if (draft.getEmployee() != null) {
    				comboEmployee.setSelectedItem(draft.getEmployee());
    			}
    			// UDTESTER KALENDER: comboTime opdatering er udkommenteret for nu
    			// if (draft.getStartTime() != null) {
    			// comboTime.setSelectedItem(draft.getStartTime().toString());
    			// } updateSummary();
    		}
    	});

    	// Trin 5: Resumé & Knapper
    	txtSummary = new JTextArea();
    	txtSummary.setEditable(false);
    	txtSummary.setFont(new Font("Monospaced", Font.PLAIN, 12));
    	txtSummary.setBackground(new Color(248, 249, 250));
    	txtSummary.setMargin(new Insets(10, 10, 10, 10));
    	btnConfirm = new JButton("Bekræft & Gem");
    	btnConfirm.setBackground(new Color(46, 125, 50));
    	btnConfirm.setForeground(Color.BLACK);
    	btnConfirm.setFont(new Font("SansSerif", Font.BOLD, 12));
    	btnCancel = new JButton("Nulstil");
    	
    	loadDataFromDatabase();
    	refreshCalendar();
    }

    private void loadDataFromDatabase() {
        if (resCtrl == null) return;
        try {
            comboEmployee.removeAllItems();
            List<Employee> employees = resCtrl.getAllEmployees();
            for (Employee e : employees) {
                if ("Behandler".equalsIgnoreCase(e.getType())) {
                    comboEmployee.addItem(e);
                }
            }

            comboTreatment.removeAllItems();
            List<Treatment> treatments = resCtrl.getAllTreatments();
            for (Treatment t : treatments) {
                comboTreatment.addItem(t);
            }
        } catch (DataAccessException e) {
        	Popup.error(this, "Fejl ved indlæsning af stamdata fra databasen: " + e.getMessage());
        }
    }
    
    @Override
    public void setupLayout() {
    	setLayout(new BorderLayout(10, 10));
    	
    	// --- VENSTRE SIDE: FORMULAR ---
    	JPanel pnlForm = new JPanel(new GridBagLayout());
    	pnlForm.setPreferredSize(new Dimension(290, 0));
    	pnlForm.setBorder(BorderFactory.createTitledBorder("1. Booking Oplysninger"));
    	GridBagConstraints gbc = new GridBagConstraints();
    	gbc.fill = GridBagConstraints.HORIZONTAL;
    	gbc.insets = new Insets(5, 5, 5, 5);
    	gbc.weightx = 1.0; gbc.weighty = 0.0; int y = 0; // Patient søgning
    	gbc.gridx = 0; gbc.gridy = y++;
    	gbc.gridwidth = 2;
    	pnlForm.add(new JLabel("Patient Telefonnr:"), gbc);
    	JPanel pnlPhoneSearch = new JPanel(new BorderLayout(5, 0));
    	pnlPhoneSearch.add(txtPhone, BorderLayout.CENTER);
    	pnlPhoneSearch.add(btnSearchPatient, BorderLayout.EAST);
    	gbc.gridy = y++;
    	pnlForm.add(pnlPhoneSearch, gbc);
    	gbc.gridy = y++;
    	pnlForm.add(lblPatientInfo, gbc);
    	gbc.gridy = y++;
    	pnlForm.add(new JSeparator(), gbc); // Behandler & Ydelse
    	gbc.gridy = y++;
    	pnlForm.add(new JLabel("Vælg Behandler:"), gbc);
    	gbc.gridy = y++;
    	pnlForm.add(comboEmployee, gbc);
    	gbc.gridy = y++;
    	pnlForm.add(new JLabel("Vælg Ydelse:"), gbc);
    	gbc.gridy = y++;
    	pnlForm.add(comboTreatment, gbc);
    	gbc.gridy = y++;
    	pnlForm.add(new JSeparator(), gbc); // Dato
    	gbc.gridy = y++;
    	pnlForm.add(new JLabel("Dato (ÅÅÅÅ-MM-DD):"), gbc);
    	gbc.gridy = y++;
    	pnlForm.add(new JLabel ("Vælg Dato:"), gbc);
    	gbc.gridy = y++;
    	pnlForm.add(datePicker, gbc);
    	
    	// MIDLERTIDIGT SKJULT: comboTime-feltet er skjult i UI'et for nu
    	/* gbc.gridy = y++;
		pnlForm.add(new JLabel("Starttidspunkt:"), gbc);
		gbc.gridy = y++;
		pnlForm.add(comboTime, gbc);
		*/
    	
    	gbc.gridy = y++;
    	gbc.weighty = 1.0;
    	pnlForm.add(Box.createVerticalGlue(), gbc);
    	
    	// --- HØJRE SIDE: RESUMÉ & KNAPPER ---
    	JPanel pnlRight = new JPanel(new BorderLayout(5, 5));
    	pnlRight.setPreferredSize(new Dimension(280, 0));
    	pnlRight.setBorder(BorderFactory.createTitledBorder("2. Kladde Resumé"));
    	pnlRight.add(new JScrollPane(txtSummary), BorderLayout.CENTER);
    	JPanel pnlButtons = new JPanel(new FlowLayout(FlowLayout.RIGHT));
    	pnlButtons.add(btnCancel);
    	pnlButtons.add(btnConfirm);
    	pnlRight.add(pnlButtons, BorderLayout.SOUTH);

    	// --- SAML PANELET I BORDERLAYOUT ---
    	add(pnlForm, BorderLayout.WEST);
    	add(dayCalendarPanel, BorderLayout.CENTER);
    	add(pnlRight, BorderLayout.EAST);
}

//    private JPanel createSearchPanel() {
//        JPanel pnl = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));
//        pnl.add(txtPhone);
//        pnl.add(btnSearchPatient);
//        return pnl;
//    }

    private void addFormRow(JPanel container, GridBagConstraints gbc, int row, String labelText, Component comp) {
        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.weightx = 0.0;
        gbc.weighty = 0.0;
        gbc.fill = GridBagConstraints.NONE;

        JLabel label = new JLabel(labelText);
        label.setFont(new Font("SansSerif", Font.BOLD, 12));
        container.add(label, gbc);

        gbc.gridx = 1;
        gbc.weightx = 1.0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        container.add(comp, gbc);
    }

    private void addSeparator(JPanel container, GridBagConstraints gbc, int row) {
        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.gridwidth = 2;
        gbc.weightx = 1.0;
        gbc.weighty = 0.0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(4, 12, 4, 12);

        JSeparator sep = new JSeparator(JSeparator.HORIZONTAL);
        sep.setForeground(new Color(230, 230, 230));
        container.add(sep, gbc);

        gbc.gridwidth = 1;
        gbc.insets = new Insets(8, 12, 8, 12);
    }

    @Override
    public void setupListeners() {

    	// Søg patient
    	btnSearchPatient.addActionListener(e -> {

            try {
                String phone = txtPhone.getText().trim();
                if (phone.isEmpty()) {
                	Popup.warning(this, "Indtast venligst et telefonnummer.");
                    return;
                }

                Patient p = resCtrl.findPatient(phone);
                if (p != null) {
                    lblPatientInfo.setText("✓ " + p.getName());
                    lblPatientInfo.setForeground(new Color(46, 125, 50));
                    updateSummary();
                } else {
                	Popup.warning(this, "Ingen patient fundet med telefonnummer: " + phone);
                    lblPatientInfo.setText("Patient ikke fundet");
                    lblPatientInfo.setForeground(Color.RED);
                }
            } catch (DataAccessException ex) {
            	Popup.error(this, "Databasefejl ved patientsøgning: " + ex.getMessage());
            }
        });

    	// Valg af behandler og ydelse
    	comboEmployee.addActionListener(e -> {
    		Employee emp = (Employee) comboEmployee.getSelectedItem();
    		if (emp != null) {
    			try {
    				resCtrl.selectEmployee(emp.getId());
    				updateSummary();
    				refreshCalendar();
    			} catch (DataAccessException ex) {
    				Popup.error(this, "Fejl ved valg af behandler: " + ex.getMessage());
    			}
    		}
    	});

    	comboTreatment.addActionListener(e -> {
    		Treatment t = (Treatment) comboTreatment.getSelectedItem();
    		if (t != null) {
    			try {
    				resCtrl.selectTreatment(t.getName());
    				updateSummary();
    				refreshCalendar();
    			} catch (DataAccessException ex) {
    				Popup.error(this, "Fejl ved valg af ydelse: " + ex.getMessage());
    			}
    		}
    	});

    	// Lytter på LGoodDatePicker: Genopfrisk kalenderen øjeblikkeligt ved datoklik
    	datePicker.addDateChangeListener(event -> {
    		LocalDate newDate = event.getNewDate();
    		if (newDate != null) {
    			try {
    				if (resCtrl.getCurrentReservation() != null && resCtrl.getCurrentReservation().getStartTime() != null) {
    					resCtrl.selectDateAndTime(newDate, resCtrl.getCurrentReservation().getStartTime());
    				}
    			} catch (DataAccessException ex) {
    				Popup.error(this, "Fejl ved opdatering af dato: " + ex.getMessage());
    			}
    			updateSummary();
    		}
    		refreshCalendar();
    	});

    	// MIDLERTIDIGT UDPRØVET: comboTime listener udkommenteret
    	/* comboTime.addActionListener(e -> {
			String timeStr = (String) comboTime.getSelectedItem();
				if (timeStr != null && resCtrl.getCurrentReservation() != null && resCtrl.getCurrentReservation().getDate() != null) {
					try {
						resCtrl.selectDateAndTime(resCtrl.getCurrentReservation().getDate(), LocalTime.parse(timeStr));
						updateSummary();
					} catch (DataAccessException ex) {
						showError(ex.getMessage());
					}
				}
			});
    	 	*/

    	btnConfirm.addActionListener(e -> {
    		try {
    			boolean success = resCtrl.confirmReservation();
    			if (success) {
    				Popup.info(this, "Reservationen er oprettet og gemt i databasen!");
    				resetForm();
    				
    			} else {
    				Popup.warning(this, "Kunne ikke oprette reservationen. Tjek om alle felter er udfyldt.");
    			}
    		} catch (DataAccessException ex) {
    			Popup.error(this, "Databasefejl ved gemning: " + ex.getMessage());
    		}
    	});
    	
    	btnCancel.addActionListener(e -> resetForm()); }

    private void updateSummary() {
    	Reservation r = resCtrl.getCurrentReservation();
    	if (r == null) {
    		txtSummary.setText("Ingen aktiv kladde.");
    		return;
    	}
    	
    	StringBuilder sb = new StringBuilder();
    	sb.append("=== BOOKING RESUMÉ ===\n\n");

    	// 1. Patient
    	if (r.getPatient() != null) {
    		sb.append("PATIENT:\n");
    		sb.append("• Navn: ").append(r.getPatient().getName()).append("\n");
    		sb.append("• Tlf: ").append(r.getPatient().getPhonenr()).append("\n\n");
    	} else {
    		sb.append("PATIENT:\n• [Ikke valgt endnu]\n\n");
    	}

    	// 2. Behandler
    	if (r.getEmployee() != null) {
    		sb.append("BEHANDLER:\n");
    		sb.append("• ").append(r.getEmployee().getName()).append("\n\n");
    	} else {
    		sb.append("BEHANDLER:\n• [Ikke valgt endnu]\n\n");
    	}

    	// 3\. Ydelse
    	if (r.getTreatment() != null) {
    		sb.append("YDELSE:\n");
    		sb.append("• ").append(r.getTreatment().getName()).append(" (").append(r.getTreatment().getDurationMin()).append(" min - ").append(r.getTreatment().getPrice()).append(" DKK)\n\n");
    	} else {
    		sb.append("YDELSE:\n• [Ikke valgt endnu]\n\n");
    	}

    	// 4\. Tidspunkt (Dato, Starttid og Sluttid)
    	if (r.getDate() != null && r.getStartTime() != null) {
    		sb.append("TIDSPUNKT:\n");
    		sb.append("• Dato: ").append(r.getDate()).append("\n");
    		sb.append("• Tid: ").append(r.getStartTime());
    		if (r.getTreatment() != null && r.getTreatment().getDurationMin() > 0) {
    			LocalTime endTime = r.getStartTime().plusMinutes(r.getTreatment().getDurationMin());
    			sb.append(" - ").append(endTime);
    		}
    		sb.append("\n");
    	} else {
    		sb.append("TIDSPUNKT:\n• [Vælg ledig tid i kalenderen]\n");
    	}
    	txtSummary.setText(sb.toString());
    }
    
    private void refreshCalendar() {
    	try {
    		LocalDate selectedDate = datePicker.getDate();
    		Treatment selectedTreatment = (Treatment) comboTreatment.getSelectedItem();
    		Employee selectedEmp = (Employee) comboEmployee.getSelectedItem();
    		List<Employee> employeesToDisplay = new ArrayList<>();
    		
    		if (selectedEmp != null) {
    			// Mulighed A: Vis KUN den valgte behandler fra dropdownen
    			employeesToDisplay.add(selectedEmp);
    		} else {
    			// Mulighed B: Hvis ingen er valgt, vis KUN medarbejdere af typen "Behandler"
    			for (Employee e : resCtrl.getAllEmployees()) {
    				if ("Behandler".equalsIgnoreCase(e.getType())) {
    					employeesToDisplay.add(e);
    				}
    			}
    		}
    		dayCalendarPanel.updateCalendar(selectedDate, employeesToDisplay, selectedTreatment);
    	} catch (Exception e) {
    		Popup.error(this, "Fejl i refreshCalendar: " + e.getMessage());
    		e.printStackTrace();
    	}
    }

    private void resetForm() {
    	if (resCtrl != null) resCtrl.cancelReservation();
    	dayCalendarPanel.clearSelection();
    	txtPhone.setText("");
    	lblPatientInfo.setText("Ingen patient valgt");
    	lblPatientInfo.setForeground(new Color(100, 100, 100));
    	datePicker.setDateToToday();
    	updateSummary();
    	refreshCalendar(); }

    // Erstattet med kald til Popup
//    private void showWarning(String msg) {
//        JOptionPane.showMessageDialog(this, msg, "Advarsel", JOptionPane.WARNING_MESSAGE);
//    }
//
//    private void showError(String msg) {
//        JOptionPane.showMessageDialog(this, msg, "Fejl", JOptionPane.ERROR_MESSAGE);
//    }
}