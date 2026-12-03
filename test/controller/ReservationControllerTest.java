package controller;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;

import model.Patient;
import model.Employee;
import model.Treatment;
import db.DataAccessException;

import java.time.LocalDate;
import java.time.LocalTime;

/**
 * JUnit Integrationstest for Use Case 1 (Create Reservation)
 * Verificere 5-trins booking flowet fra ReservationController
 * ned gennem DAO-laget til SQL Server databasen
 */

public class ReservationControllerTest {

	private ReservationController resCtrl;
	
	@BeforeEach
	public void setUp() throws DataAccessException {
		resCtrl = new ReservationController();
	}
	
	@Test
	@DisplayName("UC1 Happy Path: Succesfuld booking")
	public void testCreateReservationSuccess() throws DataAccessException {
		//TRIN 1: søg og find patient
		String testPhone = "20112233";
		Patient patient = resCtrl.findPatient(testPhone);
		
		assertNotNull(patient, "Patienten burde findes i databasen");
		assertNotNull(resCtrl.getCurrentReservation(), "Kladde-reservationen burde være oprettet i memeory");
		assertEquals(patient, resCtrl.getCurrentReservation().getPatient());
		
		//TRIN 2: Vælg behandler
		int testEmployeeId = 4;
		Employee employee = resCtrl.selectEmployee(testEmployeeId);
		
		assertNotNull(employee, "Behandleren burde findes i databasen");
		assertEquals("Behandler", employee.getType(), "Medarbejderen burde være af typen 'Behandler'");
		assertEquals(employee, resCtrl.getCurrentReservation().getEmployee());
		
		// TRIN 3: Vælg behandling
		String testTreatmentName = "Almindelig Fodbehandling";
		Treatment treatment = resCtrl.selectTreatment(testTreatmentName);
		
		assertNotNull(treatment, "Behandlingen burde findes i databasen");
		assertEquals(treatment, resCtrl.getCurrentReservation().getTreatment());
		
		// TRIN 4: vælg dato og tid samt tjek kalender-tilgængelighed
		LocalDate testDate = LocalDate.now().plusDays(2); // I overmorgen
		LocalTime testTime = LocalTime.of(10, 0); // Kl. 10:00
		boolean isAvailable = resCtrl.selectDateAndTime(testDate, testTime);
		
		assertTrue(isAvailable, "tidspunktet bure være ledigt i databasen");
		assertEquals(testDate, resCtrl.getCurrentReservation().getDate());
		assertEquals(testTime, resCtrl.getCurrentReservation().getStartTime());
		
		// TRIN 5: Bekræft og persister reservationen i SQL Server
		boolean confirmed = resCtrl.confirmReservation();
		
		assertTrue(confirmed, "Reservationen burede være gemt i SQL Server databasen");
		
		//verificer at kladde-reservationen er nulstillet efter gemning
		assertNull(resCtrl.getCurrentReservation(), "Kladden i memory skal nulstilles efter fuldført booking");
	}
	
}
