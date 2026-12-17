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
import java.util.List;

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
			currentReservation = new Reservation();
			currentReservation.setPatient(p);
		}
		return p;
	}
	
	/**
	 * TRIN 2: Vælg og tilknyt behandler til kladden
	 */
	public Employee selectEmployee(int employeeId) throws DataAccessException {
		if(currentReservation == null) {
			throw new IllegalStateException("Please choose a patient first");
		}
		
		Employee e = employeeController.findEmployeeById(employeeId);
		if (e != null) {
			//Forretningsregel: kun bahndlere kan tilknyttes en reservation
			if (!"Behandler".equalsIgnoreCase(e.getType())) {
				throw new IllegalArgumentException("Employee: " + e.getName() + " is of type: " + e.getType() + " and can't be selected as 'Behandler'");
			}
			
			currentReservation.setEmployee(e);
		}
		return e;
	}
	
	/**
	 * TRIN 3: Vælg og tilknyt ydelse til kladden
	 */
	public Treatment selectTreatment(String treatmentName) throws DataAccessException {
		if(currentReservation == null) {
			throw new IllegalStateException("Please choose a patient first");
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
			throw new IllegalStateException("Patient, practitioner and treatment must be selected before choosing date and time");
		}
		
		if(date == null)
		{
			throw new IllegalArgumentException("Date can't be null");
		}
		
		if(startTime == null)
		{
			throw new IllegalArgumentException("Time can't be null");
		}
		
		//Forretningsregel: dato kan ikke være i fortiden
		if (date.isBefore(LocalDate.now())) {
			throw new IllegalArgumentException("Date can't be in the past");
		}
		if (date.isEqual(LocalDate.now()) && startTime.isBefore(LocalTime.now())) {
			throw new IllegalArgumentException("Selected time has already passed today");
		}
		
		//Forretningsregel: skal ligge inden for klinikkens åbningstider (f.eks kl 08:00 - 17:00)
		int durationMin = currentReservation.getTreatment().getDurationMin();
		LocalTime endTime = startTime.plusMinutes(durationMin);
		
		LocalTime openingTime = LocalTime.of(8, 0);
		LocalTime closingTime = LocalTime.of(17, 0);
		
		if (startTime.isBefore(openingTime) || endTime.isAfter(closingTime)) {
			throw new IllegalArgumentException(
					String.format("Treatment (kl. %s - %s) is outside of clinic's open hours (kl. 08:00 - 17:00)", startTime, endTime)
				);
		}
		
		int ignoreId =(currentReservation.getReservationId() > 0) ? currentReservation.getReservationId() : -1;
		
		// Tjek i DB om behandleren er ledig på det valgt tidspunkt
		boolean available = reservationDAO.isTimeAvailable(currentReservation.getEmployee().getId(), date, startTime, durationMin, ignoreId);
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
	public synchronized boolean confirmReservation() throws DataAccessException {
		if(currentReservation == null ||
				currentReservation.getPatient() == null ||
				currentReservation.getEmployee() == null ||
				currentReservation.getTreatment() == null ||
				currentReservation.getDate() == null ||
				currentReservation.getStartTime() == null) {
			throw new IllegalStateException("Reservation isn't filled correctly and can't be saved in the system");
		}
		
		int durationMin = currentReservation.getTreatment().getDurationMin();
		int ignoreId = (currentReservation.getReservationId() > 0) ? currentReservation.getReservationId() : -1;
		
		boolean available = reservationDAO.isTimeAvailable(
				currentReservation.getEmployee().getId(),
				currentReservation.getDate(),
				currentReservation.getStartTime(),
				durationMin,
				ignoreId
		);
		
		if (!available) {
			return false; // time slot has been either fully or partially taken by another reservation
		}
		
		// Opdater status og gem i databasen via DAO
		currentReservation.setStatus("CONFIRMED");
		boolean success = reservationDAO.addReservation(currentReservation);
		
		if(success) {
			//nulstil kladde efter successfuldt booking er gemt så systemet er klar til næste reservation
			currentReservation = null;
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
		currentReservation = null;
	}
	
	public List<Employee> getAllEmployees() throws DataAccessException {
		return employeeController.getAllEmployees();
	}
	
	public List<Treatment> getAllTreatments() throws DataAccessException {
		return treatmentController.getAllTreatments();
	}
	
	public boolean isTimeAvailable(int employeeId, LocalDate date, LocalTime startTime, int durationMin) throws DataAccessException {
		int ignoreId = -1;
		if (currentReservation != null && currentReservation.getReservationId() > 0) {
			ignoreId = currentReservation.getReservationId();
		}
		
		return reservationDAO.isTimeAvailable(employeeId, date, startTime, durationMin, ignoreId);
	}
	
	public List<Reservation> getReservationsForDate(LocalDate date) throws DataAccessException {
		return reservationDAO.getReservationsForDate(date);
	}
	
	public List<Reservation> getUpcomingReservationsByPatient(int patientId) throws DataAccessException {
		return reservationDAO.getUpcomingReservationsByPatient(patientId);
	}
	
	public void selectReservationToUpdate(Reservation selectedReservation) {
		currentReservation = selectedReservation;
	}
	
	public synchronized boolean confirmUpdateReservation() throws DataAccessException {
		if (currentReservation == null ||
				currentReservation.getReservationId() <= 0 ||
				currentReservation.getEmployee() == null ||
				currentReservation.getTreatment() == null ||
				currentReservation.getDate() == null ||
				currentReservation.getStartTime() == null) {
			return false;
		}
		
		boolean available = isTimeAvailable(
			currentReservation.getEmployee().getId(),
			currentReservation.getDate(),
			currentReservation.getStartTime(),
			currentReservation.getTreatment().getDurationMin()
		);
		
		if (available) {
			boolean updated = reservationDAO.updateReservation(currentReservation);
			JournalController journalCtrl = new JournalController();
			if (journalCtrl.getJournalEntry(currentReservation) == null) {
				journalCtrl.confirmJournalEntry(currentReservation);
			}
			
			if (updated) {
				currentReservation = null;
				return true;
			}
		}
		return false;
	}

	public boolean updateReservationStatus(Reservation r) throws DataAccessException {
		if (r == null || r.getReservationId() <= 0) {
			return false;
		}
		return reservationDAO.updateReservation(r);
	}
	
	public Reservation findOldReservationJournals(String phonenr) throws DataAccessException
	{
		return reservationDAO.findOldReservationJournals(phonenr);
	}
}