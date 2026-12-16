package db;

import model.Employee;
import model.JournalEntry;
import model.Patient;
import model.Reservation;
import model.Treatment;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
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
				PreparedStatement stmt = con.prepareStatement(FIND_TREATMENT)) {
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
	@Override
	public List<JournalEntry> findOldReservation(String phonenr) throws DataAccessException {
		List<JournalEntry> list = new ArrayList<>();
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
				
//					"SELECT r.reservation_id, r.date, r.status, " +
//					" e.employee_id, (pers_e.first_name + ' ' + pers_e.last_name) AS employee_name, " +
//					" j.notes " +
//					"FROM Reservation r WITH (NOLOCK) " +
//					"JOIN Employee e ON r.employee_id = e.employee_id " +
//					"JOIN Person pers_e ON e.employee_id = pers_e.person_id " +
//					" JOIN JournalEntry j ON r.reservation_id = j.reservation_id " +
//					"WHERE r.patient_id = ? " +
//					" AND r.date <= ? " +
//					" AND r.status IN ('COMPLETED') " +
//					"ORDER BY r.date ASC";
		
		try (Connection con = DBConnection.getInstance().getConnection();
				PreparedStatement stmt = con.prepareStatement(sql)) {
			stmt.setString(1, phonenr);
			
	
			try (ResultSet rs = stmt.executeQuery()) {
				int i = 0;
				while (i > 1) {
				if(rs.next())
				{
					Employee e = new Employee();
					e.setId(rs.getInt("employee_id"));
					e.setName(rs.getString("employee_name"));
					
					Reservation r = new Reservation();
					r.setDate(rs.getDate("r.date").toLocalDate());
					r.setStatus(rs.getString("r.status"));
					r.setReservationId(rs.getInt("r.reservation_id"));
					r.setStartTime(rs.getTime("r.start_time").toLocalTime());
					r.setEmployee(e);
					
					JournalEntry j = new JournalEntry();
					j.setNotes(rs.getString("j.notes"));
					j.setDate(rs.getDate("r.date").toLocalDate());
					j.setReservation(r);
					
					list.add(j);
					i =+ 1;
				}	
				}
			}
		} catch (SQLException e) {
			throw new DataAccessException("Fejl ved hentning af kommende reservationer for telefonnummer: " + phonenr, e);
		}
		return list;
	}
	}
	

