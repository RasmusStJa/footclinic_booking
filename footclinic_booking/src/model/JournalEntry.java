package model;

import java.time.*;

public class JournalEntry {
	int id;
	LocalDate date;
	LocalDateTime time;
	Patient patient;
	Employee employee;
	
	JournalEntry(LocalDate date, LocalDateTime time, Patient p, Employee e) {
		//id = 0;
		setDate(date);
		setTime(time);
		setPatient(p);
		setEmployee(e);
	}

	public int getId() 				{ return id; 		}
	public LocalDate getDate() 		{ return date; 		}
	public LocalDateTime getTime() 	{ return time; 		}
	public Patient getPatient() 	{ return patient; 	}
	public Employee getEmployee() 	{ return employee; 	}

	public void setDate(LocalDate date) 		{ this.date = date; 		}
	public void setTime(LocalDateTime time) 	{ this.time = time; 		}
	public void setPatient(Patient patient) 	{ this.patient = patient; 	}
	public void setEmployee(Employee employee) 	{ this.employee = employee; }
}
