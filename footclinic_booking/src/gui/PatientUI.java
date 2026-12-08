package gui;

import javax.swing.*;

import controller.PatientController;
import db.DataAccessException;
import model.Patient;

import java.awt.*;

public class PatientUI extends JPanel {

	private PatientController controller;
	private Patient current; 

	private JTextField txtSearchPhone;
	private JTextField txtPhone;
	private JTextField txtName;
	private JTextField txtAddress;
	private JTextField txtEmail;
	private JTextField txtCpr;
	private JLabel lblMode;
	private JButton btnSearch;
	private JButton btnSave;
	private JButton btnClear;

	public PatientUI() throws DataAccessException {
		controller = new PatientController();
		initComponents();
	}

	private void initComponents() {
		setLayout(new BorderLayout(0, 15));
		setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

	
		JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
		searchPanel.add(new JLabel("Søg patient (telefonnr.):"));
		txtSearchPhone = new JTextField(12);
		searchPanel.add(txtSearchPhone);
		btnSearch = new JButton("Find patient");
		searchPanel.add(btnSearch);
		lblMode = new JLabel("Ny patient");
		lblMode.setFont(new Font("SansSerif", Font.BOLD, 14));
		searchPanel.add(lblMode);
		add(searchPanel, BorderLayout.NORTH);

		
		JPanel formPanel = new JPanel(new GridLayout(0, 2, 10, 10));
		formPanel.setPreferredSize(new Dimension(450, 230));
        
		formPanel.add(new JLabel("Telefonnummer:"));
		txtPhone = new JTextField();
		formPanel.add(txtPhone);

		formPanel.add(new JLabel("Navn:"));
		txtName = new JTextField();
		formPanel.add(txtName);

		formPanel.add(new JLabel("Adresse:"));
		txtAddress = new JTextField();
		formPanel.add(txtAddress);

		formPanel.add(new JLabel("E-mail:"));
		txtEmail = new JTextField();
		formPanel.add(txtEmail);

		formPanel.add(new JLabel("CPR-nummer:"));
		txtCpr = new JTextField();
		formPanel.add(txtCpr);

		JPanel center = new JPanel(new FlowLayout(FlowLayout.LEFT));
		center.add(formPanel);
		add(center, BorderLayout.CENTER);

	
		JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
		btnSave = new JButton("Opret patient");
		buttonPanel.add(btnSave);
		btnClear = new JButton("Ryd / ny patient");
		buttonPanel.add(btnClear);
		add(buttonPanel, BorderLayout.SOUTH);

		
		btnSearch.addActionListener(e -> {
			try {
				findPatient();
			} catch (DataAccessException e1) {
				// TODO Auto-generated catch block
				e1.printStackTrace();
			}
		});
		txtSearchPhone.addActionListener(e -> {
			try {
				findPatient();
			} catch (DataAccessException e1) {
				// TODO Auto-generated catch block
				e1.printStackTrace();
			}
		});
		btnSave.addActionListener(e -> savePatient());
		btnClear.addActionListener(e -> clearForm());
	}

	
	private void findPatient() throws DataAccessException {
		String phone = txtSearchPhone.getText().trim();
		if (phone.isEmpty()) {
			showError("Indtast et telefonnummer at søge på.");
			return;
		}

		Patient p = controller.findPatientByPhone(phone);
		if (p == null) {
			showError("Ingen patient fundet med telefonnummer " + phone + ".");
			return;
		}

		current = p;
		txtPhone.setText(p.getPhonenr());
		txtName.setText(p.getName());
		txtAddress.setText(p.getAddress());
		txtEmail.setText(p.getEmail());
		txtCpr.setText(p.getCpr());

		lblMode.setText("Opdaterer: " + p.getName());
		btnSave.setText("Gem ændringer");
	}

	// Opret ny patient (UC2) eller gem ændringer på den fundne patient
	private void savePatient() {
		String phone = txtPhone.getText().trim();
		String name = txtName.getText().trim();
		String address = txtAddress.getText().trim();
		String email = txtEmail.getText().trim();
		String cpr = txtCpr.getText().trim().replace("-", "");

		String error = validate(phone, name, email, cpr);
		if (error != null) {
			showError(error);
			return;
		}

		try {
			if (current == null) {
				controller.createPatient();
				controller.enterPatientInfo(phone, name, address, email, cpr, error, error);
				controller.confirmPatient();
				JOptionPane.showMessageDialog(this, "Patienten er oprettet.");
			} else {
				controller.enterPatientInfo(phone, name, address, email, cpr, error, error);
				controller.createPatient();
				JOptionPane.showMessageDialog(this, "Patienten er opdateret.");
			}
			clearForm();
		} catch (Exception ex) {
			showError("Der skete en fejl: " + ex.getMessage());
		}
	}

	// Returnerer en fejltekst, eller null hvis alt er i orden
	private String validate(String phone, String name, String email, String cpr) {
		if (name.isEmpty()) {
			return "Navn skal udfyldes.";
		}
		if (!phone.matches("\\d{8}")) {
			return "Telefonnummer skal være 8 cifre.";
		}
		if (!cpr.matches("\\d{10}")) {
			return "CPR-nummer skal være 10 cifre.";
		}
		if (!email.isEmpty() && !email.contains("@")) {
			return "E-mail er ugyldig.";
		}
		return null;
	}

	private void clearForm() {
		current = null;
		txtSearchPhone.setText("");
		txtPhone.setText("");
		txtName.setText("");
		txtAddress.setText("");
		txtEmail.setText("");
		txtCpr.setText("");
		lblMode.setText("Ny patient");
		btnSave.setText("Opret patient");
	}

	private void showError(String message) {
		JOptionPane.showMessageDialog(this, message, "Fejl", JOptionPane.ERROR_MESSAGE);
	}
}