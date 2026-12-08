package controller;

import static org.junit.jupiter.api.Assertions.assertNotNull;

import java.io.IOException;
import java.sql.SQLException;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;


import db.DataAccessException;
import db.TestUtilitiesDB;
import model.Patient;

public class PatientControllerTest {
	
	private PatientController pntCtrl;
	
	@BeforeEach
	public void setUp() throws DataAccessException, SQLException, IOException {
		pntCtrl = new PatientController();
		TestUtilitiesDB.cleanDB();
		TestUtilitiesDB.createTablesDB();
		TestUtilitiesDB.insertDataDB();
	}
	
	@Test
	public void testCreatingPatient() throws DataAccessException 
	{
	 Patient p = pntCtrl.createPatient();
	assertNotNull(p, "Patient has to be created succesfully");
	pntCtrl.enterPatientInfo("Lars", "21967910", "smthsmth@gmail.com", "8070201232",
	"Højvangsvej 11", "1500", "Aalborg");
	assertNotNull(p.getName(), "Name must be filled in");
	assertNotNull(p.getPhonenr(), "Phonenr must be filled in");
	assertNotNull(p.getEmail(), "Email must be filled in");
	assertNotNull(p.getCpr(), "Cpr must be filled in");
	assertNotNull(p.getAddress(), "Address must be filled in");
	assertNotNull(p.getZipcode(), "Zipcode must be filled in");
	assertNotNull(p.getCity(), "City Must be filled in");
	assertNotNull(pntCtrl.getCurrentPatient());
	pntCtrl.createPatient();
	assertNotNull(pntCtrl.findPatientByPhone("21967910"));
	
	}
}
