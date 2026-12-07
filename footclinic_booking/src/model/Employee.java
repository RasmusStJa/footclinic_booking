package model;

public class Employee extends Person {
	private String type;
//	evt liste af treatments for employee som id DCD'en?
	
	public Employee(int id, String name, String phonenr, String email, String type) {
		super(id, name, phonenr, email);
		this.type = type;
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
	
	@Override
	public String toString() {
		return getName() + " (" + getType() + ")";
	}

}
