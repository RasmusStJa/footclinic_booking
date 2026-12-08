package db;

import java.util.List;

import model.Employee;
import model.Treatment;

public interface EmployeeDAO {
	Employee findEmployeeById(int id) throws DataAccessException;
	void addEmployee(Employee e) throws DataAccessException;
	void updateEmployee(Employee e) throws DataAccessException;
	void deleteEmployee(int id) throws DataAccessException;
	void addTreatmentToEmployee(Employee e, Treatment t) throws DataAccessException;
	List<Employee> getAllEmployees() throws DataAccessException;
}
