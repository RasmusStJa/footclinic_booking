package model;

import java.sql.Date;
import java.time.*;

public class JournalEntry {
	int entryNum;
	LocalDate date;
	String notes;
	Reservation reservation;
	
	public JournalEntry(int entryNum, Reservation reservation) {
		setEntryNum(entryNum);
		setDate(getReservation().getDate());
	}
	public JournalEntry(int entryNum, Reservation reservation, String notes) {
		setEntryNum(entryNum);
		setDate(getReservation().getDate());
		setNotes(notes);
	}
	
	public String getNotes()			{ return notes;								}
	public int getId() 					{ return entryNum; 							}
	public LocalDate getDate() 			{ return date; 								}
	public Patient getPatient() 		{ return getReservation().getPatient(); 	}
	public Employee getEmployee() 		{ return getReservation().getEmployee();	}
	public Reservation getReservation() { return reservation; 						}
	public Treatment getTreatment()		{ return getReservation().getTreatment(); 	}
	
	public void setReservation(Reservation r) 	{ this.reservation = r;					}
	public void setNotes(String notes)			{ this.notes = notes;					}
	private void setEntryNum(int entryNum) 		{ this.entryNum = entryNum; 			}
	public void setDate(Date date)				{ setDate(date.toLocalDate());			}
	public void setDate(String date) 			{ setDate(LocalDate.parse(date));		}
	public void setDate(LocalDate date) 		{ this.date = date; 					}
	
}
