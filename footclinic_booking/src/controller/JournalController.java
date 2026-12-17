package controller;

import java.time.LocalDate;

import db.*;
import model.*;

public class JournalController {
	private JournalDAO journalDAO;
	private JournalEntry currentJournalEntry;
	
	public JournalController() {
		journalDAO = new JournalDB();
	}
	
	public JournalEntry getJournalEntry(Reservation r) throws DataAccessException {
		if (r == null) {
			this.currentJournalEntry = null;
			return null;
		}
		try {
			currentJournalEntry = journalDAO.findByEntry(r);
			
			if (currentJournalEntry == null) {
				createJournalEntry();
			}
			currentJournalEntry.setReservation(r);
		} catch (DataAccessException e) {
			throw new DataAccessException("Couldn't get joural by entry: "+e.getMessage(), e);
		}
		return currentJournalEntry;
	}
	
	public JournalEntry createJournalEntry() {
		this.currentJournalEntry = new JournalEntry(0, null);
		return currentJournalEntry;
	}
	public JournalEntry createJournalEntry(Reservation r) {
		this.currentJournalEntry = new JournalEntry(0, r);
		return currentJournalEntry;
	}
	public String getNotes() { return (currentJournalEntry != null && currentJournalEntry.getNotes() != null) ? currentJournalEntry.getNotes() : ""; }
	public void setNotes(String notes) {
		if (currentJournalEntry == null) {
			createJournalEntry();
		}
		currentJournalEntry.setNotes(notes);
	}
	public void informationJournalEntry(Reservation r) 	{ 
		if (currentJournalEntry == null) {
			createJournalEntry();
		}
		if (r != null) {
			currentJournalEntry.setReservation(r);
		}
	}
	public void updateJournalEntry(String notes) {
		if (currentJournalEntry == null) {
			createJournalEntry();
		}
		currentJournalEntry.setNotes(notes);
	}
	public void confirmJournalEntry(Reservation r) throws DataAccessException {
		if (currentJournalEntry == null) {
			createJournalEntry();
		}
		if (r != null) {
			currentJournalEntry.setReservation(r);
		}
		if (currentJournalEntry.getDate() == null) {
			currentJournalEntry.setDate(LocalDate.now());
		}
		if (currentJournalEntry.getReservation() == null) {
			throw new IllegalStateException("Journalnotatet er ikke tilknyttet en gyldig reservation og kan ikke gemmes.");
		}
		
		journalDAO.addJournalEntry(currentJournalEntry);
	}

	public void confirmJournalEntry() throws DataAccessException {
		confirmJournalEntry(currentJournalEntry != null ? currentJournalEntry.getReservation() : null);
	}
	public Reservation findOldReservationJournals(String phonenr) throws DataAccessException
	{
		return journalDAO.findOldReservationJournals(phonenr);
	}
}