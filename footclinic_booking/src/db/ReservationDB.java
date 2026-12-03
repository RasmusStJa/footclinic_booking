package db;

import model.Reservation;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Time;
import java.time.LocalDate;
import java.time.LocalTime;

public class ReservationDB implements ReservationDAO {

	@Override
	public boolean isTimeAvailable(int employeeId, LocalDate date, LocalTime startTime, int durationMin) throws DataAccessException {
		String sql = "SELECT COUNT(*) FROM Reservation r " +
					"JOIN Treatment t ON r.treatment_id = t.treatment_id " +
					"WHERE employee_id = ? " + 
					"AND date = ? " +
					"AND status != 'Annulleret' " +
					"AND CAST(? AS TIME) < CAST(DATEADD(minute, t.duration_min, r.start_time) AS TIME) " +
					"AND CAST(? AS TIME) > r.start_time";
		
		LocalTime endTime = startTime.plusMinutes(durationMin);
		
		try (Connection con = DBConnection.getInstance().getConnection();
				PreparedStatement stmt = con.prepareStatement(sql)) {
			
			stmt.setInt(1, employeeId);
			stmt.setDate(2, Date.valueOf(date));
			stmt.setTime(3, Time.valueOf(startTime));
			stmt.setTime(4, Time.valueOf(endTime));
			
			try (ResultSet rs = stmt.executeQuery()) {
				if (rs.next()) {
					return rs.getInt(1) == 0; // Ledig hvis antal overlappende bookinger er 0
				}
			}
			return true;
		} catch (SQLException e) {
			throw new DataAccessException("Fejl ved kontrol af kalendertilgængelighed i databasen", e);
		}
	}
	
	@Override
	public boolean addReservation(Reservation reservation) throws DataAccessException {
		String sql = "INSERT INTO Reservation (date, start_time, status, patient_id, employee_id, treatment_id) " +
					"VALUES (?, ?, ?, ?, ?, ?)";
		
		try (Connection con = DBConnection.getInstance().getConnection();
				PreparedStatement stmt = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
			
			stmt.setDate(1, Date.valueOf(reservation.getDate()));
			stmt.setTime(2, Time.valueOf(reservation.getStartTime()));
			stmt.setString(3, reservation.getStatus());
			stmt.setInt(4, reservation.getPatient().getId());
			stmt.setInt(5, reservation.getEmployee().getId());
			stmt.setInt(6, reservation.getTreatment().getTreatmentId());
			
			// Anvender hjælpemetoden i DBConnection til gemme og hente det nye IDENTITY ID
			int newId = DBConnection.getInstance().executeInsertWithIdentity(stmt);
			
			if (newId > 0) {
				reservation.setReservationId(newId);
				return true;
			}
			return false;
		} catch (SQLException e) {
			throw new DataAccessException("Fejl ved oprettelse af reservation i SQL Server databasen", e);
		}
	}
}
