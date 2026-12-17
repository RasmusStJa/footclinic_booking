package db;

import model.Treatment;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class TreatmentDB implements TreatmentDAO {
	private static final String FIND_TREATMENT 		= "SELECT treatment_id, name, duration_min, price FROM Treatment WHERE name = ?";
	private static final String INSERT_TREATMENT 	= "INSERT INTO Treatment (treatment_id, name, duration_min, price) VALUES (?, ?, ?, ?)";
	private static final String UPDATE_TREATMENT 	= "UPDATE Treatment SET (name, duration_min, price) VALUES (?, ?, ?) WHERE entry_id = ?";
	private static final String DELETE_TREATMENT	= "DELETE FROM Treatment WHERE treatment_id = ?";
	
	@Override
	public Treatment findTreatmentByName(String name) throws DataAccessException {	
		Treatment t = null;
		try (Connection con = DBConnection.getInstance().getConnection();
				PreparedStatement stmt = con.prepareStatement(FIND_TREATMENT)) {
			stmt.setString(1, name);
			
			try (ResultSet rs = stmt.executeQuery()) {
				if(rs.next()) {
					t = new Treatment(rs);
				}
			}
		} catch (SQLException e) {
			throw new DataAccessException("Error finding treatment: " + name, e);
		}
		return t;
	}

	@Override
	public void addTreatment(Treatment t) throws DataAccessException {			
		try (Connection con = DBConnection.getInstance().getConnection();
			PreparedStatement ps = con.prepareStatement(INSERT_TREATMENT, Statement.RETURN_GENERATED_KEYS)) {
			
			ps.setInt(1, 	t.getTreatmentId());
			ps.setString(2, t.getName());
			ps.setInt(3, 	t.getDurationMin());
			ps.setDouble(4, t.getPrice());
			ps.executeUpdate();
		} catch (SQLException e) {
			throw new DataAccessException("Could not add treatment: " + e.getMessage(), e);
		}
	}
	
	@Override
	public void updateTreatment(Treatment t) throws DataAccessException {
		try (Connection con = DBConnection.getInstance().getConnection();
				PreparedStatement ps = con.prepareStatement(UPDATE_TREATMENT)) {
			
			ps.setInt(1, 	t.getTreatmentId());
			ps.setString(2, t.getName());
			ps.setInt(3, 	t.getDurationMin());
			ps.setDouble(4, t.getPrice());
		} catch (SQLException e) {
			throw new DataAccessException("Could not update treatment: " + e.getMessage(), e);
		}
	}

	@Override
	public void deleteTreatment(Treatment t) throws DataAccessException {
		try (Connection con = DBConnection.getInstance().getConnection();
				PreparedStatement stmt = con.prepareStatement(DELETE_TREATMENT)) {
			stmt.executeQuery();
		} catch (SQLException e) {
			throw new DataAccessException("Error deleting treatment: " + t, e);
		}		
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
