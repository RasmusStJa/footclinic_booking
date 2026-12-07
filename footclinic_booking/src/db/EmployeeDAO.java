package db;

import java.util.List;

import model.Employee;

public interface EmployeeDAO {
	Employee findEmployeeById(int id) throws DataAccessException;
	List<Employee> getAllEmployees() throws DataAccessException;
}
