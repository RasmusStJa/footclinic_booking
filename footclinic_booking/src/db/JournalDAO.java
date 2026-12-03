package db;

import model.*;

public interface JournalDAO {
	JournalEntry findByEntryID(int JournalEntryID) throws DataAccessException;
	boolean updateJournalEntry(JournalEntry je) throws DataAccessException;
	int getPatientIDByJournalID(int JournalEntryID) throws DataAccessException;
	int getEmployeeIDByJournalID(int JournalEntryID) throws DataAccessException;
}
