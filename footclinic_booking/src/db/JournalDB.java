package db;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

import model.JournalEntry;
import model.Reservation;

public class JournalDB implements JournalDAO{
	
	private static final String UPDATE_NOTES =
			"UPDATE product SET notes = ? WHERE entry_id = ?";
	
	private static final String SELECT_BY_ID =
			"SELECT j.entry_date, j.notes, j.patient_id, j.empyee_id" + "FROM journal j ";
	
	private static final String INSERT_JOURNAL =
			"INSERT INTO JournalEntry (entry_id, entry_date, notes, patient_id, employee_id) VALUES (?, ?, ?)";
	
	@Override
	public JournalEntry findByEntry(Reservation r) throws DataAccessException {
		JournalEntry je = null;
		final int reservation_id = r.getReservationId();
		try (Connection con = DBConnection.getInstance().getConnection(); PreparedStatement ps = con.prepareStatement(SELECT_BY_ID)) {
			ps.setInt(1, reservation_id);
		    try (ResultSet rs = ps.executeQuery()) {
		    	if (rs.next()) { /*je = buildObject(rs);*/ }
		    }
	    } catch (SQLException e) {
	    	throw new DataAccessException("Error when looking up journal entry by reservation id: " + reservation_id, e);
	    }
		return je;
	}

	@Override
	public boolean updateJournalEntry(JournalEntry j) throws DataAccessException {
		int rowsUpdated = 0;
		
		try (Connection con = DBConnection.getInstance().getConnection();
				PreparedStatement ps = con.prepareStatement(UPDATE_NOTES)) {
			ps.setInt(1, j.getId());
			
			rowsUpdated = ps.executeUpdate();
		} catch (SQLException e) {
			throw new DataAccessException("Could not update journal entry.", e);
		}
		
		return rowsUpdated > 0;
	}
	
	@Override
	public void addJournalEntry(JournalEntry j) throws DataAccessException {			
		try (Connection con = DBConnection.getInstance().getConnection();
			PreparedStatement ps = con.prepareStatement(INSERT_JOURNAL, Statement.RETURN_GENERATED_KEYS)) {
				
			ps.setInt(1, j.getId());
			ps.setDate(2, Date.valueOf(j.getDate()));
			ps.setString(3, j.getNotes());
			ps.setInt(4, j.getEmployee().getId());
			ps.setInt(5,  j.getPatient().getId());
			ps.executeUpdate();
			
		} catch (SQLException e) {
			throw new DataAccessException("Could not add journal entry: " + e.getMessage(), e);
		}
	}
	/*
	private JournalEntry buildObject(ResultSet rs) throws SQLException {
		JournalEntry je = null;
		return new JournalEntry(
				rs.getInt("entry_id"),
				,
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
