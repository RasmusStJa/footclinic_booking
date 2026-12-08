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
import java.util.List;

/**
 * Brugerflade til Opret Reservation (UC1).
 * Anvender GridBagLayout.
 */
public class ReservationUI extends JPanel {

    private ReservationController resCtrl;

    // GUI Komponenter - Indtastning
    private JTextField txtPhone;
    private JButton btnSearchPatient;
    private JLabel lblPatientInfo;

    private JComboBox<Employee> comboEmployee;
    private JComboBox<Treatment> comboTreatment;
    private JTextField txtDate;
    private JComboBox<String> comboTime;

    // GUI Komponenter - Resume & Handlinger
    private JTextArea txtSummary;
    private JButton btnConfirm;
    private JButton btnCancel;

    public ReservationUI() {
        try {
            this.resCtrl = new ReservationController();
        } catch (DataAccessException e) {
            showError("Kunne ikke forbinde til databasen ved opstart: " + e.getMessage());
        }

        initComponents();
        setupLayout();
        setupListeners();
    }

    private void initComponents() {
        // Telefon & Søg
        txtPhone = new JTextField(12);
        btnSearchPatient = new JButton("Søg");
        btnSearchPatient.setCursor(new Cursor(Cursor.HAND_CURSOR));

        lblPatientInfo = new JLabel("Ingen patient valgt");
        lblPatientInfo.setFont(new Font("SansSerif", Font.ITALIC, 12));
        lblPatientInfo.setForeground(new Color(100, 100, 100));

        // Dropdowns & Dato
        comboEmployee = new JComboBox<>();
        comboTreatment = new JComboBox<>();

        txtDate = new JTextField(LocalDate.now().plusDays(1).toString(), 10);
        comboTime = new JComboBox<>(new String[]{"08:00", "08:30", "09:00", "09:30", "10:00", "10:30", "11:00", "11:30", "13:00", "13:30", "14:00", "14:30", "15:00", "15:30", "16:00"});

        // Resume område
        txtSummary = new JTextArea(10, 22);
        txtSummary.setEditable(false);
        txtSummary.setFont(new Font("Monospaced", Font.PLAIN, 12));
        txtSummary.setBackground(new Color(248, 249, 250));
        txtSummary.setMargin(new Insets(10, 10, 10, 10));
        txtSummary.setText("=== BOOKING RESUMÉ ===\n\nIngen aktiv kladde.");

        // Knapper
        btnConfirm = new JButton("Bekræft & Gem");
        btnConfirm.setFont(new Font("SansSerif", Font.PLAIN, 13));
        btnConfirm.setBackground(new Color(46, 125, 50));
        btnConfirm.setForeground(Color.BLACK);
        btnConfirm.setFocusPainted(false);
        btnConfirm.setCursor(new Cursor(Cursor.HAND_CURSOR));

        btnCancel = new JButton("Nulstil");
        btnCancel.setFont(new Font("SansSerif", Font.PLAIN, 13));
        btnCancel.setCursor(new Cursor(Cursor.HAND_CURSOR));

        // Hent data fra DB
        loadDataFromDatabase();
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
            showError("Fejl ved indlæsning af stamdata fra databasen: " + e.getMessage());
        }
    }

    private void setupLayout() {
        setLayout(new BorderLayout(15, 15));
        setBorder(new EmptyBorder(15, 15, 15, 15));

        // --- VENSTRE SIDE: FORMULAR ---
        JPanel pnlForm = new JPanel(new GridBagLayout());
        pnlForm.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(new Color(200, 200, 200)),
                " Opret Ny Reservation (UC1) ",
                TitledBorder.LEFT, TitledBorder.TOP,
                new Font("SansSerif", Font.BOLD, 14)
        ));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 12, 8, 12);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;

        int row = 0;

        // 1. Patient Søgning
        addFormRow(pnlForm, gbc, row++, "1. Patient (Tlf.):", createSearchPanel());
        addFormRow(pnlForm, gbc, row++, "Status:", lblPatientInfo);

        addSeparator(pnlForm, gbc, row++);

        // 2. Behandler
        addFormRow(pnlForm, gbc, row++, "2. Vælg Behandler:", comboEmployee);

        // 3. Ydelse
        addFormRow(pnlForm, gbc, row++, "3. Vælg Ydelse:", comboTreatment);

        addSeparator(pnlForm, gbc, row++);

        // 4. Dato & Tid
        addFormRow(pnlForm, gbc, row++, "4. Dato (YYYY-MM-DD):", txtDate);
        addFormRow(pnlForm, gbc, row++, "5. Starttidspunkt:", comboTime);

        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.weighty = 1.0;
        gbc.fill = GridBagConstraints.BOTH;
        pnlForm.add(new JPanel(), gbc);

        // --- HØJRE SIDE: RESUMÉ & HANDLINGER ---
        JPanel pnlRight = new JPanel(new BorderLayout(10, 10));
        pnlRight.setPreferredSize(new Dimension(320, 0));
        pnlRight.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(new Color(200, 200, 200)),
                " Booking Resumé ",
                TitledBorder.LEFT, TitledBorder.TOP,
                new Font("SansSerif", Font.BOLD, 14)
        ));

        JScrollPane scrollSummary = new JScrollPane(txtSummary);
        scrollSummary.setBorder(BorderFactory.createEmptyBorder());
        pnlRight.add(scrollSummary, BorderLayout.CENTER);

        // Knapper nederst til højre
        JPanel pnlButtons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 8));
        pnlButtons.add(btnCancel);
        pnlButtons.add(btnConfirm);
        pnlRight.add(pnlButtons, BorderLayout.SOUTH);

        // Saml hele panelet
        add(pnlForm, BorderLayout.CENTER);
        add(pnlRight, BorderLayout.EAST);
    }

    private JPanel createSearchPanel() {
        JPanel pnl = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));
        pnl.add(txtPhone);
        pnl.add(btnSearchPatient);
        return pnl;
    }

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

    private void setupListeners() {
        // TRIN 1: Søg Patient
        btnSearchPatient.addActionListener(e -> {
            try {
                String phone = txtPhone.getText().trim();
                if (phone.isEmpty()) {
                    showWarning("Indtast venligst et telefonnummer.");
                    return;
                }
                Patient p = resCtrl.findPatient(phone);
                if (p != null) {
                    lblPatientInfo.setText("✓ " + p.getName());
                    lblPatientInfo.setForeground(new Color(46, 125, 50));
                    updateSummary();
                } else {
                    showWarning("Ingen patient fundet med telefonnummer: " + phone);
                    lblPatientInfo.setText("Patient ikke fundet");
                    lblPatientInfo.setForeground(Color.RED);
                }
            } catch (DataAccessException ex) {
                showError("Databasefejl ved patientsøgning: " + ex.getMessage());
            }
        });

        // TRIN 5: Bekræft Reservation
        btnConfirm.addActionListener(e -> {
            try {
                Employee selectedEmp = (Employee) comboEmployee.getSelectedItem();
                Treatment selectedTreat = (Treatment) comboTreatment.getSelectedItem();

                if (selectedEmp == null || selectedTreat == null) {
                    showWarning("Vælg venligst en behandler og en ydelse.");
                    return;
                }

                resCtrl.selectEmployee(selectedEmp.getId());
                resCtrl.selectTreatment(selectedTreat.getName());

                LocalDate date = LocalDate.parse(txtDate.getText().trim());
                LocalTime time = LocalTime.parse((String) comboTime.getSelectedItem());

                boolean available = resCtrl.selectDateAndTime(date, time);

                if (!available) {
                    showWarning("Tidspunktet " + date + " kl. " + time + " er desværre optaget.");
                    return;
                }

                boolean success = resCtrl.confirmReservation();
                if (success) {
                    JOptionPane.showMessageDialog(this, "✓ Reservationen er gemt i databasen!", "Succes", JOptionPane.INFORMATION_MESSAGE);
                    resetForm();
                }
            } catch (DateTimeParseException ex) {
                showWarning("Ugyldigt datoformat! Brug venligst YYYY-MM-DD.");
            } catch (IllegalArgumentException | IllegalStateException ex) {
                showWarning(ex.getMessage());
            } catch (DataAccessException ex) {
                showError("Databasefejl ved gemning: " + ex.getMessage());
            }
        });

        btnCancel.addActionListener(e -> resetForm());
    }

    private void updateSummary() {
        Reservation r = resCtrl.getCurrentReservation();
        if (r != null && r.getPatient() != null) {
            StringBuilder sb = new StringBuilder();
            sb.append("=== BOOKING RESUMÉ ===\n\n");
            sb.append("PATIENT:\n");
            sb.append("• Navn: ").append(r.getPatient().getName()).append("\n");
            sb.append("• Tlf:  ").append(r.getPatient().getPhonenr()).append("\n\n");
            sb.append("STATUS:\n");
            sb.append("• Kladde igangværende...");
            txtSummary.setText(sb.toString());
        }
    }

    private void resetForm() {
        if (resCtrl != null) resCtrl.cancelReservation();
        txtPhone.setText("");
        lblPatientInfo.setText("Ingen patient valgt");
        lblPatientInfo.setForeground(new Color(100, 100, 100));
        txtSummary.setText("=== BOOKING RESUMÉ ===\n\nIngen aktiv kladde.\n\nUdfyld trin 1-4 til venstre.");
    }

    private void showWarning(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Advarsel", JOptionPane.WARNING_MESSAGE);
    }

    private void showError(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Fejl", JOptionPane.ERROR_MESSAGE);
    }
}