package gui;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;

import controller.ProcessTreatmentController;
import db.DataAccessException;
import model.JournalEntry;
import model.Patient;
import model.Reservation;


public class TreatmentUI extends JPanel implements PanelSetup {

	private static final long serialVersionUID = 1L;

	private ProcessTreatmentController controller;
	private int step = 0;
	private boolean isUpdating = false;

	private JTextField txtPhone;
	private JButton btnFindPatient;
	private JLabel lblPatient;
	private JTable tblReservations;
	private DefaultTableModel tableModel;
	private JTextArea txtInfo;
	private JTextArea txtNotes;
	private JLabel lblStatus;
	private JButton btnStart;
	private JButton btnFinish;
	private JButton btnSave;
	private JButton btnCancel;

	public TreatmentUI() {
		initComponents();
		setupLayout();
		setupListeners();
		setStep(0);
	}

	
	private ProcessTreatmentController getController() throws DataAccessException {
		if (controller == null) {
			controller = new ProcessTreatmentController();
		}
		return controller;
	}

	
	public void initComponents() {
		txtPhone = new JTextField(10);
		btnFindPatient = new JButton("Find patient");
		lblPatient = new JLabel(" ");

		String[] columns = { "ID", "Dato", "Tid", "Behandler", "Ydelse", "Status" };
		tableModel = new DefaultTableModel(columns, 0) {
			private static final long serialVersionUID = 1L;

			
			public boolean isCellEditable(int row, int column) {
				return false;
			}
		};
		tblReservations = new JTable(tableModel);
		tblReservations.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

		txtInfo = new JTextArea();
		txtInfo.setEditable(false);

		txtNotes = new JTextArea();
		txtNotes.setLineWrap(true);
		txtNotes.setWrapStyleWord(true);

		lblStatus = new JLabel(" ");

		btnStart = new JButton("Start behandling");
		btnFinish = new JButton("Afslut behandling");
		btnSave = new JButton("Gem behandling");
		btnCancel = new JButton("Annuller");
	}

	
	public void setupLayout() {
		setLayout(new BorderLayout(10, 10));
		setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

		JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
		top.add(new JLabel("Patient telefonnr.:"));
		top.add(txtPhone);
		top.add(btnFindPatient);
		top.add(lblPatient);
		add(top, BorderLayout.NORTH);

	
		JPanel center = new JPanel(new BorderLayout(10, 10));

		JScrollPane tableScroll = new JScrollPane(tblReservations);
		tableScroll.setBorder(BorderFactory.createTitledBorder("1. Vælg reservation"));
		tableScroll.setPreferredSize(new Dimension(0, 150));
		center.add(tableScroll, BorderLayout.NORTH);

		JPanel lower = new JPanel(new GridLayout(1, 2, 10, 0));
		JScrollPane infoScroll = new JScrollPane(txtInfo);
		infoScroll.setBorder(BorderFactory.createTitledBorder("2. Reservation og tidligere journalnotat"));
		lower.add(infoScroll);
		JScrollPane notesScroll = new JScrollPane(txtNotes);
		notesScroll.setBorder(BorderFactory.createTitledBorder("3. Behandlingsnotater"));
		lower.add(notesScroll);
		center.add(lower, BorderLayout.CENTER);

		add(center, BorderLayout.CENTER);

	
		JPanel south = new JPanel(new BorderLayout(5, 5));
		south.add(lblStatus, BorderLayout.NORTH);
		JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT));
		buttons.add(btnCancel);
		buttons.add(btnStart);
		buttons.add(btnFinish);
		buttons.add(btnSave);
		south.add(buttons, BorderLayout.CENTER);
		add(south, BorderLayout.SOUTH);
	}

	@Override
	public void setupListeners() {
		btnFindPatient.addActionListener(e -> findPatient());
		txtPhone.addActionListener(e -> findPatient());

		tblReservations.getSelectionModel().addListSelectionListener(e -> {
			if (!e.getValueIsAdjusting() && !isUpdating) {
				selectReservation(tblReservations.getSelectedRow());
			}
		});

		btnStart.addActionListener(e -> startTreatment());
		btnFinish.addActionListener(e -> finishTreatment());
		btnSave.addActionListener(e -> saveTreatment());
		btnCancel.addActionListener(e -> cancel());
	}

	private void findPatient() {
		String phone = txtPhone.getText().trim();
		if (phone.isEmpty()) {
			Popup.warning(this, "Indtast venligst et telefonnummer.");
			return;
		}
		try {
			ProcessTreatmentController c = getController();
			Patient p = c.findPatient(phone);
			if (p == null) {
				lblPatient.setText("Patient ikke fundet");
				Popup.warning(this, "Ingen patient fundet med telefonnummer " + phone + ".");
				return;
			}
			lblPatient.setText("✓ " + p.getName());
			fillTable(c.getReservations());
			if (c.getReservations().isEmpty()) {
				Popup.info(this, "Patienten har ingen kommende reservationer.");
			}
			setStep(1);
		} catch (Exception ex) {
			handle(ex);
		}
	}

	private void selectReservation(int row) {
		if (row < 0) {
			return;
		}
		try {
			ProcessTreatmentController c = getController();
			Reservation chosen = c.getReservations().get(row);
			Reservation r = c.selectReservation(chosen.getDate(), chosen.getStartTime());
			if (r == null) {
				Popup.warning(this, "Reservationen blev ikke fundet.");
				return;
			}
			boolean nn;
			if(nn = c.getPreviousJournalEntry(txtPhone.getText()) != null);
			{
				showReservation(r, c.getPreviousJournalEntry(txtPhone.getText().trim()));
			}
			if(nn = c.getPreviousJournalEntry(txtPhone.getText()) == null);
			{
				showReservation(r, c.getExistingJournalEntry());
			}
			lblStatus.setText("Status: " + r.getStatusString());
			setStep(2);
		} catch (Exception ex) {
			handle(ex);
		}
	}

	private void startTreatment() {
		try {
			getController().startTreatment();
			lblStatus.setText("Status: i gang");
			setStep(3);
		} catch (Exception ex) {
			handle(ex);
		}
	}

	private void finishTreatment() {
		try {
			getController().finishTreatment();
			lblStatus.setText("Status: Gennemført - skriv notater og gem");
			setStep(4);
		} catch (Exception ex) {
			handle(ex);
		}
	}

	private void saveTreatment() {
		String notes = txtNotes.getText().trim();
		if (notes.isEmpty()) {
			Popup.warning(this, "Skriv behandlingsnotater, før du gemmer.");
			return;
		}
		try {
			ProcessTreatmentController c = getController();
			c.enterTreatmentNotes(notes);
			c.confirmTreatment();
			Popup.info(this, "Behandling gemt");
			clearForm();
		} catch (Exception ex) {
			handle(ex);
		}
	}

	private void cancel() {
		if (controller != null) {
			controller.cancel();
		}
		clearForm();
	}

	private void fillTable(List<Reservation> list) {
		isUpdating = true;
		try {
			tableModel.setRowCount(0);
			for (Reservation r : list) {
				tableModel.addRow(new Object[] {
						r.getReservationId(),
						r.getDate(),
						r.getStartTime(),
						r.getEmployee() != null ? r.getEmployee().getName() : "",
						r.getTreatment() != null ? r.getTreatment().getName() : "",
						r.getStatusString() });
			}
		} finally {
			isUpdating = false;
		}
	}

	private void showReservation(Reservation r, JournalEntry old) {
		StringBuilder sb = new StringBuilder();
		sb.append("Reservation ").append(r.getReservationId()).append("\n");
		sb.append("Dato: ").append(r.getDate()).append("  Tid: ").append(r.getStartTime()).append("\n");
		if (r.getEmployee() != null) {
			sb.append("Behandler: ").append(r.getEmployee().getName()).append("\n");
		}
		if (r.getTreatment() != null) {
			sb.append("Ydelse: ").append(r.getTreatment().getName()).append(" (").append(r.getTreatment().getDurationMin()).append(" min)\n");
		}
		sb.append("Status: ").append(r.getStatusString()).append("\n\n");
		if (old != null) {
	//		sb.append("Tidligere notat:\n").append(old.getNotes());
			sb.append("Dato: ").append(old.getDate()).append("\n");
			sb.append("Behandler: ").append(old.getEmployee()).append("\n");
			sb.append("Note: ").append(old.getNotes());
	//		txtInfo.setText("Dato: " + old.getDate() + " " + "Behandler: " + old.getEmployee() + " " + "Note: " + old.getNotes());
		} else {
			sb.append("Intet tidligere journalnotat");
		}
		txtInfo.setText(sb.toString());
	//	txtInfo.setText("Dato: " + old.getDate() + " " + "Behandler: " + old.getEmployee() + " " + "Note: " + old.getNotes());
	}

	private void clearForm() {
		isUpdating = true;
		try {
			tableModel.setRowCount(0);
		} finally {
			isUpdating = false;
		}
		txtPhone.setText("");
		lblPatient.setText(" ");
		txtInfo.setText("");
		txtNotes.setText("");
		lblStatus.setText(" ");
		setStep(0);
	}

	private void setStep(int s) {
		step = s;
		txtPhone.setEditable(s == 0);
		btnFindPatient.setEnabled(s == 0);
		tblReservations.setEnabled(s == 1 || s == 2);
		btnStart.setEnabled(s == 2);
		btnFinish.setEnabled(s == 3);
		txtNotes.setEditable(s == 4);
		btnSave.setEnabled(s == 4);
		btnCancel.setEnabled(s > 0);
	}

	private void handle(Exception ex) {
		if (ex instanceof IllegalStateException) {
			Popup.warning(this, ex.getMessage());
		} else if (ex instanceof DataAccessException) {
			Popup.error(this, "Databasefejl: " + ex.getMessage());
		} else {
			Popup.error(this, "Der skete en fejl: " + ex.getMessage());
		}
	}
}