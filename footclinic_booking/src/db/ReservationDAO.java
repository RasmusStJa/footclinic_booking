package db;

import model.Reservation;
import java.time.LocalDate;
import java.time.LocalTime;

public interface ReservationDAO {
	boolean isTimeAvailable(int employeeId, LocalDate date, LocalTime startTime, int durationMin) throws DataAccessException;
	boolean addReservation(Reservation reservation) throws DataAccessException;
}
