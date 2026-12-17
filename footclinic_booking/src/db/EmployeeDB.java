package db;

import model.Employee;
import model.Treatment;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class EmployeeDB implements EmployeeDAO {
	
		
	
	public void addEmployee(Employee e) throws DataAccessException {
		String sql = "INSERT INTO Employee (name, phonenr, email, type) VALUES (?, ?, ?, ?)";
		try (Connection c = DBConnection.getInstance().getConnection(); PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
			ps.setString(1, e.getName());
			ps.setString(2, e.getPhonenr());
			ps.setString(3, e.getEmail());
			ps.setString(4, e.getType());
			ps.executeUpdate();

			ResultSet keys = ps.getGeneratedKeys();
			if (keys.next()) {
				e.setId(keys.getInt(1));
			}
		} catch (SQLException ex) {
			throw new DataAccessException("Kunne ikke oprette medarbejder", ex);
		}
	}
	

	@Override
	public Employee findEmployeeById(int id) throws DataAccessException {
		String sql = "SELECT p.person_id AS id, CONCAT(p.first_name, ' ', p.last_name) AS name, p.phone AS phonenr, p.email, e.type " +
				"FROM Person p " +
				"JOIN Employee e ON p.person_id = e.employee_id " +
				"WHERE p.person_id = ?";
		
		Employee employee = null;
		
		try (Connection con = DBConnection.getInstance().getConnection();
				PreparedStatement stmt = con.prepareStatement(sql)) {
			
			stmt.setInt(1, id);
			
			try (ResultSet rs = stmt.executeQuery()) {
				if (rs.next()) {
					//Instasiere Employee
					employee = new Employee(
							rs.getInt("id"),
							rs.getString("name"),
							rs.getString("phonenr"),
							rs.getString("email"),
							rs.getString("type")
							);
				}
			}
		} catch (SQLException e) {
			throw new DataAccessException("Fejl ved søgning af medarbejder med ID: " + id, e);
		}
		return employee;
	}

	public void updateEmployee(Employee e) throws DataAccessException {
		String sql = "UPDATE Employee SET name = ?, phonenr = ?, email = ?, type = ? WHERE id = ?";
		try (Connection c = DBConnection.getInstance().getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
			ps.setString(1, e.getName());
			ps.setString(2, e.getPhonenr());
			ps.setString(3, e.getEmail());
			ps.setString(4, e.getType());
			ps.setInt(5, e.getId());
			ps.executeUpdate();
			
		} catch (SQLException ex) {
			throw new DataAccessException("Kunne ikke opdatere medarbejder med id " + e.getId(), ex);
		}
	}
	
	public void deleteEmployee(int id) throws DataAccessException {
		String sql = "DELETE FROM Employee WHERE id = ?";
		try (Connection c = DBConnection.getInstance().getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
			ps.setInt(1, id);
			ps.executeUpdate();
			
		} catch (SQLException ex) {
			throw new DataAccessException("Kunne ikke slette medarbejder med id " + id, ex);
		}
	}
	
	public void addTreatmentToEmployee(Employee e, Treatment t) throws DataAccessException {
		String sql = "INSERT INTO EmployeeTreatment (employee_id, treatment_id) VALUES (?, ?)";
		try (Connection c = DBConnection.getInstance().getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
			ps.setInt(1, e.getId());
			ps.setInt(2, t.getTreatmentId());
			ps.executeUpdate();
			e.addTreatment(t);
			
		} catch (SQLException ex) {
			throw new DataAccessException("Kunne ikke tilknytte behandling til medarbejder", ex);
		}
		
	}
	
	@Override
	public List<Employee> getAllEmployees() throws DataAccessException {
		List<Employee> list = new ArrayList<>();
		String sql = "SELECT p.person_id AS id, CONCAT(p.first_name, ' ', p.last_name) AS name, p.phone AS phonenr, p.email, e.type " 
					+ "FROM Person p JOIN Employee e ON p.person_id = e.employee_id";
		try (Connection con = DBConnection.getInstance().getConnection();
				PreparedStatement stmt = con.prepareStatement(sql);
				ResultSet rs = stmt.executeQuery()) {
			while (rs.next()) {
				list.add(new Employee(rs.getInt("id"), rs.getString("name"), rs.getString("phonenr"), rs.getString("email"), rs.getString("type")));
			}
		} catch (SQLException e) {
			throw new DataAccessException("Failure fetching list of all employees", e);
		}
		return list;
	}
}

