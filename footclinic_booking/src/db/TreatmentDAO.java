package db;

import java.util.List;

import model.Treatment;

public interface TreatmentDAO {
	Treatment findTreatmentByName(String name) throws DataAccessException;
	List<Treatment> getAllTreatments() throws DataAccessException;
}
