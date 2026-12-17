package db;

import model.Reservation;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

public interface ReservationDAO {
	boolean isTimeAvailable(int employeeId, LocalDate date, LocalTime startTime, int durationMin) throws DataAccessException;
	boolean isTimeAvailable(int employeeId, LocalDate date, LocalTime startTime, int durationMin, int ignoreId) throws DataAccessException;
	boolean addReservation(Reservation reservation) throws DataAccessException;
	List<Reservation> getReservationsForDate(LocalDate date) throws DataAccessException;
	List<Reservation> getUpcomingReservationsByPatient(int patientId) throws DataAccessException;
	boolean updateReservation(Reservation reservation) throws DataAccessException;
	Reservation findOldReservationJournals(String phonenr) throws DataAccessException;
}
