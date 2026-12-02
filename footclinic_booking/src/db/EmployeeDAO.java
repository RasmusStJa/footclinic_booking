package db;

import model.Employee;

public interface EmployeeDAO {
	Employee findEmployeeById(int id) throws DataAccessException;
}
