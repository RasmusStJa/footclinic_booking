package controller;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

import db.DataAccessException;
import db.JournalDAO;
import db.JournalDB;
import db.PatientDAO;
import db.PatientDB;
import db.ReservationDAO;
import db.ReservationDB;
import model.JournalEntry;
import model.Patient;
import model.Reservation;


public class ProcessTreatmentController {

	public static final String STATUS_IN_PROGRESS = "IN_PROGRESS";
	public static final String STATUS_DONE = "COMPLETED";

	private PatientController patientController;
	private ReservationController reservationController;
	private JournalController journalController;

	private Patient currentPatient;
	private List<Reservation> reservations = new ArrayList<>();
	private Reservation currentReservation;
	private JournalEntry existingJournalEntry; 
	private JournalEntry currentJournalEntry; 

	public ProcessTreatmentController() throws DataAccessException {
		this.patientController = new PatientController();
		this.reservationController = new ReservationController();
		this.journalController = new JournalController();
	}

	public Patient findPatient(String phonenr) throws DataAccessException {
		reset();
		currentPatient = patientController.findPatientByPhone(phonenr);
		if (currentPatient != null) {
			for (Reservation r : reservationController.getUpcomingReservationsByPatient(currentPatient.getId())) {
				if (!STATUS_DONE.equalsIgnoreCase(r.getStatusString())) {
					reservations.add(r);
				}
			}
		}
		return currentPatient;
	}

	public Reservation selectReservation(LocalDate date, LocalTime time) throws DataAccessException {
		if (currentPatient == null) {
			throw new IllegalStateException("Find en patient først");
		}
		currentReservation = null;
		existingJournalEntry = null;
		for (Reservation r : reservations) {
			if (r.getDate().equals(date) && r.getStartTime().equals(time)) {
				currentReservation = r;
				break;
			}
		}
		if (currentReservation != null) {
			JournalEntry je = journalController.getJournalEntry(currentReservation);
			// id > 0 betyder, at notatet findes i databasen
			existingJournalEntry = (je != null && je.getId() > 0) ? je : null;
		}
		return currentReservation;
	}

	public void startTreatment() {
		requireReservation();
		currentReservation.setStatus(STATUS_IN_PROGRESS);
	}

	public void finishTreatment() {
		requireReservation();
		if (!STATUS_IN_PROGRESS.equalsIgnoreCase(currentReservation.getStatusString())) {
			throw new IllegalStateException("Behandlingen er ikke startet");
		}
		currentReservation.setStatus(STATUS_DONE);
	}

	public void enterTreatmentNotes(String notes) {
		requireReservation();
		if (!STATUS_DONE.equalsIgnoreCase(currentReservation.getStatusString())) {
			throw new IllegalStateException("Afslut behandlingen, før notaterne gemmes");
		}
		currentJournalEntry = journalController.createJournalEntry(currentReservation);
		journalController.updateJournalEntry(notes);
	}

	public void confirmTreatment() throws DataAccessException {
		if (currentJournalEntry == null || currentReservation == null) {
			throw new IllegalStateException("Der er ikke noget journalnotat at gemme");
		}
		journalController.confirmJournalEntry();
		if (!reservationController.updateReservationStatus(currentReservation)) {
			throw new DataAccessException("Journalnotatet blev gemt, men reservationens status kunne ikke opdateres", null);
		}
		reset();
	}

	public void cancel() {
		reset();
	}

	public List<Reservation> getReservations() {
		return reservations;
	}

	public Reservation getCurrentReservation() {
		return currentReservation;
	}

	public JournalEntry getExistingJournalEntry() {
		return existingJournalEntry;
	}

	private void requireReservation() {
		if (currentReservation == null) {
			throw new IllegalStateException("Vælg en reservation først");
		}
	}

	private void reset() {
		currentPatient = null;
		reservations = new ArrayList<>();
		currentReservation = null;
		existingJournalEntry = null;
		currentJournalEntry = null;
	}
}