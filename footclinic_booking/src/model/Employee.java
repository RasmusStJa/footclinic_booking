package model;

import java.util.ArrayList;

public class Employee extends Person {
	private String type;
	private ArrayList<Treatment> treatments = new ArrayList<>();
//	evt liste af treatments for employee som id DCD'en?
	
	public Employee(int id, String name, String phonenr, String email, String type) {
		super(id, name, phonenr, email);
		this.type = type;
	}
	
	// TOM STANDARDKONSTRUKTØR (VIGTIG FOR DB-LAGET)
	public Employee() {
	}
	
	public Employee(String name, String phonenr, String email, String type) {
		super(name, phonenr, email);
		this.type = type;
	}

	public String getType() {
		return type;
	}

	public void setType(String type) {
		this.type = type;
	}
	
    public ArrayList<Treatment> getTreatment() {
    	return treatments; 
    }
    
    public void addTreatment(Treatment t) {
    	if (t != null && !treatments.contains(t)) {
    		treatments.add(t);    	 
    }
  }
	@Override
	public String toString() {
		return getName() + " (" + getType() + ")";
	}

}
