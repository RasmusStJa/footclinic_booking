package controller;

import model.Employee;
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
	
	public List<Employee> getAllEmployees() throws DataAccessException {
		return employeeDAO.getAllEmployees();
	}
}
