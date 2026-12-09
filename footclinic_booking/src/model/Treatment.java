package model;

import java.sql.ResultSet;
import java.sql.SQLException;

public class Treatment {
	private int treatmentId;
	private String name;
	private int durationMin;
	private double price;
	
	public Treatment(ResultSet rs) throws SQLException {
		this(rs.getInt("treatment_id"),
				rs.getString("name"),
				rs.getInt("duration_min"),
				rs.getDouble("price"));
	}
	
	public Treatment(String name, int durationMin, double price) {
		this(0, name, durationMin, price);
	}
	
	// TOM STANDARDKONSTRUKTØR (VIGTIG FOR DB-LAGET)
	public Treatment() {
	}
	
	public Treatment(int treatmentId, String name, int durationMin, double price) {
		setTreatmentId(treatmentId);
		setName(name);
		setDurationMin(durationMin);
		setPrice(price);

	}
	
	@Override
	public String toString() {
		return getName() + " (" + getDurationMin() + " min - " + getPrice() + " DKK)";
	}

	public int getTreatmentId() { return treatmentId; 	}
	public double getPrice() 	{ return price; 		}
	public String getName() 	{ return name; 			}
	public int getDurationMin() { return durationMin; 	}
	
	public void setTreatmentId(int treatmentId) { this.treatmentId = treatmentId; 	}
	public void setName(String name) 			{ this.name = name; 				}
	public void setDurationMin(int durationMin) { this.durationMin = durationMin; 	}
	public void setPrice(double price) 			{ this.price = price; 				}
}
