package db;

import model.Treatment;

public interface TreatmentDAO {
	Treatment findTreatmentByName(String name) throws DataAccessException;
}
