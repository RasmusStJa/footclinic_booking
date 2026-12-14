package gui;

import javax.swing.*;
import controller.PatientController;
import db.DataAccessException;
import model.Patient;

import java.awt.*;

public class PatientUI extends JPanel {

	private PatientController controller;

	private JTextField txtSearchPhone;
	private JTextField txtName;
	private JTextField txtPhone;
	private JTextField txtEmail;
	private JTextField txtCpr;
	private JTextField txtAddress;
	private JTextField txtZipcode;
	private JTextField txtCity;
	private JLabel lblMode;
	private JButton btnSearch;
	private JButton btnSave;
	private JButton btnCancel;

	public PatientUI() {
		initComponents();
	}

	private PatientController getController() throws DataAccessException {
		if (controller == null) {
			controller = new PatientController();
		}
		return controller;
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
		formPanel.setPreferredSize(new Dimension(450, 300));

		formPanel.add(new JLabel("Navn:"));
		txtName = new JTextField();
		formPanel.add(txtName);

		formPanel.add(new JLabel("Telefonnummer:"));
		txtPhone = new JTextField();
		formPanel.add(txtPhone);

		formPanel.add(new JLabel("E-mail:"));
		txtEmail = new JTextField();
		formPanel.add(txtEmail);

		formPanel.add(new JLabel("CPR-nummer:"));
		txtCpr = new JTextField();
		formPanel.add(txtCpr);

		formPanel.add(new JLabel("Adresse:"));
		txtAddress = new JTextField();
		formPanel.add(txtAddress);

		formPanel.add(new JLabel("Postnummer:"));
		txtZipcode = new JTextField();
		formPanel.add(txtZipcode);

		formPanel.add(new JLabel("By:"));
		txtCity = new JTextField();
		formPanel.add(txtCity);

		JPanel center = new JPanel(new FlowLayout(FlowLayout.LEFT));
		center.add(formPanel);
		add(center, BorderLayout.CENTER);

	
		JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
		btnSave = new JButton("Opret patient");
		buttonPanel.add(btnSave);
		btnCancel = new JButton("Annuler");
		buttonPanel.add(btnCancel);
		add(buttonPanel, BorderLayout.SOUTH);

		
		btnSearch.addActionListener(e -> findPatient());
		txtSearchPhone.addActionListener(e -> findPatient());
		btnSave.addActionListener(e -> createPatient());
		btnCancel.addActionListener(e -> clearForm());
	}


	private void findPatient() {
		String phone = txtSearchPhone.getText().trim();
		if (phone.isEmpty()) {
			showError("Indtast et telefonnummer at søge på.");
			return;
		}

		try {
			Patient p = getController().findPatientByPhone(phone);
			if (p == null) {
				showError("Ingen patient fundet med telefonnummer " + phone + ".");
				return;
			}

			txtName.setText(p.getName());
			txtPhone.setText(p.getPhonenr());
			txtEmail.setText(p.getEmail());
			txtCpr.setText(p.getCpr());
			txtAddress.setText(p.getAddress());
			txtZipcode.setText(p.getZipcode());
			txtCity.setText(p.getCity());

			setFieldsEditable(false);
			btnSave.setEnabled(false);
			lblMode.setText("Viser patient: " + p.getName());
		} catch (Exception ex) {
			showError("Der skete en fejl: " + ex.getMessage());
		}
	}

	private void createPatient() {
		String name = txtName.getText().trim();
		String phone = txtPhone.getText().trim();
		String email = txtEmail.getText().trim();
		String cpr = txtCpr.getText().trim().replace("-", "");
		String address = txtAddress.getText().trim();
		String zipcode = txtZipcode.getText().trim();
		String city = txtCity.getText().trim();

		String error = validate(name, phone, email, cpr, address, zipcode, city);
		if (error != null) {
			showError(error);
			return;
		}

		try {
			PatientController c = getController();
			c.createPatient();
			c.enterPatientInfo(name, phone, email, cpr, address, zipcode, city);
			c.confirmPatient();
			JOptionPane.showMessageDialog(this, "Patient oprettet", "Succes", JOptionPane.INFORMATION_MESSAGE);
			clearForm();
		} catch (Exception ex) {
			showError("Der skete en fejl: " + ex.getMessage());
		}
	}

	private String validate(String name, String phone, String email, String cpr, String address, String zipcode,
			String city) {
		if (name.isEmpty()) {
			return "Navn skal udfyldes.";
		}
		if (!phone.matches("\\d{8}")) {
			return "Telefonnummer skal være 8 cifre.";
		}
		
		String emailRegex = "^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$";
		if (email.isEmpty() || !email.matches(emailRegex)) {
			return "E-mail er ugyldig.";
		}
		if (!cpr.matches("\\d{10}")) {
			return "CPR-nummer skal være 10 cifre.";
		}
		if (address.isEmpty()) {
			return "Adresse skal udfyldes.";
		}
		if (!zipcode.matches("\\d{4}")) {
			return "Postnummer skal være 4 cifre.";
		}
		if (city.isEmpty()) {
			return "By skal udfyldes.";
		}
		return null;
	}

	private void setFieldsEditable(boolean editable) {
		txtName.setEditable(editable);
		txtPhone.setEditable(editable);
		txtEmail.setEditable(editable);
		txtCpr.setEditable(editable);
		txtAddress.setEditable(editable);
		txtZipcode.setEditable(editable);
		txtCity.setEditable(editable);
	}

	private void clearForm() {
		txtSearchPhone.setText("");
		txtName.setText("");
		txtPhone.setText("");
		txtEmail.setText("");
		txtCpr.setText("");
		txtAddress.setText("");
		txtZipcode.setText("");
		txtCity.setText("");
		setFieldsEditable(true);
		btnSave.setEnabled(true);
		lblMode.setText("Ny patient");
	}

	private void showError(String message) {
		JOptionPane.showMessageDialog(this, message, "Fejl", JOptionPane.ERROR_MESSAGE);
	}
}