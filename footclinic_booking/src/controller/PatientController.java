package controller;

import model.Patient;
import model.Reservation;
import db.PatientDAO;
import db.PatientDB;

import java.util.stream.Stream;


import java.util.List;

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
		if(Stream.of(name, phonenr, email, cpr, address, zipcode, city).anyMatch(null))
		{
			throw new IllegalArgumentException("Patient information must not be null");
		}
		else {
			currentPatient.setInfo(name, phonenr, email, cpr, address, zipcode, city);
		}
	}
	
	public List<Patient> getAllPatients() throws DataAccessException {
		return patientDAO.getAllPatients();
	}
	
	public List<Patient> getAllPatients() throws DataAccessException {
		return patientDAO.getAllPatients();
	}

	
	public void confirmPatient() throws DataAccessException
	{
		if(currentPatient == null ||
				currentPatient.getName() == null ||
				currentPatient.getPhonenr() == null ||
				currentPatient.getEmail() == null ||
				currentPatient.getCpr() == null ||
				currentPatient.getAddress() == null ||
		     	currentPatient.getZipcode() == null ||
		    	currentPatient.getCity() == null){
			throw new IllegalStateException("Patient is missing information and can't be saved in the system");
		}
		
		// Gem i databasen via DAO
		patientDAO.addPatient(currentPatient);
		this.currentPatient = null;
		}

	public Patient getCurrentPatient()
	{
		return currentPatient;
	}
	
	