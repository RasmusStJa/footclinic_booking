package controller;

import model.Treatment;
import db.TreatmentDAO;
import db.TreatmentDB;

import java.util.List;

import db.DataAccessException;

public class TreatmentController {

	private TreatmentDAO treatmentDAO;
	
	public TreatmentController() throws DataAccessException {
		this.treatmentDAO = new TreatmentDB();
	}
	
	/**
	 * Søger en behandling/treatment ud fra navn i DB
	 * Anvendes af ReservationController i trin 3
	 */
	public Treatment findTreatmentByName(String name) throws DataAccessException {
		return treatmentDAO.findTreatmentByName(name);
	}
	
	public List<Treatment> getAllTreatments() throws DataAccessException {
		return treatmentDAO.getAllTreatments();
	}
}
