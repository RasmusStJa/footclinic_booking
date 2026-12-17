package db;

import model.Employee;
import model.Patient;
import model.Reservation;
import model.Treatment;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Time;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

public class ReservationDB implements ReservationDAO {

	@Override
	public boolean isTimeAvailable(int employeeId, LocalDate date, LocalTime startTime, int durationMin) throws DataAccessException {
		return isTimeAvailable(employeeId, date, startTime, durationMin, -1);
	}
	
	@Override
	public boolean isTimeAvailable(int employeeId, LocalDate date, LocalTime startTime, int durationMin, int ignoreId) throws DataAccessException {
		String sql = "SELECT COUNT(*) FROM Reservation r " +
					"JOIN Treatment t ON r.treatment_id = t.treatment_id " +
					"WHERE r.employee_id = ? " + 
					"AND r.date = ? " +
					"AND r.status NOT IN ('CANCELLED', 'DELETED') " +
					"AND r.reservation_id != ? " +
					"AND CAST(? AS TIME) < CAST(DATEADD(minute, t.duration_min, r.start_time) AS TIME) " +
					"AND CAST(? AS TIME) > r.start_time";
		
		LocalTime endTime = startTime.plusMinutes(durationMin);
		
		try (Connection con = DBConnection.getInstance().getConnection();
				PreparedStatement stmt = con.prepareStatement(sql)) {
			
			stmt.setInt(1, employeeId);
			stmt.setDate(2, Date.valueOf(date));
			stmt.setInt(3, ignoreId);
			stmt.setTime(4, Time.valueOf(startTime));
			stmt.setTime(5, Time.valueOf(endTime));
			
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
		String sql = "INSERT INTO Reservation (date, start_time, status, patient_id, employee_id, treatment_id) "
				+ "VALUES (?, ?, ?, ?, ?, ?)";
		
		Connection con = null;
		try {
			con = DBConnection.getInstance().getConnection();
			con.setAutoCommit(false);
			
			try (PreparedStatement stmt = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
				stmt.setDate(1, Date.valueOf(reservation.getDate()));
				stmt.setTime(2, Time.valueOf(reservation.getStartTime()));

				String status = (reservation.getStatusString() != null) ? reservation.getStatusString() : "CONFIRMED";
				stmt.setString(3, status);
				stmt.setInt(4, reservation.getPatient().getId());
				stmt.setInt(5, reservation.getEmployee().getId());
				stmt.setInt(6, reservation.getTreatment().getTreatmentId());

				int newId = DBConnection.getInstance().executeInsertWithIdentity(stmt);

				if (newId > 0) {
					reservation.setReservationId(newId);
					con.commit();
					return true;
				} else {
					con.rollback();
					return false;
				}
			}
		} catch (SQLException e) {
			if (con != null) {
				try {
					con.rollback();
				} catch (SQLException ex) {}
			} throw new DataAccessException("Fejl ved oprettelse af reservation i SQL Server databasen", e);
		} finally {
			if (con != null) {
				try {
					con.setAutoCommit(true);
					con.close();
				} catch (SQLException e) {}
			}	
		}
	}

	@Override
	public List<Reservation> getReservationsForDate(LocalDate date) throws DataAccessException {
		List<Reservation>list = new ArrayList<>();
		String sql = "SELECT r.reservation_id, r.start_time, r.employee_id, r.patient_id, r.status, t.name, t.duration_min " +
					"FROM Reservation r WITH (NOLOCK) " +
					"JOIN Treatment t ON r.treatment_id = t.treatment_id " +
					"WHERE r.date = ? AND r.status NOT IN ('CANCELLED', 'DELETED')";

		try (Connection con = DBConnection.getInstance().getConnection();
				PreparedStatement stmt = con.prepareStatement(sql)) {
			
			stmt.setDate(1, Date.valueOf(date));

			try (ResultSet rs = stmt.executeQuery()) {
				while (rs.next()) {
					Reservation r = new Reservation();
					r.setReservationId(rs.getInt("reservation_id"));

					if (rs.getTime("start_time") != null) {
						r.setStartTime(rs.getTime("start_time").toLocalTime());
					}
					
					Patient p = new Patient();
					p.setId(rs.getInt("patient_id"));
					r.setPatient(p);
					
					r.setStatus(rs.getString("status"));
					Employee e = new Employee(); e.setId(rs.getInt("employee_id"));
					r.setEmployee(e);
					
					Treatment t = new Treatment();
					t.setName(rs.getString("name"));
					t.setDurationMin(rs.getInt("duration_min"));
					r.setTreatment(t);

					list.add(r);
				}
			}
		} catch (SQLException e) {
			throw new DataAccessException("Fejl ved hentning af dagsreservationer for dato: " + date, e);
		}
		return list;
	}

	@Override
	public List<Reservation> getUpcomingReservationsByPatient(int patientId) throws DataAccessException {
		List<Reservation> list = new ArrayList<>();
		String sql = "SELECT r.reservation_id, r.date, r.start_time, r.status, " +
					" e.employee_id, (pers_e.first_name + ' ' + pers_e.last_name) AS employee_name, " +
					" t.treatment_id, t.name AS treatment_name, t.duration_min, t.price, " +
					" p.patient_id, (pers_p.first_name + ' ' + pers_p.last_name) AS patient_name, pers_p.phone AS phonenr " +
					"FROM Reservation r WITH (NOLOCK) " +
					"JOIN Employee e ON r.employee_id = e.employee_id " +
					"JOIN Person pers_e ON e.employee_id = pers_e.person_id " +
					"JOIN Treatment t ON r.treatment_id = t.treatment_id " +
					"JOIN Patient p ON r.patient_id = p.patient_id " +
					"JOIN Person pers_p ON p.patient_id = pers_p.person_id " +
					"WHERE r.patient_id = ? " +
					" AND r.date >= ? " +
					" AND r.status NOT IN ('CANCELLED', 'DELETED') " +
					"ORDER BY r.date ASC, r.start_time ASC";

		try (Connection con = DBConnection.getInstance().getConnection();
				PreparedStatement stmt = con.prepareStatement(sql)) {
			
			stmt.setInt(1, patientId);
			stmt.setDate(2, Date.valueOf(LocalDate.now()));

			try (ResultSet rs = stmt.executeQuery()) {
				while (rs.next()) {
					Reservation r = new Reservation();
					r.setReservationId(rs.getInt("reservation_id"));

					if (rs.getDate("date") != null) {
						r.setDate(rs.getDate("date").toLocalDate());
					}
					if (rs.getTime("start_time") != null) {
						r.setStartTime(rs.getTime("start_time").toLocalTime());
					}
					r.setStatus(rs.getString("status"));

					Patient p = new Patient();
					p.setId(rs.getInt("patient_id"));
					p.setName(rs.getString("patient_name"));
					p.setPhonenr(rs.getString("phonenr"));
					r.setPatient(p);

					Employee e = new Employee();
					e.setId(rs.getInt("employee_id"));
					e.setName(rs.getString("employee_name"));
					r.setEmployee(e);

					Treatment t = new Treatment();
					t.setTreatmentId(rs.getInt("treatment_id"));
					t.setName(rs.getString("treatment_name"));
					t.setDurationMin(rs.getInt("duration_min"));
					t.setPrice(rs.getDouble("price"));
					r.setTreatment(t);

					list.add(r);
				}
			}
		} catch (SQLException e) {
			throw new DataAccessException("Fejl ved hentning af kommende reservationer for patient ID: " + patientId, e);
		}
		return list;
	}

	@Override
	public boolean updateReservation(Reservation reservation) throws DataAccessException {
		if (reservation == null || reservation.getReservationId() <= 0) {
			throw new DataAccessException("Kunne ikke opdatere: Ugyldigt reservationsobjekt eller ugyldigt ID.", null);
		}
		
		String sql = "UPDATE Reservation " +
					"SET date = ?, start_time = ?, status = ?, patient_id = ?, employee_id = ?, treatment_id = ? " +
					"WHERE reservation_id = ?";
		
		Connection con = null;
		try {
			con = DBConnection.getInstance().getConnection();
			con.setAutoCommit(false);
			
			try (PreparedStatement stmt = con.prepareStatement(sql)) {
				stmt.setDate(1, Date.valueOf(reservation.getDate()));
				stmt.setTime(2, Time.valueOf(reservation.getStartTime()));

				String status = (reservation.getStatusString() != null) ? reservation.getStatusString() : "CONFIRMED";
				stmt.setString(3, status);
				stmt.setInt(4, reservation.getPatient().getId());
				stmt.setInt(5, reservation.getEmployee().getId());
				stmt.setInt(6, reservation.getTreatment().getTreatmentId());
				stmt.setInt(7, reservation.getReservationId());
				
				int rowsUpdated = stmt.executeUpdate();
				if (rowsUpdated > 0) {
					con.commit();
					return true;
				} else {
					con.rollback();
					return false;
				}
			}
		} catch (SQLException e) {
			if (con != null) {
				try { con.rollback(); } catch (SQLException ex) {}
				
			}
			throw new DataAccessException("Fejl ved opdatering af reservation (ID: " + reservation.getReservationId() + ") i databasen", e);
		} finally {
			if (con != null) {
				try {
					con.setAutoCommit(true);
					con.close();
				} catch (SQLException e) {}
			}
		}
	}
	@Override
	public Reservation findOldReservationJournals(String phonenr) throws DataAccessException {
		//Statement has additional stuff in preparation for future update to use reservation in journal
		//Currently in use for to get a journal based on the reservation
		String sql = "SELECT TOP 1 r.reservation_id, r.date, r.start_time, r.status, " +
						" e.employee_id, (pers_e.first_name + ' ' + pers_e.last_name) AS employee_name, " +
						" j.notes " +
						"FROM Reservation r WITH (NOLOCK) " +
						"JOIN Patient pat ON r.patient_id = pat.patient_id " +
						"JOIN Person pers_pat ON pat.patient_id = pers_pat.person_id " +
						"JOIN Employee e ON r.employee_id = e.employee_id " +
						"JOIN Person pers_e ON e.employee_id = pers_e.person_id " +
						"LEFT JOIN JournalEntry j ON r.reservation_id = j.reservation_id " +
						"WHERE pers_pat.phone = ? " +
						" AND r.date <= CAST(GETDATE() AS DATE) " +
						" AND r.status IN ('COMPLETED', 'Gennemført') " +
						"ORDER BY r.date DESC, r.start_time DESC";
		
		Reservation reservation = null;
		
		try (Connection con = DBConnection.getInstance().getConnection();
				PreparedStatement ps = con.prepareStatement(sql)){
			ps.setString(1, phonenr);
			
			try (ResultSet rs = ps.executeQuery()) {
				if (rs.next()) {
					reservation = new Reservation();
					reservation.setReservationId(rs.getInt("reservation_id"));
					
					if (rs.getDate("date") != null) {
						reservation.setDate(rs.getDate("date").toLocalDate());
					}
					if (rs.getTime("start_time") != null) {
						reservation.setStartTime(rs.getTime("start_time").toLocalTime());
					}
					
					reservation.setStatus(rs.getString("status"));
					Employee e = new Employee();
					e.setId(rs.getInt("employee_id"));
					e.setName(rs.getString("employee_name"));
					reservation.setEmployee(e);
				}
			}
		} catch (SQLException e) {
			throw new DataAccessException("Fejl ved søgning efter seneste afsluttede reservation for tlf: " + phonenr, e);
		}
		return reservation;
	}
}
