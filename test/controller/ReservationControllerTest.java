package controller;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;

import model.Patient;
import model.Reservation;
import model.Employee;
import model.Treatment;

import db.TestUtilitiesDB;
import db.DataAccessException;

import java.io.IOException;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * JUnit Integrationstest for Use Case 1 (Create Reservation)
 * Verificere 5-trins booking flowet fra ReservationController
 * ned gennem DAO-laget til SQL Server databasen
 */

public class ReservationControllerTest {

	private ReservationController resCtrl;
	
	@BeforeEach
	public void setUp() throws DataAccessException, SQLException, IOException {
		resCtrl = new ReservationController();
		TestUtilitiesDB.cleanDB();
		TestUtilitiesDB.createTablesDB();
		TestUtilitiesDB.insertDataDB();
	}
	
	@Test
	@DisplayName("UC1 Happy Path: Succesfuld booking")
	public void testCreateReservationSuccess() throws DataAccessException {
		//TRIN 1: søg og find patient
		String testPhone = "20112233";
		Patient patient = resCtrl.findPatient(testPhone);
		
		assertNotNull(patient, "Patient should exist in DB");
		assertNotNull(resCtrl.getCurrentReservation(), "Draft reservation should be created in memory");
		assertEquals(patient, resCtrl.getCurrentReservation().getPatient());
		
		//TRIN 2: Vælg behandler
		int testEmployeeId = 4;
		Employee employee = resCtrl.selectEmployee(testEmployeeId);
		
		assertNotNull(employee, "Practitioner should exist in DB");
		assertEquals("Behandler", employee.getType(), "Employee must be of the type 'Behandler'");
		assertEquals(employee, resCtrl.getCurrentReservation().getEmployee());
		
		// TRIN 3: Vælg behandling
		String testTreatmentName = "Almindelig Fodbehandling";
		Treatment treatment = resCtrl.selectTreatment(testTreatmentName);
		
		assertNotNull(treatment, "Treatment should exist in DB");
		assertEquals(treatment, resCtrl.getCurrentReservation().getTreatment());
		
		// TRIN 4: vælg dato og tid samt tjek kalender-tilgængelighed
		LocalDate testDate = LocalDate.now().plusDays(2); // I overmorgen
		LocalTime testTime = LocalTime.of(10, 0); // Kl. 10:00
		boolean isAvailable = resCtrl.selectDateAndTime(testDate, testTime);
		
		assertTrue(isAvailable, "time should be available in DB");
		assertEquals(testDate, resCtrl.getCurrentReservation().getDate());
		assertEquals(testTime, resCtrl.getCurrentReservation().getStartTime());
		
		// TRIN 5: Bekræft og persister reservationen i SQL Server
		boolean confirmed = resCtrl.confirmReservation();
		
		assertTrue(confirmed, "Reservation should be saved in SQL Server DB");
		
		//verificer at kladde-reservationen er nulstillet efter gemning
		assertNull(resCtrl.getCurrentReservation(), "Draft in memory should be reset after complete reservation");
	}
	
	@Test
	@DisplayName("Validation: failure with booking outside of opening hours(f.eks. kl. 07:00)")
	public void testSelectTimeOutsideOpeningHours() throws DataAccessException {
		// Opretter info for trin 1-3
		resCtrl.findPatient("20112233");
		resCtrl.selectEmployee(4);
		resCtrl.selectTreatment("Almindelig fodbehandling");
		
		LocalDate testDate = LocalDate.now().plusDays(2);
		LocalTime tooEarlyTime = LocalTime.of(7, 0); // Kl. 07:00 (før åbningstid kl. 08:00)
		
		assertThrows(IllegalArgumentException.class, () -> {
			resCtrl.selectDateAndTime(testDate, tooEarlyTime);
		}, "Expected IllegalArgumentException validating reservation");
	}
	
	@Test
	@DisplayName("Validation: failure with booking on past date")
	public void testSelectDateInPast() throws DataAccessException {
		// Opretter info for trin 1-3
		resCtrl.findPatient("20112233");
        resCtrl.selectEmployee(6);
        resCtrl.selectTreatment("Almindelig fodbehandling");
        
        LocalDate pastDate = LocalDate.now().minusDays(1); // i går
        LocalTime validTime = LocalTime.of(10, 0);
        
        assertThrows(IllegalArgumentException.class, () -> {
        	resCtrl.selectDateAndTime(pastDate, validTime);
        }, "Expected IllegalArgumentException booking on past date");
	}
	
