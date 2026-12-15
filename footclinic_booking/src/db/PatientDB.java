package db;

import model.Patient;
import model.Treatment;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class PatientDB implements PatientDAO {

	@Override
	public Patient findPatientByPhone(String phonenr) throws DataAccessException {
		// SQL SELECT der kobler Person, Patient og Zipcode sammen (3NF)
		String sql = "SELECT p.person_id AS id, CONCAT(p.first_name, ' ', p.last_name) AS name, p.phone AS phonenr, p.email, " +
					"pat.cpr, pat.address, pat.zipcode, z.city " +
					"FROM Person p " +
					"JOIN Patient pat ON p.person_id = pat.patient_id " +
					"LEFT JOIN Zipcode z ON pat.zipcode = z.zipcode " +
					"WHERE p.phone = ?";
		
		Patient patient = null;
		
		try (Connection con = DBConnection.getInstance().getConnection();
				PreparedStatement stmt = con.prepareStatement(sql)) {
				
			stmt.setString(1, phonenr);
			
			try (ResultSet rs = stmt.executeQuery()) {
				if (rs.next()) {
					// instansierer Patient
					patient = new Patient(
							rs.getInt("id"),
							rs.getString("name"),
							rs.getString("phonenr"),
							rs.getString("email"),
							rs.getString("cpr"),
							rs.getString("address"),
							rs.getString("zipcode"),
							rs.getString("city")
							);
				}
			}
		} catch (SQLException e) {
			throw new DataAccessException("Fejl ved søgning efter patient med tlf: " + phonenr, e);
		}
		return patient;
	}

	@Override
	public void addPatient(Patient p) throws DataAccessException {
		String sql1 = "INSERT INTO PERSON (first_name, last_name, phone, email) VALUES (?, ?, ?, ?)";
		String sql2 = "IF NOT EXISTS (SELECT 1 FROM Zipcode WHERE zipcode = ?) INSERT INTO Zipcode (zipcode, city) VALUES (?, ?)";
		String sql3 = "INSERT INTO PATIENT (patient_id ,cpr, address, zipcode) VALUES (?, ?, ?, ?)";
		
		try (Connection c = DBConnection.getInstance().getConnection();) {
			
			try(PreparedStatement ps = c.prepareStatement(sql2))
			{
				ps.setString(1, p.getZipcode());
				ps.setString(2, p.getZipcode());
				ps.setString(3, p.getCity());
				ps.executeUpdate();
			}
			
			try(PreparedStatement ps = c.prepareStatement(sql1, Statement.RETURN_GENERATED_KEYS))
			{
				String[] arr = p.getName().split(" ");
				String firstName = arr[0];
				String lastName = arr [1];
				ps.setString(1, firstName);
				ps.setString(2, lastName);
				ps.setString(3, p.getPhonenr());
				ps.setString(4, p.getEmail());
				ps.executeUpdate();
				
				ResultSet keys = ps.getGeneratedKeys();
				if (keys.next()) {
					p.setId(keys.getInt(1));
				}
				            }
		
			try(PreparedStatement ps = c.prepareStatement(sql3))
			{
				ps.setInt(1, p.getId());
				ps.setString(2, p.getCpr());
				ps.setString(3, p.getAddress());
				ps.setString(4, p.getZipcode());
				ps.executeUpdate();
				
//				int newId = DBConnection.getInstance().executeInsertWithIdentity(ps);
//				if (newId > 0) {
//				                p.setId(newId);
//				}
				}
		}	
		 catch (SQLException ex) {
			throw new DataAccessException("Kunne ikke oprette patient", ex);
		
		}
}


	@Override
	public List<Patient> getAllPatients() throws DataAccessException {
		List<Patient> list = new ArrayList<>();
		String sql = "SELECT p.person_id AS id, CONCAT(p.first_name, ' ', p.last_name) AS name, p.phone AS phonenr, p.email, " +
					"pat.cpr, pat.address, pat.zipcode, z.city " +
					"FROM Person p " +
					"JOIN Patient pat ON p.person_id = pat.patient_id " +
					"LEFT JOIN Zipcode z ON pat.zipcode = z.zipcode";
		
		try (Connection con = DBConnection.getInstance().getConnection();
			PreparedStatement stmt = con.prepareStatement(sql);
			ResultSet rs = stmt.executeQuery()) {
			while (rs.next()) {
				list.add(new Patient(
					rs.getInt("id"),
					rs.getString("name"),
					rs.getString("phonenr"),
					rs.getString("email"),
					rs.getString("cpr"),
					rs.getString("address"),
					rs.getString("zipcode"),
					rs.getString("city")
					)
				);
			}
		} catch (SQLException e) {
			throw new DataAccessException("Failure loading all patients", e);
		}
		return list;
	}
	/*
	 * @Override
	public List<Treatment> getAllTreatments() throws DataAccessException {
		List<Treatment> list = new ArrayList<>();
		String sql = "SELECT treatment_id, name, duration_min, price FROM Treatment";
		
		try (Connection con = DBConnection.getInstance().getConnection();
				PreparedStatement stmt = con.prepareStatement(sql);
				ResultSet rs = stmt.executeQuery()) {
			while (rs.next()) {
				list.add(new Treatment(rs.getInt("treatment_id"), rs.getString("name"), rs.getInt("duration_min"), rs.getDouble("price")));
			}
		} catch (SQLException e) {
			throw new DataAccessException("Failure loading all treatments", e);
		}
		return list;
	}
	 * 
	 */
}
