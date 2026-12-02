package db;

import model.Patient;

public interface PatientDAO {
	Patient findPatientByPhone(String phone) throws DataAccessException;
}
