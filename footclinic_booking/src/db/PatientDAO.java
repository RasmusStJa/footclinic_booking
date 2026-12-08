package db;

import java.util.List;

import model.Patient;
import model.Treatment;

public interface PatientDAO {
	Patient findPatientByPhone(String phone) throws DataAccessException;
	void addPatient(Patient p) throws DataAccessException;
	List<Patient> getAllPatients() throws DataAccessException;
}
