package db;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import java.sql.Connection;
import java.sql.SQLException;

public class DBConnectionTest {
	@Test
	@DisplayName("Test 1: getInstance() skal returnere en not null DBConnection instans")
	public void testGetInstanceNotNull() {
		assertDoesNotThrow(() -> {
			DBConnection dbCon = DBConnection.getInstance();
			assertNotNull(dbCon, "DBCOnnection instantsen burde ikke være null");
		});
	}
	
	@Test
	@DisplayName("Test 2: Singleton test - getInsatance() skal returnere præcis samme instans hver gang")
	public void testSingletonInstance() throws DataAccessException {
		DBConnection instance1 = DBConnection.getInstance();
		DBConnection instance2 = DBConnection.getInstance();
		
		// assertSame verificerer at begge referencer peger op præcis samme objekt i memory (GoF Singleton)
		assertSame(instance1, instance2, "getInstance() returnedeto forskellige objekter - ikke singleton");
	}
	
	@Test
	@DisplayName("Test 3: getConnection() skal levere en aktiv og åben forbindelse til SQL Server")
	public void testGetConnectionIsOpen() throws DataAccessException, SQLException {
		DBConnection dbCon = DBConnection.getInstance();
		Connection connection = dbCon.getConnection();
		
		assertNotNull(connection, "Connection objektet fra databasen var null");
		assertFalse(connection.isClosed(), "Databaseforbindelsen burde være åben, men var lukket");
		
		// validere svartiden på forbindelsen (checker med udgangspunkt i under 2 sek svartid)
		assertTrue(connection.isValid(2), "Ddatabaseforbindelsen svarede ikke inden for timeout-grænsen");
	}
	
	@Test
	@DisplayName("Test 4: Print metadata")
	public void testPrintMetadata() {
		assertDoesNotThrow(() -> {
			DBConnection dbCon = DBConnection.getInstance();
			System.out.println("-- DBConnection MetadataTest --");
			dbCon.printMetadata();
			System.out.println("-------------------------------");
		});
	}
}
