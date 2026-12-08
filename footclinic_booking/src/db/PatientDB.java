package db;

import model.Patient;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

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
}
