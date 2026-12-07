package model;

import java.time.LocalDate;
import java.time.LocalTime;

public class Reservation {
	enum Status {
		UNCONFIRMED,
		CONFIRMED,
		CANCELLED,
		DELETED
	}
	
	private int reservationId;
	private LocalDate date;
	private LocalTime startTime;
	private Status status;
	
	private Patient patient;
	private Employee employee;
	private Treatment treatment;
	
	public Reservation() {
		setStatus(Status.UNCONFIRMED);
	}
	
	//Status as String
	public Reservation(int reservationId, LocalDate date, LocalTime startTime, String status, Patient patient, Employee employee, Treatment treatment) {
		setReservationId(reservationId);
		setDate(date);
		setStartTime(startTime);
		setStatus(status);
		setPatient(patient);
		setEmployee(employee);
		setTreatment(treatment);
	}
	
	//Status as enum
	public Reservation(int reservationId, LocalDate date, LocalTime startTime, Status status, Patient patient, Employee employee, Treatment treatment) {
		setReservationId(reservationId);
		setDate(date);
		setStartTime(startTime);
		setStatus(status);
		setPatient(patient);
		setEmployee(employee);
		setTreatment(treatment);
	}
	
	//Calcualtes startTime from endtime and treatment duration
	public LocalTime getEndTime() {
		if (startTime == null || treatment == null) { return null; }
		return startTime.plusMinutes(treatment.getDurationMin());
	}
	public int getReservationId() 	{ return reservationId; 			}
	public LocalDate getDate() 		{ return date; 						}
	public LocalTime getStartTime() { return startTime; 				}
	public Status getStatus() 		{ return status; 					}
	public String getStatusString() { return getStatus().toString();	}
	public Patient getPatient() 	{ return patient; 					}
	public Employee getEmployee() 	{ return employee; 					}
	public Treatment getTreatment() { return treatment; 				}
	
	public void setReservationId(int reservationId) { this.reservationId = reservationId; 	}
	public void setStartTime(LocalTime startTime) 	{ this.startTime = startTime; 			}
	public void setStatus(String status) 			{ setStatus(Status.valueOf(status)); 	}
	public void setStatus(Status status) 			{ this.status = status; 				}
	public void setPatient(Patient patient) 		{ this.patient = patient; 				}
	public void setDate(LocalDate date) 			{ this.date = date; 					}
	public void setEmployee(Employee employee) 		{ this.employee = employee; 			}
	public void setTreatment(Treatment treatment) 	{ this.treatment = treatment; 			
	}
}
