package db;

import model.Employee;
import model.Treatment;

public interface EmployeeDAO {
	Employee findEmployeeById(int id) throws DataAccessException;
	void addEmployee(Employee e) throws DataAccessException;
	void updateEmployee(Employee e);
	void deleteEmployee(int id);
	void addTreatmentToEmployee(Employee e, Treatment t);
}
