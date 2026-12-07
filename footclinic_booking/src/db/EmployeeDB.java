package db;

import model.Employee;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class EmployeeDB implements EmployeeDAO {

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
