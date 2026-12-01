package model;

import java.time.LocalDate;
import java.time.LocalTime;

public class Reservation {
	private int reservationId;
	private LocalDate date;
	private LocalTime startTime;
	private String status;
	
	private Patient patient;
	private Employee employee;
	private Treatment treatment;
	
	public Reservation() {
		this.status = "*Kladde*";
	}
	
	public Reservation(int reservationId, LocalDate date, LocalTime startTime, String status, Patient patient, Employee employee, Treatment treatment) {
		this.reservationId = reservationId;
		this.date = date;
		this.startTime = startTime;
		this.status = status;
		this.patient = patient;
		this.employee = employee;
		this.treatment = treatment;
	}
	
//	beregning af sluttid udfra startid
	public LocalTime getEndTime() {
		if (startTime != null && treatment != null) {
			return startTime.plusMinutes(treatment.getDurationMin());
		}
		return null;
	}

	public int getReservationId() {
		return reservationId;
	}

	public void setReservationId(int reservationId) {
		this.reservationId = reservationId;
	}

	public LocalDate getDate() {
		return date;
	}

	public void setDate(LocalDate date) {
		this.date = date;
	}

	public LocalTime getStartTime() {
		return startTime;
	}

	public void setStartTime(LocalTime startTime) {
		this.startTime = startTime;
	}

	public String getStatus() {
		return status;
	}

	public void setStatus(String status) {
		this.status = status;
	}

	public Patient getPatient() {
		return patient;
	}

	public void setPatient(Patient patient) {
		this.patient = patient;
	}

	public Employee getEmployee() {
		return employee;
	}

	public void setEmployee(Employee employee) {
		this.employee = employee;
	}

	public Treatment getTreatment() {
		return treatment;
	}

	public void setTreatment(Treatment treatment) {
		this.treatment = treatment;
	}
	
	
}
