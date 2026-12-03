package model;

import java.sql.Date;
import java.time.*;

public class JournalEntry {
	int id;
	LocalDate date;
	Patient patient;
	Employee employee;
	String notes;

	JournalEntry(int id, LocalDate date, Patient p, Employee e) {
		setId(id);
		setDate(date);
		setPatient(p);
		setEmployee(e);
	}
	
	JournalEntry(LocalDate date, Patient p, Employee e) {
		//id = 0;
		setDate(date);
		setPatient(p);
		setEmployee(e);
	}
	/*
	JournalEntry(LocalDate date, LocalDateTime time, int patient_id, int employee_id) {
		//id = 0;
		setDate(date);
		setTime(time);
		setPatient());
		setEmployee(e);
	}
	*/
	
	public String getNotes()		{ return notes;		}
	public int getId() 				{ return id; 		}
	public LocalDate getDate() 		{ return date; 		}
	public Patient getPatient() 	{ return patient; 	}
	public Employee getEmployee() 	{ return employee; 	}
	
	public void setNotes(String notes)			{ this.notes = notes;					}
	private void setId(int id) 					{ this.id = id; 						}
	public void setDate(Date date)				{ setDate(date.toLocalDate());			}
	public void setDate(String date) 			{ setDate(LocalDate.parse(date));		}
	public void setDate(LocalDate date) 		{ this.date = date; 					}
	public void setPatient(Patient patient) 	{ this.patient = patient; 				}
	public void setEmployee(Employee employee) 	{ this.employee = employee; 			}
	
	@Override
	public String toString() {
		return "JournalEntry [id=" + id + ", date=" + date + ", patient=" + patient + ", employee=" + employee
				+ ", notes=" + notes + "]";
	}
}
