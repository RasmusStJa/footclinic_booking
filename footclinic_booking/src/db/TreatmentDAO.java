package db;

import java.util.List;

import model.JournalEntry;
import model.Treatment;

public interface TreatmentDAO {
	void addTreatment(Treatment t) throws DataAccessException;
	Treatment findTreatmentByName(String name) throws DataAccessException;
	void updateTreatment(Treatment t) throws DataAccessException;
	void deleteTreatment(Treatment t) throws DataAccessException;
	List<Treatment> getAllTreatments() throws DataAccessException;
	List<JournalEntry> findOldReservation(String phonenr) throws DataAccessException;

}
