package model;

public class Treatment {
	private int treatmentId;
	private String name;
	private int durationMin;
	private double price;
	
	public Treatment(int treatmentId, String name, int durationMin, double price) {
		this.treatmentId = treatmentId;
		this.name = name;
		this.durationMin = durationMin;
		this.price = price;
	}
	
	public Treatment(String name, int durationMin, double price) {
		this(0, name, durationMin, price);
	}

	public int getTreatmentId() {
		return treatmentId;
	}

	public void setTreatmentId(int treatmentId) {
		this.treatmentId = treatmentId;
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public int getDurationMin() {
		return durationMin;
	}

	public void setDurationMin(int durationMin) {
		this.durationMin = durationMin;
	}

	public double getPrice() {
		return price;
	}

	public void setPrice(double price) {
		this.price = price;
	}
	
	@Override
	public String toString() {
		return getName() + " (" + getDurationMin() + " min - " + getPrice() + " DKK)";
	}

}
