package controller;

import model.Reservation;
import model.Patient;
import model.Employee;
import model.Treatment;
import db.ReservationDAO;
import db.ReservationDB;
import db.DataAccessException;
import java.time.LocalDate;
import java.time.LocalTime;

public class ReservationController {

	private PatientController patientController;
	private EmployeeController employeeController;
	private TreatmentController treatmentController;
	private ReservationDAO reservationDAO;
	
	//Igangværende kladde/reservation (In-memory state)
	private Reservation currentReservation;
	
	public ReservationController() throws DataAccessException {
		this.patientController = new PatientController();
		this.employeeController = new EmployeeController();
		this.treatmentController = new TreatmentController();
		this.reservationDAO = new ReservationDB();
	}
	
	/**
	 * TRIN 1: Søg patient via telefonnummer og opret ny kladde-reservation
	 */
	public Patient findPatient(String phone) throws DataAccessException {
		Patient p = patientController.findPatientByPhone(phone);
		if (p != null) {
			// Opret ny tom kladde i memory og tilknyt patienten
			this.currentReservation = new Reservation();
			this.currentReservation.setPatient(p);
		}
		return p;
	}
	
	/**
	 * TRIN 2: Vælg og tilknyt behandler til kladden
	 */
	public Employee selectEmployee(int employeeId) throws DataAccessException {
		if(currentReservation == null) {
			throw new IllegalStateException("Start venligst ved at finde en patient først");
		}
		
		Employee e = employeeController.findEmployeeById(employeeId);
		if(e != null) {
			currentReservation.setEmployee(e);
		}
		return e;
	}
	
	/**
	 * TRIN 3: Vælg og tilknyt ydelse til kladden
	 */
	public Treatment selectTreatment(String treatmentName) throws DataAccessException {
		if(currentReservation == null) {
			throw new IllegalStateException("Start venligst ved at finde en patient først");
		}
		
		Treatment t = treatmentController.findTreatmentByName(treatmentName);
		if(t != null) {
			currentReservation.setTreatment(t);
		}
		return t;
	}
	
	/**
	 * TRIN 4: Tidsvalg og kalendervalidering mod SQL Server
	 */
	public boolean selectDateAndTime(LocalDate date, LocalTime startTime) throws DataAccessException {
		if(currentReservation == null || currentReservation.getEmployee() == null || currentReservation.getTreatment() == null) {
			throw new IllegalStateException("Patient, behandler og behandling skal være valgt før tidsvalg");
		}
		// Tjek i DB om behandleren er ledig på det valgt tidspunkt
		boolean available = reservationDAO.isTimeAvailable(currentReservation.getEmployee().getId(), date, startTime, currentReservation.getTreatment().getDurationMin());
		if(available) {
			currentReservation.setDate(date);
			currentReservation.setStartTime(startTime);
			return true;
		}
		return false; // Tidspunktet er optaget
	}
	
	/**
	 * TRIN 5: Bekræft og gem reservationen i SQL Server
	 */
	public boolean confirmReservation() throws DataAccessException {
		if(currentReservation == null ||
				currentReservation.getPatient() == null ||
				currentReservation.getEmployee() == null ||
				currentReservation.getTreatment() == null ||
				currentReservation.getDate() == null ||
				currentReservation.getStartTime() == null) {
			throw new IllegalStateException("Reservation er ikke udfyldt korrekt og kan derfor ikke gemmes i systemet");
		}
		
		// Opdater status og gem i databasen via DAO
		currentReservation.setStatus("Booket");
		boolean success = reservationDAO.addReservation(currentReservation);
		
		if(success) {
			//nulstil kladde efter successfuldt booking er gemt så systemet er klar til næste reservation
			this.currentReservation = null;
		}
		return success;
	}
	
	/**
	 * Hent ingangværende kladde reservation(til visning i UI undervejs)
	 */
	public Reservation getCurrentReservation() {
		return currentReservation;
	}
	
	/**
	 * Annuller kladde reservation(hvis patient eller medarbejder aflyser undervejs/før bekræftelse)
	 */
	public void cancelReservation() {
		this.currentReservation = null;
	}
}
