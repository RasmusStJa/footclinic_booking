package db;

import model.Employee;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public class EmployeeDB implements EmployeeDAO {
	
		
	
	public void addEmployee(Employee e) throws DataAccessException {
		String sql = "INSERT INTO Employee (name, phonenr, email, type) VALUES (?, ?, ?, ?)";
		try (Connection c = con(); PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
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

	private Connection con() {
		// TODO Auto-generated method stub
		return null;
}
}

