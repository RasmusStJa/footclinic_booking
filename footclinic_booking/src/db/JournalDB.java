package db;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import model.JournalEntry;

public class JournalDB implements JournalDAO{
	
	private static final String UPDATE_NOTES =
			"UPDATE product SET notes = ? WHERE entry_id = ?";
	
	private static final String SELECT_BY_ID =
			"SELECT j.entry_date, j.notes, j.patient_id, j.empyee_id" + "FROM journal j ";
	
	private static final String SELECT_PATIENT_ID_BY_ID =
			"SELECT j.patient_id" + "FROM journal j ";
	
	private static final String SELECT_EMPLOYEE_ID_BY_ID =
			"SELECT j.empyee_id" + "FROM journal j ";
	
	@Override
	public JournalEntry findByEntryID(int JournalEntryID) throws DataAccessException {
		JournalEntry je = null;
		try (Connection con = DBConnection.getInstance().getConnection(); PreparedStatement ps = con.prepareStatement(SELECT_BY_ID)) {
			ps.setInt(1, JournalEntryID);
		    try (ResultSet rs = ps.executeQuery()) {
		    	if (rs.next()) { je = buildObject(rs); }
		    	}
		    } catch (SQLException e) {
		    	throw new DataAccessException("Error when looking up journal entry id: " + JournalEntryID, e);
		    }
		return je;
	}

	@Override
	public boolean updateJournalEntry(JournalEntry je) throws DataAccessException {
		int rowsUpdated = 0;
		
		try (Connection con = DBConnection.getInstance().getConnection();
				PreparedStatement ps = con.prepareStatement(UPDATE_NOTES)) {
			ps.setInt(1, je.getId());
			
			rowsUpdated = ps.executeUpdate();
		} catch (SQLException e) {
			throw new DataAccessException("Could not update journal entry.", e);
		}
		
		return rowsUpdated > 0;
	}

	@Override
	public int getPatientIDByJournalID(int JournalEntryID) throws DataAccessException {
		try (Connection con = DBConnection.getInstance().getConnection(); PreparedStatement ps = con.prepareStatement(SELECT_PATIENT_ID_BY_ID)) {
			ps.setInt(1, JournalEntryID);
		    try (ResultSet rs = ps.executeQuery()) {
		    	if (rs.next()) { return rs.getInt("patient_id"); }
		    	}
		    } catch (SQLException e) {
		    	throw new DataAccessException("Error when looking up journal entry id: " + JournalEntryID, e);
		    }
		return -1;
	}

	@Override
	public int getEmployeeIDByJournalID(int JournalEntryID) throws DataAccessException {
		try (Connection con = DBConnection.getInstance().getConnection(); PreparedStatement ps = con.prepareStatement(SELECT_EMPLOYEE_ID_BY_ID)) {
			ps.setInt(1, JournalEntryID);
		    try (ResultSet rs = ps.executeQuery()) {
		    	if (rs.next()) { return rs.getInt("employee_id"); }
		    	}
		    } catch (SQLException e) {
		    	throw new DataAccessException("Error when looking up journal entry id: " + JournalEntryID, e);
		    }
		return -1;
	}
	
	//TODO: Implement (needs to wait til patient db is done)
	private JournalEntry buildObject(ResultSet rs) throws SQLException {
		JournalEntry je = null;
		return je;
	}
	/*
	private JournalEntry buildObject(ResultSet rs) throws SQLException {
		JournalEntry je = null;
		return new JournalEntry(
				rs.getInt("entry_id"),
				rs.getDate("date").toLocalDate(),
				rs.getInt("patient_id")
				);
		//patient_id
		//employee_id
		//notes
		  String phoneno = rs.getString("phoneno");
		  String name = rs.getString("name");
		  String address = rs.getString("address");
		  int zipCodeVal = rs.getInt("zipcode");
		  String city = rs.getString("city");
		  if (city == null) {
		    city = "";
		  }
		  String typeStr = rs.getString("type");
		  return je;
		} */
}
