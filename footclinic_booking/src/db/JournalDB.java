package db;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import db.DataAccessException;
import model.Employee;
import model.JournalEntry;
import model.Reservation;

public class JournalDB implements JournalDAO {

	private static final String UPDATE_NOTES =
			"UPDATE JournalEntry SET notes = ? WHERE entry_id = ?";

	// Seneste journalnotat til reservationen
	private static final String SELECT_BY_RESERVATION =
			"SELECT TOP 1 entry_id, notes FROM JournalEntry " +
			"WHERE reservation_id = ? ORDER BY entry_id DESC";

	// entry_id er IDENTITY og entry_date får DEFAULT GETDATE(), så de angives ikke
	private static final String INSERT_JOURNAL =
			"INSERT INTO JournalEntry (notes, reservation_id) VALUES (?, ?)";

	@Override
	public JournalEntry findByEntry(Reservation r) throws DataAccessException {
		try (Connection con = DBConnection.getInstance().getConnection();
				PreparedStatement ps = con.prepareStatement(SELECT_BY_RESERVATION)) {
			ps.setInt(1, r.getReservationId());
			try (ResultSet rs = ps.executeQuery()) {
				if (rs.next()) {
					JournalEntry j = new JournalEntry(rs.getInt("entry_id"), r);
					j.setNotes(rs.getString("notes"));
					return j;
				}
			}
		} catch (SQLException e) {
			throw new DataAccessException("Fejl ved søgning efter journalnotat til reservation " + r.getReservationId() + ": " + e.getMessage(), e);
		}
		return null;
	}

	@Override
	public boolean updateJournalEntry(JournalEntry j) throws DataAccessException {
		try (Connection con = DBConnection.getInstance().getConnection();
				PreparedStatement ps = con.prepareStatement(UPDATE_NOTES)) {
			ps.setString(1, j.getNotes());
			ps.setInt(2, j.getId());
			return ps.executeUpdate() > 0;
		} catch (SQLException e) {
			throw new DataAccessException("Kunne ikke opdatere journalnotat: " + e.getMessage(), e);
		}
	}
	
	@Override
	public void addJournalEntry(JournalEntry j) throws DataAccessException {
		try (Connection con = DBConnection.getInstance().getConnection();
				PreparedStatement ps = con.prepareStatement(INSERT_JOURNAL, Statement.RETURN_GENERATED_KEYS)) {
			ps.setString(1, j.getNotes());
			ps.setInt(2, j.getReservation().getReservationId());

			int newId = DBConnection.getInstance().executeInsertWithIdentity(ps);
			if (newId > 0) {
				j.setEntryNum(newId);
			}
		} catch (SQLException e) {
			throw new DataAccessException("Kunne ikke oprette journalnotat: " + e.getMessage(), e);
		}
	}
}