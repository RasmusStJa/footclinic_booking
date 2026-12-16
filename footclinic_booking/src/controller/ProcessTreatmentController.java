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
import db.TreatmentDAO;
import db.TreatmentDB;
import model.JournalEntry;
import model.Patient;
import model.Reservation;


public class ProcessTreatmentController {

	public static final String STATUS_IN_PROGRESS = "IN_PROGRESS";
	public static final String STATUS_DONE = "COMPLETED";

	private PatientDAO patientDAO;
	private ReservationDAO reservationDAO;
	private JournalDAO journalDAO;
	private TreatmentDAO treatmentDAO;

	private Patient currentPatient;
	private List<Reservation> reservations = new ArrayList<>();
	private Reservation currentReservation;
	private JournalEntry existingJournalEntry; 
	private JournalEntry currentJournalEntry; 

	public ProcessTreatmentController() throws DataAccessException {
		this.patientDAO = new PatientDB();
		this.reservationDAO = new ReservationDB();
		this.journalDAO = new JournalDB();
		this.treatmentDAO = new TreatmentDB();
	}

	public Patient findPatient(String phonenr) throws DataAccessException {
		reset();
		currentPatient = patientDAO.findPatientByPhone(phonenr);
		if (currentPatient != null) {
			for (Reservation r : reservationDAO.getUpcomingReservationsByPatient(currentPatient.getId())) {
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
			existingJournalEntry = journalDAO.findByEntry(currentReservation);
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
		currentJournalEntry = new JournalEntry(0, currentReservation);
		currentJournalEntry.setNotes(notes);
	}

	public void confirmTreatment() throws DataAccessException {
		if (currentJournalEntry == null || currentReservation == null) {
			throw new IllegalStateException("Der er ikke noget journalnotat at gemme");
		}
		journalDAO.addJournalEntry(currentJournalEntry);
		if (!reservationDAO.updateReservation(currentReservation)) {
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
	
	public JournalEntry getPreviousJournalEntry(String phonenr) throws DataAccessException {
		List<JournalEntry> l = treatmentDAO.findOldReservation(phonenr);
		return l.getFirst();
		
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