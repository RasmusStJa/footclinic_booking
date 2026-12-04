package controller;

import model.Patient;
import model.Reservation;
import db.PatientDAO;
import db.PatientDB;
import db.DataAccessException;

public class PatientController {
	
	private PatientDAO patientDAO;
	
	//Igangværende patient (In-memory state)
		private Patient currentPatient;
	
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
	
	public Patient createPatient()
	{
		return currentPatient = new Patient(null, null, null, null, null, null, null);
	}
	
	public void enterPatientInfo(String name, String phonenr, String email, String cpr,
String address, String zipcode, String city) {
		currentPatient.setInfo(name, phonenr, email, cpr, address, zipcode, city);
	}
	
	public void confirmPatient()
	{
		
	}
}
