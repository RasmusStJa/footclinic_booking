package db;

import model.Treatment;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class TreatmentDB implements TreatmentDAO {

	@Override
	public Treatment findTreatmentByName(String name) throws DataAccessException {
		String sql = "SELECT treatment_id, name, duration_min, price FROM Treatment WHERE name = ?";
		
		Treatment treatment = null;
		
		try (Connection con = DBConnection.getInstance().getConnection();
				PreparedStatement stmt = con.prepareStatement(sql)) {
			
			stmt.setString(1, name);
			
			try (ResultSet rs = stmt.executeQuery()) {
				if(rs.next()) {
					treatment = new Treatment(
							rs.getInt("treatment_id"),
							rs.getString("name"),
							rs.getInt("duration_min"),
							rs.getDouble("price")
							);
				}
			}
		} catch (SQLException e) {
			throw new DataAccessException("fejl ved søgning efter behandling/treatment med navn: " + name, e);
		}
		return treatment;
	}
	
	@Override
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
}
