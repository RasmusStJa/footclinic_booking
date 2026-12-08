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
	
	//full run of create patient 
	@Test
	public void testCreatingPatient() throws DataAccessException 
	{
	//patient is created
	 Patient p = pntCtrl.createPatient();
	assertNotNull(p, "Patient has to be created succesfully");
	
	//patient into is added and checked if set
	pntCtrl.enterPatientInfo("Lars", "21967910", "smthsmth@gmail.com", "8070201232",
	"Højvangsvej 11", "1500", "Aalborg");
	assertNotNull(p.getName(), "Name must be filled in");
	assertNotNull(p.getPhonenr(), "Phonenr must be filled in");
	assertNotNull(p.getEmail(), "Email must be filled in");
	assertNotNull(p.getCpr(), "Cpr must be filled in");
	assertNotNull(p.getAddress(), "Address must be filled in");
	assertNotNull(p.getZipcode(), "Zipcode must be filled in");
	assertNotNull(p.getCity(), "City Must be filled in");
	
	//making sure current patient is set
	assertNotNull(pntCtrl.getCurrentPatient());
	
	//checking if patient was added to database
	pntCtrl.confirmPatient();
	assertNotNull(pntCtrl.findPatientByPhone("21967910"));
	}
	
	//Testing confirmPatient null
	public void creatPatientNullValues()
	{
	//Creation of patient
	Patient p = pntCtrl.createPatient();
	
	//Putting information onto patient
	pntCtrl.enterPatientInfo(null, null, null, null, null, null, null);
		
	//Check to see if patient was filled in correctly
	assertThrows(IllegalStateException.class, () -> {
    	pntCtrl.confirmPatient();
    }, "Expected IllegalStateException patient not filled in correctly. Contains null in certain values");
	}
}
