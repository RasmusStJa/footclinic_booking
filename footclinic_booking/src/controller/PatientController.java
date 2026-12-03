package controller;

import model.Patient;
import db.PatientDAO;
import db.PatientDB;
import db.DataAccessException;

public class PatientController {
	
	private PatientDAO patientDAO;
	
	public PatientController() throws DataAccessException {
		// Instansierer DB-implementerignen (DAO-Pattern)
		this.patientDAO = new PatientDAO;
	}
}
