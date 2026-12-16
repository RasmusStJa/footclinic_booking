package db;

import model.*;

public interface JournalDAO {
	JournalEntry findByEntry(Reservation r) throws DataAccessException;
	boolean updateJournalEntry(JournalEntry j) throws DataAccessException;
	void addJournalEntry(JournalEntry j) throws DataAccessException;
	Reservation findOldReservationJournals(String phonenr) throws DataAccessException;
}
