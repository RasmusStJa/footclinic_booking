package controller;

import model.Patient;
import db.PatientDAO;
import db.PatientDB;
import db.DataAccessException;

public class PatientController {
	
	private PatientDAO patientDAO;
	
	public PatientController() throws DataAccessException {
		// Instansierer DB-implementerignen (DAO-Pattern)
		this.patientDAO = new PatientDB();
	}
	
	/**
	 * Søger efter en patient ud fra tlf nr i DB
	 * Anvendes af Reservation controller i trin 1
	 */
	public Patient findPatientByPhone(String phone) throws DataAccessException {
		return patientDAO.findPatientByPhone(phone);
	}
}
