package db;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;

import model.JournalEntry;
import model.Reservation;

public class JournalDB implements JournalDAO {

	private static final String UPDATE_NOTES =
			"UPDATE JournalEntry SET notes = ? WHERE entry_id = ?";

	private static final String SELECT_BY_RESERVATION =
			"SELECT TOP 1 entry_id, notes FROM JournalEntry " +
			"WHERE patient_id = ? AND employee_id = ? AND entry_date = ? " +
			"ORDER BY entry_id DESC";

	private static final String INSERT_JOURNAL =
			"INSERT INTO JournalEntry (entry_date, notes, patient_id, employee_id) VALUES (?, ?, ?, ?)";

	@Override
	public JournalEntry findByEntry(Reservation r) throws DataAccessException {
		try (Connection con = DBConnection.getInstance().getConnection();
				PreparedStatement ps = con.prepareStatement(SELECT_BY_RESERVATION)) {
			ps.setInt(1, r.getPatient().getId());
			ps.setInt(2, r.getEmployee().getId());
			ps.setDate(3, Date.valueOf(r.getDate()));
			try (ResultSet rs = ps.executeQuery()) {
				if (rs.next()) {
					JournalEntry j = new JournalEntry(rs.getInt("entry_id"), r);
					j.setNotes(rs.getString("notes"));
					return j;
				}
			}
		} catch (SQLException e) {
			throw new DataAccessException("Fejl ved søgning efter journalnotat til reservation " + r.getReservationId(), e);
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
			throw new DataAccessException("Kunne ikke opdatere journalnotat", e);
		}
	}

	@Override
	public void addJournalEntry(JournalEntry j) throws DataAccessException {
		LocalDate date = j.getDate() != null ? j.getDate() : LocalDate.now();
		try (Connection con = DBConnection.getInstance().getConnection();
				PreparedStatement ps = con.prepareStatement(INSERT_JOURNAL, Statement.RETURN_GENERATED_KEYS)) {
			ps.setDate(1, Date.valueOf(date));
			ps.setString(2, j.getNotes());
			ps.setInt(3, j.getPatient().getId());
			ps.setInt(4, j.getEmployee().getId());

			int newId = DBConnection.getInstance().executeInsertWithIdentity(ps);
			if (newId > 0) {
				j.setEntryNum(newId);
			}
		} catch (SQLException e) {
			throw new DataAccessException("Kunne ikke oprette journalnotat: " + e.getMessage(), e);
		}
	}
}