	@Test
	@DisplayName("Validation: failure with booking when time already passed")
	public void testSelectTimeInPast() throws DataAccessException {
		// Opretter info for trin 1-3
		resCtrl.findPatient("20112233");
        resCtrl.selectEmployee(6);
        resCtrl.selectTreatment("Almindelig fodbehandling");
        
        LocalDate currentDate = LocalDate.now();
        LocalTime invalidTime = LocalTime.now().minusHours(5);
        
        assertThrows(IllegalArgumentException.class, () -> {
        	resCtrl.selectDateAndTime(currentDate, invalidTime);
        }, "Expected IllegalArgumentException booking time already passed");
	}
	
	@Test
	@DisplayName("Validation: failure with booking when time is null")
	public void testSelectTimeNull() throws DataAccessException {
		// Opretter info for trin 1-3
		resCtrl.findPatient("20112233");
        resCtrl.selectEmployee(6);
        resCtrl.selectTreatment("Almindelig fodbehandling");
        
        LocalDate currentDate = LocalDate.now();
        LocalTime invalidTime = null;
        
        assertThrows(IllegalArgumentException.class, () -> {
        	resCtrl.selectDateAndTime(currentDate, invalidTime);
        }, "Expected IllegalArgumentException booking time is null");
	}
	
	@Test
	@DisplayName("Validation: failure with booking when date is null")
	public void testDateNull() throws DataAccessException {
		// Opretter info for trin 1-3
		resCtrl.findPatient("20112233");
        resCtrl.selectEmployee(6);
        resCtrl.selectTreatment("Almindelig fodbehandling");
        
        LocalDate currentDate = null;
        LocalTime validTime = LocalTime.of(10, 0);
        
        assertThrows(IllegalArgumentException.class, () -> {
        	resCtrl.selectDateAndTime(currentDate, validTime);
        }, "Expected IllegalArgumentException booking date is null");
	}
	
	@Test
	@DisplayName("Condition Check: failure confirming incomplete reservation")
	public void testConfrimIncompleteReservation() throws DataAccessException {
		// Prøver at bekræfte uden at have udfyldt alle trin
		resCtrl.findPatient("20112233");
        resCtrl.selectTreatment("Almindelig fodbehandling");
        
        assertThrows(IllegalStateException.class, () -> {
        	resCtrl.confirmReservation();
        }, "Expected IllegalStateException confirming incomplete reservation");
	}
	
	@Test
	@DisplayName("Samtidighedstest - To parallelle tråde booker sammtidigt")
	public void testConcurrentBookingRaceCondition() throws Exception {
		// Testdata
		String phone1 = "20112233";
		String phone2 = "40556677";
		int employeeId = 4;
		String treatmentName = "Almindelig fodbehandling";
		LocalDate targetDate = LocalDate.now().plusDays(10);
		LocalTime targetTime = LocalTime.of(14, 0);
		
		ReservationController ctrl1 = new ReservationController();
		ReservationController ctrl2 = new ReservationController();
		
		ctrl1.findPatient(phone1);
		ctrl1.selectEmployee(employeeId);
		ctrl1.selectTreatment(treatmentName);
		ctrl1.selectDateAndTime(targetDate, targetTime);
		
		ctrl2.findPatient(phone2);
		ctrl2.selectEmployee(employeeId);
		ctrl2.selectTreatment(treatmentName);
		ctrl2.selectDateAndTime(targetDate, targetTime);
		
		// Styringsmekanismer til samtidighedstest
		CountDownLatch startSignal = new CountDownLatch(1);
		ExecutorService executor = Executors.newFixedThreadPool(2);
		
		AtomicInteger successCount = new AtomicInteger(0);
		AtomicInteger failureCount = new AtomicInteger(0);
		
		// Thread A (receptionist 1)
		Runnable task1 = () -> {
			try {
				startSignal.await();
				boolean result = ctrl1.confirmReservation();
				if (result) successCount.incrementAndGet();
				else failureCount.incrementAndGet();
			} catch (Exception e) {
				failureCount.incrementAndGet();
			}
		};
		
		// Thread B (receptionist 2)
		Runnable task2 = () -> {
			try {
				startSignal.await();
				boolean result = ctrl2.confirmReservation();
				if (result) successCount.incrementAndGet();
				else failureCount.incrementAndGet();
			} catch (Exception e) {
				failureCount.incrementAndGet();
			}
		};
		
		Future<?> f1 = executor.submit(task1);
		Future<?> f2 = executor.submit(task2);
		
		startSignal.countDown();
		
		f1.get();
		f2.get();
		executor.shutdown();
		
		assertEquals(1, successCount.get(), "Only 1 reservation saved in DB");
		assertEquals(1, failureCount.get(), "Only 1 reservation rejected due to conflict");
 	}
	
