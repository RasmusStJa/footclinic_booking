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
		String sql = "INSERT INTO Patient (name, phonenr, email, cpr, address, zipcode, city) VALUES (?, ?, ?, ?, ?, ?, ?)";
		try (Connection c = con(); PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
			ps.setString(1, p.getName());
			ps.setString(2, p.getPhonenr());
			ps.setString(3, p.getEmail());
			ps.setString(4, p.getCpr());
			ps.setString(5, p.getAddress());
			ps.setString(6, p.getZipcode());
			ps.setString(7, p.getCity());
			ps.executeUpdate();

			ResultSet keys = ps.getGeneratedKeys();
			if (keys.next()) {
				p.setId(keys.getInt(1));
			}
		} catch (SQLException ex) {
			throw new DataAccessException("Kunne ikke oprette patient", ex);
		}
	}
		
	private Connection con() {
		// TODO Auto-generated method stub
		return null;
}

	@Override
	public List<Patient> getAllPatients() throws DataAccessException {
		List<Patient> list = new ArrayList<>();
		String sql = "SELECT name, phonenr, email, cpr, address, zipcode, city FROM Patient";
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
