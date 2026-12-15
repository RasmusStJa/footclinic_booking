package controller;

import db.*;
import model.*;

public class JournalController {
	private JournalDAO journalDAO;
	private JournalEntry currentJournalEntry;
	
	public JournalController() {
		journalDAO = new JournalDB();
	}
	
	public JournalEntry getJournalEntry(Reservation r) throws DataAccessException {
		try {
			currentJournalEntry = journalDAO.findByEntry(r);
		} catch (DataAccessException e) {
			throw new DataAccessException("Could get joural by entry: "+e.getMessage(), e);
		}
		return currentJournalEntry;
	}
	
	public JournalEntry createJournalEntry() {
		this.currentJournalEntry = new JournalEntry(0, null);
		return currentJournalEntry;
	}
	public String getNotes() { return currentJournalEntry.getNotes(); }
	public void setNotes(String notes) { currentJournalEntry.setNotes(notes); }
	public void informationJournalEntry(Reservation r) 	{ currentJournalEntry.setReservation(r); }
	public void updateJournalEntry(String notes) 		{ currentJournalEntry.setNotes(notes); }
	public void confirmJournalEntry() throws DataAccessException {
		if (currentJournalEntry.getDate() == null || currentJournalEntry.getReservation() == null) {
			throw new IllegalStateException("JournalEntry isn't filled correctly and can't be saved in the system");
		}
		journalDAO.addJournalEntry(currentJournalEntry);
	}
}
