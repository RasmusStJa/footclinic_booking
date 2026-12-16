package model;

public class Patient extends Person {
	private String cpr;
	private String address;
	private String zipcode;
	private String city;
	
		
	public Patient(int id, String name, String phonenr, String email, String cpr, String address, String zipcode, String city) {
		super(id, name, phonenr, email);
		this.cpr = cpr;
		this.address = address;
		this.zipcode = zipcode;
		this.city = city;
	}
	
	public Patient(String name, String phonenr, String email, String cpr, String address, String zipcode, String city) {
		super(name, phonenr, email);
		this.cpr = cpr;
		this.address = address;
		this.zipcode = zipcode;
		this.city = city;
	}
	
	public Patient() {
	}

	public String getCpr() {
		return cpr;
	}

	public void setCpr(String cpr) {
		this.cpr = cpr;
	}

	public String getAddress() {
		return address;
	}

	public void setAddress(String address) {
		this.address = address;
	}

	public String getZipcode() {
		return zipcode;
	}

	public void setZipcode(String zipcode) {
		this.zipcode = zipcode;
	}

	public String getCity() {
		return city;
	}

	public void setCity(String city) {
		this.city = city;
	}
	
	public String getPhonenr(String phonenr) {
		return phonenr;
	}
	
	public void setInfo(String name, String phonenr, String email, String cpr,
			String address, String zipcode, String city)
	{
		setName(name);
		setPhonenr(phonenr);
		setEmail(email);
		setCpr(cpr);
		setAddress(address);
		setZipcode(zipcode);
		setCity(city);
	}
	
	@Override
	public String toString() {
		if (getPhonenr() == null) {
			return getName();
		}
		return getName() + " (" + getPhonenr().replaceAll("(.{2})", "$1 ").stripTrailing() + ")";
	}
}
