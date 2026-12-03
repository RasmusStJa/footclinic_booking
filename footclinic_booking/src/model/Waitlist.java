package model;

import java.util.ArrayList;

public class Waitlist {
	
	private Treatment treatment;
	private ArrayList<Patient> patients;
	
	
	public Waitlist(Treatment treatment, ArrayList<Patient> patients) {
		super();
		this.treatment = treatment;
		this.patients = patients;
	}

	public void addPatient(Patient p)
	{
		patients.add(p);
	}
	
	public void removePatient(Patient p)
	{
		patients.remove(p);
	}
}