	@Test
	@DisplayName("UC5 Happy Path: Opdater eksisterende reservation til ny tidspunkt")
	public void testUpdateReservationSuccess() throws DataAccessException {
		String phone = "20112233";
		Patient p = resCtrl.findPatient(phone);
		resCtrl.selectEmployee(4);
		resCtrl.selectTreatment("Almindelig fodbehandling");
		LocalDate originalDate = LocalDate.now().plusDays(12);
		LocalTime originalTime = LocalTime.of(11, 0);
		resCtrl.selectDateAndTime(originalDate, originalTime);
		assertTrue(resCtrl.confirmReservation(), "Oprettelse af test-reservation mislykkedes.");

		// 2. Hent reservationen frem til opdatering (UC5)
		List<Reservation>upcoming = resCtrl.getUpcomingReservationsByPatient(p.getId());
		assertFalse(upcoming.isEmpty(), "Patienten burde have mindst én kommende reservation.");
		Reservation toUpdate = upcoming.get(upcoming.size() - 1);
		
		// 3. Vælg reservationen i controlleren og ændre tidspunktet
		resCtrl.selectReservationToUpdate(toUpdate);
		LocalDate newDate = LocalDate.now().plusDays(13);
		LocalTime newTime = LocalTime.of(13, 0);

		boolean available = resCtrl.selectDateAndTime(newDate, newTime);
		assertTrue(available, "Det nye tidspunkt skal være ledigt.");

		// 4. Bekræft opdatering
		boolean updated = resCtrl.confirmUpdateReservation();
		assertTrue(updated, "Opdateringen af reservationen i databasen skal lykkes.");
	}
	
	@Test
	public void testCancelReservation() throws DataAccessException
	{
		//Create reservation
		resCtrl.findPatient("20112233");
		//Clear reservation
		resCtrl.cancelReservation();
		//Check if its removed;
		assertNull(resCtrl.getCurrentReservation());
	}
	
	@Test
	public void testGetAllEmployee() throws DataAccessException
	{ 
		//Running test to check that it does return something
		assertNotNull(resCtrl.getAllEmployees());
	}
	
	@Test
	public void testGetAllTreatments() throws DataAccessException
	{
		//Test to check that it does return something
		assertNotNull(resCtrl.getAllTreatments());
	}
	
	@Test
	public void testGetReservationForDate() throws DataAccessException
	{
		//Running test to check that it does not return null
		assertNotNull(resCtrl.getReservationsForDate(LocalDate.of(2026, 12, 20)));
	}
	
	@Test
	//Test to make sure updating reservation works
	public void testUpdateReservationStatus() throws DataAccessException
	{
		//Creation of inital reservation
		String phone = "20112233";
		resCtrl.findPatient(phone);
		resCtrl.selectEmployee(4);
		resCtrl.selectTreatment("Almindelig fodbehandling");
		LocalDate originalDate = LocalDate.now().plusDays(12);
		LocalTime originalTime = LocalTime.of(11, 0);
		resCtrl.selectDateAndTime(originalDate, originalTime);
		//Creation of comparison reservation
		Reservation comp = new Reservation();
		//Initial comparison to check both share "incomplete" status
		assertEquals(resCtrl.getCurrentReservation().getStatus(), comp.getStatus());
		//Final comparison to check that they are not that same after running the update status method
		assertNotEquals(resCtrl.updateReservationStatus(resCtrl.getCurrentReservation()), comp.getStatus());
	}
}
