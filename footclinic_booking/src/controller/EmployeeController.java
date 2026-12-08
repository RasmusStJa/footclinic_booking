package controller;

import model.Employee;
import model.Treatment;
import db.EmployeeDAO;
import db.EmployeeDB;

import java.util.List;

import db.DataAccessException;

public class EmployeeController {

	private EmployeeDAO employeeDAO;
	
	public EmployeeController() throws DataAccessException {
		this.employeeDAO = new EmployeeDB();
	}
	
	/**
	 * Henter en medarbejder/employee ud fra ID i DB
	 * Anvendes af ReservationController i trin 2
	 */
	
	public Employee findEmployeeById(int id) throws DataAccessException {
		return employeeDAO.findEmployeeById(id);
	}
	
	public Employee createEmployee(String name, String phonenr, String email, String type) throws DataAccessException {
		Employee e = new Employee(name, phonenr, email, type);
		employeeDAO.addEmployee(e);
		return e;
	}
	
	public void updateEmployee(Employee e) throws DataAccessException {
		employeeDAO.updateEmployee(e);
	
	}
	
	public void deleteEmployee(int id) throws DataAccessException {
		employeeDAO.deleteEmployee(id);
		
	}
	
	public void assignATreatment(Employee e, Treatment t) throws DataAccessException {
		if (e !=null && t !=null) {
			employeeDAO.addTreatmentToEmployee(e, t);
			
	}
	}
	public List<Employee> getAllEmployees() throws DataAccessException {
		return employeeDAO.getAllEmployees();
	}
}
